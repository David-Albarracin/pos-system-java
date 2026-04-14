package pos.system.java.dao;

import pos.system.java.model.CajaSession;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class CajaDAO {

    private static Connection conn() {
        return DatabaseManager.getInstance().getConnection();
    }

    // ── Abrir caja ────────────────────────────────────────────────────────────

    public static CajaSession openSession(BigDecimal openingAmount) {
        String sql = "INSERT INTO caja_sessions (open_time, opening_amount, status) VALUES (?,?,'ABIERTA')";
        try (PreparedStatement ps = conn().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, LocalDateTime.now().toString());
            ps.setDouble(2, openingAmount.doubleValue());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    int id = rs.getInt(1);
                    return findById(id).orElseThrow();
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al abrir caja: " + e.getMessage(), e);
        }
        throw new RuntimeException("No se pudo crear sesión de caja.");
    }

    // ── Cerrar caja ───────────────────────────────────────────────────────────

    public static void closeSession(int sessionId, BigDecimal closingAmount) {
        String sql = """
            UPDATE caja_sessions
            SET close_time=?, closing_amount=?, status='CERRADA'
            WHERE id=?
            """;
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setString(1, LocalDateTime.now().toString());
            ps.setDouble(2, closingAmount.doubleValue());
            ps.setInt(3, sessionId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error al cerrar caja: " + e.getMessage(), e);
        }
    }

    // ── Actualizar totales de la sesión activa ────────────────────────────────

    public static void addSaleToActiveSession(double amount) {
        String sql = """
            UPDATE caja_sessions
            SET total_sales = total_sales + ?,
                sales_count = sales_count + 1
            WHERE status = 'ABIERTA'
            """;
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setDouble(1, amount);
            ps.executeUpdate();
        } catch (SQLException ignored) {} // No hay sesión activa — se ignora
    }

    // ── Consultas ─────────────────────────────────────────────────────────────

    public static Optional<CajaSession> getActiveSession() {
        try (Statement st = conn().createStatement();
             ResultSet rs = st.executeQuery(
                     "SELECT * FROM caja_sessions WHERE status='ABIERTA' ORDER BY open_time DESC LIMIT 1")) {
            if (rs.next()) return Optional.of(map(rs));
        } catch (SQLException e) {
            throw new RuntimeException("Error al consultar caja activa: " + e.getMessage(), e);
        }
        return Optional.empty();
    }

    public static Optional<CajaSession> findById(int id) {
        try (PreparedStatement ps = conn().prepareStatement(
                "SELECT * FROM caja_sessions WHERE id=?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(map(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar sesión: " + e.getMessage(), e);
        }
        return Optional.empty();
    }

    public static List<CajaSession> findAll() {
        List<CajaSession> list = new ArrayList<>();
        try (Statement st = conn().createStatement();
             ResultSet rs = st.executeQuery(
                     "SELECT * FROM caja_sessions ORDER BY open_time DESC")) {
            while (rs.next()) list.add(map(rs));
        } catch (SQLException e) {
            throw new RuntimeException("Error al consultar sesiones: " + e.getMessage(), e);
        }
        return list;
    }

    // ── Helper ────────────────────────────────────────────────────────────────

    private static CajaSession map(ResultSet rs) throws SQLException {
        CajaSession.Status status;
        try { status = CajaSession.Status.valueOf(rs.getString("status")); }
        catch (Exception e) { status = CajaSession.Status.CERRADA; }

        String closeStr = rs.getString("close_time");
        LocalDateTime closeTime = closeStr != null && !closeStr.isEmpty()
                ? LocalDateTime.parse(closeStr) : null;

        double closingAmt = rs.getDouble("closing_amount");
        BigDecimal closingAmount = rs.wasNull() ? null : BigDecimal.valueOf(closingAmt);

        return new CajaSession(
                rs.getInt("id"),
                LocalDateTime.parse(rs.getString("open_time")),
                closeTime,
                BigDecimal.valueOf(rs.getDouble("opening_amount")),
                closingAmount,
                BigDecimal.valueOf(rs.getDouble("total_sales")),
                rs.getInt("sales_count"),
                status);
    }
}
