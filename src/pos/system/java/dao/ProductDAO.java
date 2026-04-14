package pos.system.java.dao;

import pos.system.java.model.Category;
import pos.system.java.model.Product;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ProductDAO {

    private static Connection conn() {
        return DatabaseManager.getInstance().getConnection();
    }

    // ── Guardar (insert o update) ─────────────────────────────────────────────

    public static Product save(Product product) {
        return product.getId() == 0 ? insert(product) : update(product);
    }

    private static Product insert(Product product) {
        String sql = """
            INSERT INTO products (name, description, barcode, price, stock,
                                  category_id, category_name, image_path)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?)
            """;
        try (PreparedStatement ps = conn().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            fill(ps, product);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) product.setId(rs.getInt(1));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al insertar producto: " + e.getMessage(), e);
        }
        return product;
    }

    public static Product update(Product product) {
        String sql = """
            UPDATE products SET name=?, description=?, barcode=?, price=?, stock=?,
                                category_id=?, category_name=?, image_path=?
            WHERE id=?
            """;
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            fill(ps, product);
            ps.setInt(9, product.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error al actualizar producto: " + e.getMessage(), e);
        }
        return product;
    }

    // ── Consultas ─────────────────────────────────────────────────────────────

    public static List<Product> findAll() {
        return query("SELECT * FROM products ORDER BY name", null);
    }

    public static Optional<Product> findById(int id) {
        List<Product> r = query("SELECT * FROM products WHERE id=?", ps -> ps.setInt(1, id));
        return r.isEmpty() ? Optional.empty() : Optional.of(r.get(0));
    }

    public static List<Product> search(String q) {
        if (q == null || q.trim().isEmpty()) return findAll();
        String like = "%" + q.trim().toLowerCase() + "%";
        return query(
            "SELECT * FROM products WHERE LOWER(name) LIKE ? OR LOWER(barcode) LIKE ? OR LOWER(category_name) LIKE ? ORDER BY name",
            ps -> { ps.setString(1, like); ps.setString(2, like); ps.setString(3, like); });
    }

    // ── Eliminar ──────────────────────────────────────────────────────────────

    public static void delete(int id) {
        try (PreparedStatement ps = conn().prepareStatement("DELETE FROM products WHERE id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error al eliminar producto: " + e.getMessage(), e);
        }
    }

    // ── Estadísticas ──────────────────────────────────────────────────────────

    public static int countTotal() {
        try (Statement st = conn().createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM products")) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException e) { return 0; }
    }

    public static long countLowStock(int threshold) {
        try (PreparedStatement ps = conn().prepareStatement(
                "SELECT COUNT(*) FROM products WHERE stock <= ?")) {
            ps.setInt(1, threshold);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getLong(1) : 0;
            }
        } catch (SQLException e) { return 0; }
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    @FunctionalInterface interface StatementSetter {
        void set(PreparedStatement ps) throws SQLException;
    }

    private static List<Product> query(String sql, StatementSetter setter) {
        List<Product> list = new ArrayList<>();
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            if (setter != null) setter.set(ps);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al consultar productos: " + e.getMessage(), e);
        }
        return list;
    }

    static Product map(ResultSet rs) throws SQLException {
        Category cat = new Category(rs.getInt("category_id"), rs.getString("category_name"));
        String img = "";
        try { img = rs.getString("image_path"); } catch (SQLException ignored) {}
        return new Product(
                rs.getInt("id"),
                rs.getString("name"),
                rs.getString("description"),
                BigDecimal.valueOf(rs.getDouble("price")),
                rs.getInt("stock"),
                cat,
                rs.getString("barcode"),
                img);
    }

    private static void fill(PreparedStatement ps, Product p) throws SQLException {
        ps.setString(1, p.getName());
        ps.setString(2, p.getDescription() != null ? p.getDescription() : "");
        ps.setString(3, p.getBarcode());
        ps.setDouble(4, p.getPrice().doubleValue());
        ps.setInt(5, p.getStock());
        ps.setInt(6, p.getCategory().getId());
        ps.setString(7, p.getCategory().getName());
        ps.setString(8, p.getImagePath());
    }
}
