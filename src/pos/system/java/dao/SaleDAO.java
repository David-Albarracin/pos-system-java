package pos.system.java.dao;

import pos.system.java.model.Category;
import pos.system.java.model.Product;
import pos.system.java.model.Sale;
import pos.system.java.model.SaleItem;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class SaleDAO {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    private static Connection conn() {
        return DatabaseManager.getInstance().getConnection();
    }

    // ── Guardar venta con sus ítems (transacción) ─────────────────────────────

    public static Sale save(Sale sale) {
        String sqlSale = """
            INSERT INTO sales (date, customer_name, payment_method, total)
            VALUES (?, ?, ?, ?)
            """;
        String sqlItem = """
            INSERT INTO sale_items (sale_id, product_id, product_name, quantity, unit_price)
            VALUES (?, ?, ?, ?, ?)
            """;
        try {
            conn().setAutoCommit(false);

            try (PreparedStatement ps = conn().prepareStatement(sqlSale, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, sale.getDate().format(FMT));
                ps.setString(2, sale.getCustomerName());
                ps.setString(3, sale.getPaymentMethod());
                ps.setDouble(4, sale.getTotal().doubleValue());
                ps.executeUpdate();

                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) sale.setId(rs.getInt(1));
                }
            }

            try (PreparedStatement ps = conn().prepareStatement(sqlItem)) {
                for (SaleItem item : sale.getItems()) {
                    ps.setInt(1, sale.getId());
                    ps.setInt(2, item.getProduct().getId());
                    ps.setString(3, item.getProduct().getName());
                    ps.setInt(4, item.getQuantity());
                    ps.setDouble(5, item.getUnitPrice().doubleValue());
                    ps.addBatch();
                }
                ps.executeBatch();
            }

            conn().commit();
        } catch (SQLException e) {
            try { conn().rollback(); } catch (SQLException ignored) {}
            throw new RuntimeException("Error al guardar la venta: " + e.getMessage(), e);
        } finally {
            try { conn().setAutoCommit(true); } catch (SQLException ignored) {}
        }
        return sale;
    }

    // ── Recuperar todas (ordenadas por fecha desc) ────────────────────────────

    public static List<Sale> findAll() {
        List<Sale> sales = new ArrayList<>();
        try (Statement st = conn().createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM sales ORDER BY date DESC")) {
            while (rs.next()) {
                Sale sale = mapSale(rs);
                sale.getItems().addAll(findItems(sale.getId()));
                sales.add(sale);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al consultar ventas: " + e.getMessage(), e);
        }
        return sales;
    }

    // ── Buscar por ID ─────────────────────────────────────────────────────────

    public static Optional<Sale> findById(int id) {
        try (PreparedStatement ps = conn().prepareStatement("SELECT * FROM sales WHERE id=?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Sale sale = mapSale(rs);
                    sale.getItems().addAll(findItems(id));
                    return Optional.of(sale);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar venta: " + e.getMessage(), e);
        }
        return Optional.empty();
    }

    // ── Ventas de hoy ─────────────────────────────────────────────────────────

    public static List<Sale> findByDate(LocalDate date) {
        List<Sale> sales = new ArrayList<>();
        String like = date.toString() + "%";
        try (PreparedStatement ps = conn().prepareStatement(
                "SELECT * FROM sales WHERE date LIKE ? ORDER BY date DESC")) {
            ps.setString(1, like);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Sale sale = mapSale(rs);
                    sale.getItems().addAll(findItems(sale.getId()));
                    sales.add(sale);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al consultar ventas por fecha: " + e.getMessage(), e);
        }
        return sales;
    }

    // ── Estadísticas Dashboard ────────────────────────────────────────────────

    public static BigDecimal getTodayRevenue() {
        String like = LocalDate.now().toString() + "%";
        try (PreparedStatement ps = conn().prepareStatement(
                "SELECT COALESCE(SUM(total), 0) FROM sales WHERE date LIKE ?")) {
            ps.setString(1, like);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? BigDecimal.valueOf(rs.getDouble(1)) : BigDecimal.ZERO;
            }
        } catch (SQLException e) { return BigDecimal.ZERO; }
    }

    public static int getTodaySalesCount() {
        String like = LocalDate.now().toString() + "%";
        try (PreparedStatement ps = conn().prepareStatement(
                "SELECT COUNT(*) FROM sales WHERE date LIKE ?")) {
            ps.setString(1, like);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) { return 0; }
    }

    public static int countTotal() {
        try (Statement st = conn().createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM sales")) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException e) { return 0; }
    }

    // ── Helpers internos ──────────────────────────────────────────────────────

    private static Sale mapSale(ResultSet rs) throws SQLException {
        Sale sale = new Sale();
        sale.setId(rs.getInt("id"));
        sale.setDate(LocalDateTime.parse(rs.getString("date"), FMT));
        sale.setCustomerName(rs.getString("customer_name"));
        sale.setPaymentMethod(rs.getString("payment_method"));
        return sale;
    }

    private static List<SaleItem> findItems(int saleId) throws SQLException {
        List<SaleItem> items = new ArrayList<>();
        try (PreparedStatement ps = conn().prepareStatement(
                "SELECT * FROM sale_items WHERE sale_id=?")) {
            ps.setInt(1, saleId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    // Reconstruimos un Product con los datos guardados (snapshot de venta)
                    Product snapshot = new Product(
                            rs.getInt("product_id"),
                            rs.getString("product_name"),
                            "",
                            BigDecimal.valueOf(rs.getDouble("unit_price")),
                            0,
                            new Category(0, ""),
                            ""
                    );
                    SaleItem item = new SaleItem(snapshot, rs.getInt("quantity"));
                    item.setUnitPrice(BigDecimal.valueOf(rs.getDouble("unit_price")));
                    items.add(item);
                }
            }
        }
        return items;
    }
}
