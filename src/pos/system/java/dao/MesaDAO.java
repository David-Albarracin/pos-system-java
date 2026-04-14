package pos.system.java.dao;

import pos.system.java.model.Mesa;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class MesaDAO {

    private static Connection conn() {
        return DatabaseManager.getInstance().getConnection();
    }

    // ── Guardar ───────────────────────────────────────────────────────────────

    public static Mesa save(Mesa mesa) {
        return mesa.getId() == 0 ? insert(mesa) : update(mesa);
    }

    private static Mesa insert(Mesa mesa) {
        String sql = "INSERT INTO mesas (number, capacity, status, active_pedido_id) VALUES (?,?,?,?)";
        try (PreparedStatement ps = conn().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            fill(ps, mesa);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) mesa.setId(rs.getInt(1));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al insertar mesa: " + e.getMessage(), e);
        }
        return mesa;
    }

    public static Mesa update(Mesa mesa) {
        String sql = "UPDATE mesas SET number=?, capacity=?, status=?, active_pedido_id=? WHERE id=?";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            fill(ps, mesa);
            ps.setInt(5, mesa.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error al actualizar mesa: " + e.getMessage(), e);
        }
        return mesa;
    }

    // ── Consultas ─────────────────────────────────────────────────────────────

    public static List<Mesa> findAll() {
        List<Mesa> list = new ArrayList<>();
        try (Statement st = conn().createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM mesas ORDER BY number")) {
            while (rs.next()) list.add(map(rs));
        } catch (SQLException e) {
            throw new RuntimeException("Error al consultar mesas: " + e.getMessage(), e);
        }
        return list;
    }

    public static Optional<Mesa> findById(int id) {
        try (PreparedStatement ps = conn().prepareStatement("SELECT * FROM mesas WHERE id=?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(map(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar mesa: " + e.getMessage(), e);
        }
        return Optional.empty();
    }

    // ── Actualizar solo el estado ─────────────────────────────────────────────

    public static void updateStatus(int mesaId, Mesa.Status status, Integer pedidoId) {
        String sql = "UPDATE mesas SET status=?, active_pedido_id=? WHERE id=?";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setString(1, status.name());
            if (pedidoId != null) ps.setInt(2, pedidoId);
            else                  ps.setNull(2, Types.INTEGER);
            ps.setInt(3, mesaId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error al actualizar estado de mesa: " + e.getMessage(), e);
        }
    }

    // ── Eliminar ──────────────────────────────────────────────────────────────

    public static void delete(int id) {
        try (PreparedStatement ps = conn().prepareStatement("DELETE FROM mesas WHERE id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error al eliminar mesa: " + e.getMessage(), e);
        }
    }

    // ── Estadísticas ──────────────────────────────────────────────────────────

    public static int countByStatus(Mesa.Status status) {
        try (PreparedStatement ps = conn().prepareStatement(
                "SELECT COUNT(*) FROM mesas WHERE status=?")) {
            ps.setString(1, status.name());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) { return 0; }
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private static Mesa map(ResultSet rs) throws SQLException {
        String statusStr = rs.getString("status");
        Mesa.Status status;
        try { status = Mesa.Status.valueOf(statusStr); }
        catch (Exception e) { status = Mesa.Status.LIBRE; }

        int pid = rs.getInt("active_pedido_id");
        Integer pedidoId = rs.wasNull() ? null : pid;

        return new Mesa(
                rs.getInt("id"),
                rs.getInt("number"),
                rs.getInt("capacity"),
                status,
                pedidoId);
    }

    private static void fill(PreparedStatement ps, Mesa m) throws SQLException {
        ps.setInt(1, m.getNumber());
        ps.setInt(2, m.getCapacity());
        ps.setString(3, m.getStatus().name());
        if (m.getActivePedidoId() != null) ps.setInt(4, m.getActivePedidoId());
        else                               ps.setNull(4, Types.INTEGER);
    }
}
