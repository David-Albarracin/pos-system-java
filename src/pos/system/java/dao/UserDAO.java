package pos.system.java.dao;

import pos.system.java.model.User;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Optional;

public class UserDAO {

    private static final int    HASH_ITER = 10_000;
    private static final SecureRandom RNG = new SecureRandom();

    private static Connection conn() {
        return DatabaseManager.getInstance().getConnection();
    }

    // ── Autenticación ─────────────────────────────────────────────────────────

    /** Devuelve el usuario si las credenciales son válidas y el usuario está activo. */
    public static Optional<User> authenticate(String username, char[] password) {
        if (username == null || username.isBlank() || password == null) return Optional.empty();
        Optional<User> opt = findByUsername(username.trim());
        if (opt.isEmpty()) return Optional.empty();
        User u = opt.get();
        if (!u.isActive()) return Optional.empty();
        String computed = hash(password, u.getPasswordSalt());
        return constantTimeEquals(computed, u.getPasswordHash()) ? Optional.of(u) : Optional.empty();
    }

    // ── Consultas ─────────────────────────────────────────────────────────────

    public static Optional<User> findByUsername(String username) {
        String sql = "SELECT * FROM users WHERE LOWER(username)=LOWER(?)";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error consultando usuario: " + e.getMessage(), e);
        }
    }

    public static Optional<User> findById(int id) {
        String sql = "SELECT * FROM users WHERE id=?";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error consultando usuario: " + e.getMessage(), e);
        }
    }

    public static List<User> findAll() {
        List<User> list = new ArrayList<>();
        String sql = "SELECT * FROM users ORDER BY username";
        try (Statement st = conn().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(map(rs));
        } catch (SQLException e) {
            throw new RuntimeException("Error listando usuarios: " + e.getMessage(), e);
        }
        return list;
    }

    public static int countTotal() {
        try (Statement st = conn().createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM users")) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException e) { return 0; }
    }

    // ── Crear / actualizar ────────────────────────────────────────────────────

    /** Crea un nuevo usuario. La contraseña en texto plano se hashea aquí. */
    public static User create(String username, String fullName, User.Role role, char[] password) {
        String salt = newSalt();
        String hash = hash(password, salt);
        String sql = """
            INSERT INTO users (username, full_name, role, password_hash, password_salt, active, created_at)
            VALUES (?,?,?,?,?,1,?)
            """;
        try (PreparedStatement ps = conn().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, username.trim());
            ps.setString(2, fullName != null ? fullName : "");
            ps.setString(3, role.name());
            ps.setString(4, hash);
            ps.setString(5, salt);
            ps.setString(6, LocalDateTime.now().toString());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                int id = rs.next() ? rs.getInt(1) : 0;
                return new User(id, username.trim(), fullName, role, hash, salt, true, LocalDateTime.now().toString());
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error creando usuario: " + e.getMessage(), e);
        }
    }

    public static void changePassword(int userId, char[] newPassword) {
        String salt = newSalt();
        String hash = hash(newPassword, salt);
        String sql = "UPDATE users SET password_hash=?, password_salt=? WHERE id=?";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setString(1, hash);
            ps.setString(2, salt);
            ps.setInt   (3, userId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error cambiando contraseña: " + e.getMessage(), e);
        }
    }

    /** Crea el usuario admin por defecto: admin / admin123. */
    public static void createDefaultAdmin() {
        if (findByUsername("admin").isPresent()) return;
        create("admin", "Administrador", User.Role.ADMIN, "admin123".toCharArray());
    }

    // ── Mapper ────────────────────────────────────────────────────────────────

    private static User map(ResultSet rs) throws SQLException {
        return new User(
                rs.getInt("id"),
                rs.getString("username"),
                rs.getString("full_name"),
                User.Role.fromString(rs.getString("role")),
                rs.getString("password_hash"),
                rs.getString("password_salt"),
                rs.getInt("active") == 1,
                rs.getString("created_at")
        );
    }

    // ── Hashing ───────────────────────────────────────────────────────────────

    private static String newSalt() {
        byte[] s = new byte[16];
        RNG.nextBytes(s);
        return Base64.getEncoder().encodeToString(s);
    }

    private static String hash(char[] password, String saltB64) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] salt = Base64.getDecoder().decode(saltB64);
            byte[] pwd  = new String(password).getBytes(StandardCharsets.UTF_8);
            byte[] cur  = concat(salt, pwd);
            for (int i = 0; i < HASH_ITER; i++) cur = md.digest(cur);
            return Base64.getEncoder().encodeToString(cur);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 no disponible", e);
        }
    }

    private static byte[] concat(byte[] a, byte[] b) {
        byte[] out = new byte[a.length + b.length];
        System.arraycopy(a, 0, out, 0, a.length);
        System.arraycopy(b, 0, out, a.length, b.length);
        return out;
    }

    private static boolean constantTimeEquals(String a, String b) {
        if (a == null || b == null || a.length() != b.length()) return false;
        int r = 0;
        for (int i = 0; i < a.length(); i++) r |= a.charAt(i) ^ b.charAt(i);
        return r == 0;
    }
}
