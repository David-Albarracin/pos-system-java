package pos.system.java.dao;

import java.io.IOException;
import java.nio.file.*;
import java.nio.file.attribute.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;

/**
 * Gestiona la conexión única a la base de datos SQLite.
 * BD en ~/Documents/PosSystem/pos_system.db (protegida por ACL de SO).
 */
public class DatabaseManager {

    public static final String DATA_DIR  = System.getProperty("user.home") + "/Documents/PosSystem";
    public static final String IMAGES_DIR = DATA_DIR + "/images";
    private static final String DB_FILE  = DATA_DIR + "/pos_system.db";
    private static final String URL      = "jdbc:sqlite:" + DB_FILE;

    private static DatabaseManager instance;
    private Connection connection;

    // ── Constructor ───────────────────────────────────────────────────────────

    private DatabaseManager() {
        try {
            prepareDirectories();
            Class.forName("org.sqlite.JDBC");
            boolean firstRun = !Files.exists(Paths.get(DB_FILE));
            connection = DriverManager.getConnection(URL);
            try (Statement st = connection.createStatement()) {
                st.execute("PRAGMA foreign_keys = ON");
            }
            createSchema();
            migrateSchema();
            if (firstRun) {
                applyProtection(Paths.get(DB_FILE));
                applyProtection(Paths.get(DATA_DIR));
            }
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("Driver SQLite no encontrado.", e);
        } catch (SQLException e) {
            throw new RuntimeException("Error al conectar con la base de datos: " + e.getMessage(), e);
        } catch (IOException e) {
            throw new RuntimeException("No se pudo crear el directorio de datos: " + DATA_DIR, e);
        }
    }

    // ── Singleton ─────────────────────────────────────────────────────────────

    public static DatabaseManager getInstance() {
        if (instance == null) instance = new DatabaseManager();
        return instance;
    }

    public Connection getConnection() { return connection; }

    // ── Directorios ───────────────────────────────────────────────────────────

    private static void prepareDirectories() throws IOException {
        Files.createDirectories(Paths.get(DATA_DIR));
        Files.createDirectories(Paths.get(IMAGES_DIR));
    }

    // ── Schema principal ──────────────────────────────────────────────────────

    private void createSchema() throws SQLException {
        try (Statement st = connection.createStatement()) {

            // Productos
            st.execute("""
                CREATE TABLE IF NOT EXISTS products (
                    id            INTEGER PRIMARY KEY AUTOINCREMENT,
                    name          TEXT    NOT NULL,
                    description   TEXT    DEFAULT '',
                    barcode       TEXT    NOT NULL,
                    price         REAL    NOT NULL,
                    stock         INTEGER NOT NULL DEFAULT 0,
                    category_id   INTEGER NOT NULL DEFAULT 1,
                    category_name TEXT    NOT NULL DEFAULT 'General',
                    image_path    TEXT    DEFAULT ''
                )
            """);

            // Ventas
            st.execute("""
                CREATE TABLE IF NOT EXISTS sales (
                    id             INTEGER PRIMARY KEY AUTOINCREMENT,
                    date           TEXT    NOT NULL,
                    customer_name  TEXT    NOT NULL DEFAULT 'Cliente General',
                    payment_method TEXT    NOT NULL DEFAULT 'Efectivo',
                    total          REAL    NOT NULL DEFAULT 0
                )
            """);

            // Ítems de venta
            st.execute("""
                CREATE TABLE IF NOT EXISTS sale_items (
                    id           INTEGER PRIMARY KEY AUTOINCREMENT,
                    sale_id      INTEGER NOT NULL,
                    product_id   INTEGER NOT NULL,
                    product_name TEXT    NOT NULL,
                    quantity     INTEGER NOT NULL,
                    unit_price   REAL    NOT NULL,
                    FOREIGN KEY (sale_id) REFERENCES sales(id) ON DELETE CASCADE
                )
            """);

            // Mesas del bar
            st.execute("""
                CREATE TABLE IF NOT EXISTS mesas (
                    id               INTEGER PRIMARY KEY AUTOINCREMENT,
                    number           INTEGER NOT NULL UNIQUE,
                    capacity         INTEGER NOT NULL DEFAULT 4,
                    status           TEXT    NOT NULL DEFAULT 'LIBRE',
                    active_pedido_id INTEGER
                )
            """);

            // Sesiones de caja
            st.execute("""
                CREATE TABLE IF NOT EXISTS caja_sessions (
                    id               INTEGER PRIMARY KEY AUTOINCREMENT,
                    open_time        TEXT    NOT NULL,
                    close_time       TEXT,
                    opening_amount   REAL    NOT NULL DEFAULT 0,
                    closing_amount   REAL,
                    total_sales      REAL    NOT NULL DEFAULT 0,
                    sales_count      INTEGER NOT NULL DEFAULT 0,
                    status           TEXT    NOT NULL DEFAULT 'ABIERTA'
                )
            """);

            // Pedidos (comandas) por mesa
            st.execute("""
                CREATE TABLE IF NOT EXISTS pedidos (
                    id           INTEGER PRIMARY KEY AUTOINCREMENT,
                    mesa_id      INTEGER NOT NULL,
                    mesa_number  INTEGER NOT NULL,
                    open_time    TEXT    NOT NULL,
                    close_time   TEXT,
                    status       TEXT    NOT NULL DEFAULT 'ABIERTO',
                    notes        TEXT    DEFAULT '',
                    FOREIGN KEY (mesa_id) REFERENCES mesas(id)
                )
            """);

            // Ítems de pedido
            st.execute("""
                CREATE TABLE IF NOT EXISTS pedido_items (
                    id           INTEGER PRIMARY KEY AUTOINCREMENT,
                    pedido_id    INTEGER NOT NULL,
                    product_id   INTEGER NOT NULL,
                    product_name TEXT    NOT NULL,
                    quantity     INTEGER NOT NULL,
                    unit_price   REAL    NOT NULL,
                    FOREIGN KEY (pedido_id) REFERENCES pedidos(id) ON DELETE CASCADE
                )
            """);

            // Usuarios del sistema (login)
            st.execute("""
                CREATE TABLE IF NOT EXISTS users (
                    id            INTEGER PRIMARY KEY AUTOINCREMENT,
                    username      TEXT    NOT NULL UNIQUE,
                    full_name     TEXT    NOT NULL DEFAULT '',
                    role          TEXT    NOT NULL DEFAULT 'CAJERO',
                    password_hash TEXT    NOT NULL,
                    password_salt TEXT    NOT NULL,
                    active        INTEGER NOT NULL DEFAULT 1,
                    created_at    TEXT    NOT NULL DEFAULT ''
                )
            """);

            // Índices para acelerar consultas frecuentes
            st.execute("CREATE INDEX IF NOT EXISTS idx_sale_items_sale  ON sale_items(sale_id)");
            st.execute("CREATE INDEX IF NOT EXISTS idx_sale_items_prod  ON sale_items(product_id)");
            st.execute("CREATE INDEX IF NOT EXISTS idx_sales_date       ON sales(date)");
            st.execute("CREATE INDEX IF NOT EXISTS idx_pedido_items_ped ON pedido_items(pedido_id)");
            st.execute("CREATE INDEX IF NOT EXISTS idx_pedidos_mesa     ON pedidos(mesa_id)");
            st.execute("CREATE INDEX IF NOT EXISTS idx_pedidos_status   ON pedidos(status)");
            st.execute("CREATE INDEX IF NOT EXISTS idx_mesas_status     ON mesas(status)");
        }
    }

    // ── Migración de esquema existente ────────────────────────────────────────

    /**
     * Agrega columnas/índices que aún no existen en bases de datos antiguas.
     * Las sentencias que fallen (columna/índice ya existe) se ignoran silenciosamente.
     */
    private void migrateSchema() {
        // ── Productos ─────────────────────────────────────────────────────────
        tryExecute("ALTER TABLE products ADD COLUMN image_path TEXT DEFAULT ''");

        // ── Bar: mesas ────────────────────────────────────────────────────────
        // active_pedido_id puede faltar en BDs anteriores a la funcionalidad de mesas
        tryExecute("ALTER TABLE mesas ADD COLUMN active_pedido_id INTEGER");

        // ── Bar: pedidos ──────────────────────────────────────────────────────
        // notes puede faltar en BDs anteriores a la v2 del módulo de comandas
        tryExecute("ALTER TABLE pedidos ADD COLUMN notes TEXT DEFAULT ''");

        // ── Índices de bar (idempotentes con IF NOT EXISTS) ───────────────────
        tryExecute("CREATE INDEX IF NOT EXISTS idx_pedido_items_ped ON pedido_items(pedido_id)");
        tryExecute("CREATE INDEX IF NOT EXISTS idx_pedidos_mesa     ON pedidos(mesa_id)");
        tryExecute("CREATE INDEX IF NOT EXISTS idx_pedidos_status   ON pedidos(status)");
        tryExecute("CREATE INDEX IF NOT EXISTS idx_mesas_status     ON mesas(status)");

        // ── Mesas por defecto (solo si la tabla está vacía) ───────────────────
        // UNIQUE en number → INSERT OR IGNORE evita duplicados en reinicios
        seedMesas();

        // ── Usuario admin por defecto ─────────────────────────────────────────
        seedAdminUser();
    }

    /**
     * Crea usuario admin/admin123 si tabla users está vacía.
     * Usa la conexión local directamente porque DatabaseManager.getInstance()
     * aún no ha asignado el singleton (estaríamos en el constructor → recursión).
     */
    private void seedAdminUser() {
        try (Statement st = connection.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM users")) {
            if (rs.next() && rs.getInt(1) > 0) return;
        } catch (SQLException ignored) { return; }

        // Hash admin123 (mismo algoritmo que UserDAO: SHA-256 + salt + 10k iter)
        java.security.SecureRandom rng = new java.security.SecureRandom();
        byte[] saltBytes = new byte[16];
        rng.nextBytes(saltBytes);
        String salt = java.util.Base64.getEncoder().encodeToString(saltBytes);
        String hash;
        try {
            java.security.MessageDigest md = java.security.MessageDigest.getInstance("SHA-256");
            byte[] pwd = "admin123".getBytes(java.nio.charset.StandardCharsets.UTF_8);
            byte[] cur = new byte[saltBytes.length + pwd.length];
            System.arraycopy(saltBytes, 0, cur, 0, saltBytes.length);
            System.arraycopy(pwd, 0, cur, saltBytes.length, pwd.length);
            for (int i = 0; i < 10_000; i++) cur = md.digest(cur);
            hash = java.util.Base64.getEncoder().encodeToString(cur);
        } catch (java.security.NoSuchAlgorithmException e) {
            return;
        }

        String sql = """
            INSERT INTO users (username, full_name, role, password_hash, password_salt, active, created_at)
            VALUES ('admin', 'Administrador', 'ADMIN', ?, ?, 1, ?)
            """;
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, hash);
            ps.setString(2, salt);
            ps.setString(3, java.time.LocalDateTime.now().toString());
            ps.executeUpdate();
        } catch (SQLException ignored) {}
    }

    /** Inserta las 8 mesas predeterminadas del bar si no existen aún. */
    private void seedMesas() {
        // Verificar primero si ya hay mesas para no lanzar 8 tryExecute innecesarios
        try (Statement st = connection.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM mesas")) {
            if (rs.next() && rs.getInt(1) > 0) return;
        } catch (SQLException ignored) { return; }

        int[][] mesas = { {1,2},{2,2},{3,4},{4,4},{5,4},{6,6},{7,6},{8,8} };
        for (int[] m : mesas) {
            tryExecute("INSERT OR IGNORE INTO mesas (number, capacity, status) VALUES ("
                    + m[0] + "," + m[1] + ",'LIBRE')");
        }
    }

    private void tryExecute(String sql) {
        try (Statement st = connection.createStatement()) {
            st.execute(sql);
        } catch (SQLException ignored) { /* columna/tabla ya existe */ }
    }

    // ── Protección de archivos ────────────────────────────────────────────────

    private static void applyProtection(Path path) {
        applyAcl(path);
        applyPosix(path);
    }

    private static void applyAcl(Path path) {
        try {
            AclFileAttributeView view = Files.getFileAttributeView(path, AclFileAttributeView.class);
            if (view == null) return;
            UserPrincipalLookupService lookup = path.getFileSystem().getUserPrincipalLookupService();
            List<AclEntry> acl = new ArrayList<>();
            acl.add(AclEntry.newBuilder()
                    .setType(AclEntryType.ALLOW)
                    .setPrincipal(lookup.lookupPrincipalByName(System.getProperty("user.name")))
                    .setPermissions(EnumSet.allOf(AclEntryPermission.class))
                    .build());
            try {
                acl.add(AclEntry.newBuilder()
                        .setType(AclEntryType.ALLOW)
                        .setPrincipal(lookup.lookupPrincipalByName("SYSTEM"))
                        .setPermissions(EnumSet.allOf(AclEntryPermission.class))
                        .build());
            } catch (UserPrincipalNotFoundException ignored) {}
            view.setAcl(acl);
        } catch (Exception ignored) {}
    }

    private static void applyPosix(Path path) {
        try {
            PosixFileAttributeView view = Files.getFileAttributeView(path, PosixFileAttributeView.class);
            if (view == null) return;
            view.setPermissions(EnumSet.of(
                    PosixFilePermission.OWNER_READ,
                    PosixFilePermission.OWNER_WRITE,
                    PosixFilePermission.OWNER_EXECUTE));
        } catch (Exception ignored) {}
    }

    // ── Cierre ────────────────────────────────────────────────────────────────

    public void close() {
        try {
            if (connection != null && !connection.isClosed()) connection.close();
        } catch (SQLException ignored) {}
    }
}
