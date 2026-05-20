package pos.system.java.dao;

import pos.system.java.model.*;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class PedidoDAO {

    private static Connection conn() {
        return DatabaseManager.getInstance().getConnection();
    }

    // ── Crear pedido nuevo ────────────────────────────────────────────────────

    public static Pedido create(Mesa mesa) {
        String sql = "INSERT INTO pedidos (mesa_id, mesa_number, open_time, status) VALUES (?,?,?,'ABIERTO')";
        try (PreparedStatement ps = conn().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, mesa.getId());
            ps.setInt(2, mesa.getNumber());
            ps.setString(3, LocalDateTime.now().toString());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    int id = rs.getInt(1);
                    MesaDAO.updateStatus(mesa.getId(), Mesa.Status.OCUPADA, id);
                    return findById(id).orElseThrow();
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al crear pedido: " + e.getMessage(), e);
        }
        throw new RuntimeException("No se pudo crear pedido.");
    }

    // ── Consultar pedido ──────────────────────────────────────────────────────

    public static Optional<Pedido> findById(int id) {
        try (PreparedStatement ps = conn().prepareStatement("SELECT * FROM pedidos WHERE id=?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Pedido p = map(rs);
                    p.setItems(findItems(id));
                    return Optional.of(p);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar pedido: " + e.getMessage(), e);
        }
        return Optional.empty();
    }

    // ── Agregar ítem ──────────────────────────────────────────────────────────

    public static void addItem(int pedidoId, Product product, int quantity) {
        // Si ya existe, actualizar cantidad
        try (PreparedStatement ps = conn().prepareStatement(
                "SELECT id, quantity FROM pedido_items WHERE pedido_id=? AND product_id=?")) {
            ps.setInt(1, pedidoId);
            ps.setInt(2, product.getId());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    int newQty = rs.getInt("quantity") + quantity;
                    updateItemQty(rs.getInt("id"), newQty);
                    return;
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al verificar ítem: " + e.getMessage(), e);
        }
        // Insertar nuevo
        String sql = "INSERT INTO pedido_items (pedido_id, product_id, product_name, quantity, unit_price) VALUES (?,?,?,?,?)";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setInt(1, pedidoId);
            ps.setInt(2, product.getId());
            ps.setString(3, product.getName());
            ps.setInt(4, quantity);
            ps.setDouble(5, product.getPrice().doubleValue());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error al agregar ítem al pedido: " + e.getMessage(), e);
        }
    }

    public static void updateItemQty(int itemId, int quantity) {
        if (quantity <= 0) {
            deleteItem(itemId);
            return;
        }
        try (PreparedStatement ps = conn().prepareStatement(
                "UPDATE pedido_items SET quantity=? WHERE id=?")) {
            ps.setInt(1, quantity);
            ps.setInt(2, itemId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error al actualizar cantidad: " + e.getMessage(), e);
        }
    }

    public static void deleteItem(int itemId) {
        try (PreparedStatement ps = conn().prepareStatement(
                "DELETE FROM pedido_items WHERE id=?")) {
            ps.setInt(1, itemId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error al quitar ítem: " + e.getMessage(), e);
        }
    }

    // ── Buscar pedido activo por mesa ─────────────────────────────────────────

    public static Optional<Pedido> findActiveByMesaId(int mesaId) {
        String sql = "SELECT * FROM pedidos WHERE mesa_id=? AND status != 'CERRADO' ORDER BY id DESC LIMIT 1";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setInt(1, mesaId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Pedido p = map(rs);
                    p.setItems(findItems(p.getId()));
                    return Optional.of(p);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar pedido activo: " + e.getMessage(), e);
        }
        return Optional.empty();
    }

    // ── Enviar cuenta (cambiar estado) ────────────────────────────────────────

    public static void sendBill(int pedidoId, int mesaId) {
        updateStatus(pedidoId, Pedido.Status.CUENTA_ENVIADA);
        MesaDAO.updateStatus(mesaId, Mesa.Status.CUENTA_PENDIENTE, pedidoId);
    }

    // ── Cerrar pedido y convertir a venta ─────────────────────────────────────

    public static Sale closeAndCreateSale(int pedidoId, int mesaId,
                                          String paymentMethod) throws SQLException {
        Pedido pedido = findById(pedidoId).orElseThrow(
                () -> new RuntimeException("Pedido #" + pedidoId + " no encontrado."));

        if (pedido.getItems().isEmpty()) {
            throw new IllegalStateException("El pedido no tiene ítems.");
        }

        // Construir la venta
        Sale sale = new Sale();
        sale.setCustomerName("Mesa " + pedido.getMesaNumber());
        sale.setPaymentMethod(paymentMethod);
        for (SaleItem item : pedido.getItems()) {
            sale.addItem(item.getProduct(), item.getQuantity());
        }

        // Reducir stock
        for (SaleItem item : sale.getItems()) {
            ProductDAO.findById(item.getProduct().getId()).ifPresent(p -> {
                int newStock = Math.max(0, p.getStock() - item.getQuantity());
                p.setStock(newStock);
                ProductDAO.update(p);
            });
        }

        // Guardar venta
        sale = SaleDAO.save(sale);

        // Actualizar pedido y mesa
        updateStatus(pedidoId, Pedido.Status.CERRADO);
        try (PreparedStatement ps = conn().prepareStatement(
                "UPDATE pedidos SET close_time=? WHERE id=?")) {
            ps.setString(1, LocalDateTime.now().toString());
            ps.setInt(2, pedidoId);
            ps.executeUpdate();
        }
        MesaDAO.updateStatus(mesaId, Mesa.Status.LIBRE, null);

        // Actualizar caja si hay sesión activa
        CajaDAO.addSaleToActiveSession(sale.getTotal().doubleValue());

        return sale;
    }

    // ── Recuperación: liberar pedidos abiertos sin ítems ──────────────────────

    /**
     * Cancela pedidos ABIERTO/CUENTA_ENVIADA que no tengan ítems y libera la mesa.
     * Útil al arrancar la app para sanear estado inconsistente.
     * @return cantidad de pedidos liberados.
     */
    public static int releaseEmptyOpenPedidos() {
        String sql = """
            SELECT p.id AS pid, p.mesa_id AS mid FROM pedidos p
            WHERE p.status != 'CERRADO'
            AND NOT EXISTS (SELECT 1 FROM pedido_items WHERE pedido_id = p.id)
            """;
        List<int[]> toRelease = new ArrayList<>();
        try (Statement st = conn().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) toRelease.add(new int[]{ rs.getInt("pid"), rs.getInt("mid") });
        } catch (SQLException ignored) { return 0; }

        int count = 0;
        for (int[] r : toRelease) {
            try { cancelPedido(r[0], r[1]); count++; } catch (Exception ignored) {}
        }
        return count;
    }

    // ── Cancelar pedido ───────────────────────────────────────────────────────

    public static void cancelPedido(int pedidoId, int mesaId) {
        updateStatus(pedidoId, Pedido.Status.CERRADO);
        try (PreparedStatement ps = conn().prepareStatement(
                "UPDATE pedidos SET close_time=? WHERE id=?")) {
            ps.setString(1, LocalDateTime.now().toString());
            ps.setInt(2, pedidoId);
            ps.executeUpdate();
        } catch (SQLException ignored) {}
        MesaDAO.updateStatus(mesaId, Mesa.Status.LIBRE, null);
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private static void updateStatus(int pedidoId, Pedido.Status status) {
        try (PreparedStatement ps = conn().prepareStatement(
                "UPDATE pedidos SET status=? WHERE id=?")) {
            ps.setString(1, status.name());
            ps.setInt(2, pedidoId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error al actualizar estado del pedido: " + e.getMessage(), e);
        }
    }

    private static List<SaleItem> findItems(int pedidoId) throws SQLException {
        List<SaleItem> items = new ArrayList<>();
        try (PreparedStatement ps = conn().prepareStatement(
                "SELECT * FROM pedido_items WHERE pedido_id=? ORDER BY id")) {
            ps.setInt(1, pedidoId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int productId = rs.getInt("product_id");
                    String name   = rs.getString("product_name");
                    double price  = rs.getDouble("unit_price");
                    int qty       = rs.getInt("quantity");

                    // Producto mínimo (snapshot del pedido)
                    Product snapProduct = new Product(
                            productId, name, "", BigDecimal.valueOf(price),
                            0, new Category(0, ""), "");
                    SaleItem si = new SaleItem(snapProduct, qty);
                    si.setItemId(rs.getInt("id"));
                    items.add(si);
                }
            }
        }
        return items;
    }

    private static Pedido map(ResultSet rs) throws SQLException {
        Pedido.Status status;
        try { status = Pedido.Status.valueOf(rs.getString("status")); }
        catch (Exception e) { status = Pedido.Status.ABIERTO; }

        String closeStr = rs.getString("close_time");
        LocalDateTime closeTime = closeStr != null && !closeStr.isEmpty()
                ? LocalDateTime.parse(closeStr) : null;

        return new Pedido(
                rs.getInt("id"),
                rs.getInt("mesa_id"),
                rs.getInt("mesa_number"),
                LocalDateTime.parse(rs.getString("open_time")),
                closeTime,
                new ArrayList<>(),
                status,
                rs.getString("notes"));
    }
}
