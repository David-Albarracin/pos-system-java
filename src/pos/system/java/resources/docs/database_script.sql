-- ============================================================
--  Bar POS Manager — Script de Base de Datos SQLite
--  Unidades Tecnológicas de Santander (UTS) — Grupo E194
--  Programación Orientada a Objetos — I Semestre 2026
-- ============================================================
-- Ubicación del archivo: ~/Documents/PosSystem/pos_system.db
-- Motor:                 SQLite 3.x
-- Driver Java:           sqlite-jdbc-3.51.0.0.jar
-- ============================================================

PRAGMA foreign_keys = ON;

-- ------------------------------------------------------------
--  TABLA: products
--  Catálogo de productos del bar con precio, stock e imagen.
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS products (
    id            INTEGER PRIMARY KEY AUTOINCREMENT,
    name          TEXT    NOT NULL,
    description   TEXT    DEFAULT '',
    barcode       TEXT    NOT NULL,
    price         REAL    NOT NULL CHECK (price > 0),
    stock         INTEGER NOT NULL DEFAULT 0 CHECK (stock >= 0),
    category_id   INTEGER NOT NULL DEFAULT 1,
    category_name TEXT    NOT NULL DEFAULT 'General',
    image_path    TEXT    DEFAULT ''
);

-- ------------------------------------------------------------
--  TABLA: sales
--  Cabecera de cada venta registrada.
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS sales (
    id             INTEGER PRIMARY KEY AUTOINCREMENT,
    date           TEXT    NOT NULL,                   -- ISO-8601: 'YYYY-MM-DDTHH:MM:SS'
    customer_name  TEXT    NOT NULL DEFAULT 'Cliente General',
    payment_method TEXT    NOT NULL DEFAULT 'Efectivo',
    total          REAL    NOT NULL DEFAULT 0 CHECK (total >= 0)
);

-- ------------------------------------------------------------
--  TABLA: sale_items
--  Líneas de detalle de cada venta.
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS sale_items (
    id           INTEGER PRIMARY KEY AUTOINCREMENT,
    sale_id      INTEGER NOT NULL,
    product_id   INTEGER NOT NULL,
    product_name TEXT    NOT NULL,       -- snapshot del nombre al momento de la venta
    quantity     INTEGER NOT NULL CHECK (quantity > 0),
    unit_price   REAL    NOT NULL CHECK (unit_price > 0),
    FOREIGN KEY (sale_id) REFERENCES sales(id) ON DELETE CASCADE
);

-- ------------------------------------------------------------
--  TABLA: mesas
--  Mesas físicas del bar.
--  status: LIBRE | OCUPADA | CUENTA_PENDIENTE
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS mesas (
    id               INTEGER PRIMARY KEY AUTOINCREMENT,
    number           INTEGER NOT NULL UNIQUE,
    capacity         INTEGER NOT NULL DEFAULT 4 CHECK (capacity > 0),
    status           TEXT    NOT NULL DEFAULT 'LIBRE'
                         CHECK (status IN ('LIBRE','OCUPADA','CUENTA_PENDIENTE')),
    active_pedido_id INTEGER             -- NULL cuando está LIBRE
);

-- ------------------------------------------------------------
--  TABLA: caja_sessions
--  Sesiones de apertura y cierre de caja registradora.
--  status: ABIERTA | CERRADA
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS caja_sessions (
    id               INTEGER PRIMARY KEY AUTOINCREMENT,
    open_time        TEXT    NOT NULL,
    close_time       TEXT,               -- NULL si la sesión sigue abierta
    opening_amount   REAL    NOT NULL DEFAULT 0 CHECK (opening_amount >= 0),
    closing_amount   REAL                CHECK (closing_amount >= 0),
    total_sales      REAL    NOT NULL DEFAULT 0,
    sales_count      INTEGER NOT NULL DEFAULT 0,
    status           TEXT    NOT NULL DEFAULT 'ABIERTA'
                         CHECK (status IN ('ABIERTA','CERRADA'))
);

-- ------------------------------------------------------------
--  TABLA: pedidos
--  Comandas (órdenes) abiertas por mesa.
--  status: ABIERTO | CUENTA_ENVIADA | CERRADO
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS pedidos (
    id           INTEGER PRIMARY KEY AUTOINCREMENT,
    mesa_id      INTEGER NOT NULL,
    mesa_number  INTEGER NOT NULL,
    open_time    TEXT    NOT NULL,
    close_time   TEXT,                   -- NULL mientras está activo
    status       TEXT    NOT NULL DEFAULT 'ABIERTO'
                     CHECK (status IN ('ABIERTO','CUENTA_ENVIADA','CERRADO')),
    notes        TEXT    DEFAULT '',
    FOREIGN KEY (mesa_id) REFERENCES mesas(id)
);

-- ------------------------------------------------------------
--  TABLA: pedido_items
--  Ítems de cada comanda.
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS pedido_items (
    id           INTEGER PRIMARY KEY AUTOINCREMENT,
    pedido_id    INTEGER NOT NULL,
    product_id   INTEGER NOT NULL,
    product_name TEXT    NOT NULL,       -- snapshot del nombre al momento del pedido
    quantity     INTEGER NOT NULL CHECK (quantity > 0),
    unit_price   REAL    NOT NULL CHECK (unit_price > 0),
    FOREIGN KEY (pedido_id) REFERENCES pedidos(id) ON DELETE CASCADE
);

-- ============================================================
--  ÍNDICES para optimizar consultas frecuentes
-- ============================================================
CREATE INDEX IF NOT EXISTS idx_sale_items_sale   ON sale_items  (sale_id);
CREATE INDEX IF NOT EXISTS idx_sale_items_prod   ON sale_items  (product_id);
CREATE INDEX IF NOT EXISTS idx_pedido_items_ped  ON pedido_items(pedido_id);
CREATE INDEX IF NOT EXISTS idx_pedidos_mesa      ON pedidos     (mesa_id);
CREATE INDEX IF NOT EXISTS idx_pedidos_status    ON pedidos     (status);
CREATE INDEX IF NOT EXISTS idx_sales_date        ON sales       (date);
CREATE INDEX IF NOT EXISTS idx_mesas_status      ON mesas       (status);

-- ============================================================
--  DATOS DE MUESTRA — Categorías y productos iniciales
--  (el sistema los inserta automáticamente en el primer arranque)
-- ============================================================

-- Cervezas
INSERT OR IGNORE INTO products (name, description, barcode, price, stock, category_id, category_name)
VALUES
  ('Cerveza Club Colombia 330ml', 'Lager premium colombiana',     'CRV-001',  5000, 120, 1, 'Cervezas'),
  ('Cerveza Águila 330ml',        'Lager colombiana',             'CRV-002',  4500, 150, 1, 'Cervezas'),
  ('Cerveza Heineken 330ml',      'Lager holandesa importada',    'CRV-003',  8000,  60, 1, 'Cervezas'),
  ('Cerveza Corona 330ml',        'Lager mexicana con limón',     'CRV-004',  8500,  50, 1, 'Cervezas'),
  ('Cerveza Artesanal IPA 500ml', 'India Pale Ale cítrica',       'CRV-005', 14000,  30, 1, 'Cervezas');

-- Licores
INSERT OR IGNORE INTO products (name, description, barcode, price, stock, category_id, category_name)
VALUES
  ('Aguardiente Antioqueño 750ml', 'Sin azúcar',              'LIC-001', 28000, 20, 2, 'Licores'),
  ('Ron Medellín Añejo 750ml',     'Ron añejo colombiano',    'LIC-002', 45000, 15, 2, 'Licores'),
  ('Tequila José Cuervo 750ml',    'Tequila plata',           'LIC-003', 52000, 10, 2, 'Licores'),
  ('Whisky Old Parr 750ml',        'Scotch Whisky 12 años',   'LIC-004', 95000,  8, 2, 'Licores'),
  ('Vodka Absolut 750ml',          'Vodka sueco premium',     'LIC-005', 60000, 12, 2, 'Licores'),
  ('Copa de Vino Tinto',           'Vino tinto de la casa',   'LIC-006', 15000, 50, 2, 'Licores');

-- Cocteles (stock 999 = ilimitado)
INSERT OR IGNORE INTO products (name, description, barcode, price, stock, category_id, category_name)
VALUES
  ('Cuba Libre',       'Ron, Coca-Cola y limón',              'COC-001', 16000, 999, 3, 'Cocteles'),
  ('Mojito',           'Ron, hierbabuena, limón y azúcar',    'COC-002', 18000, 999, 3, 'Cocteles'),
  ('Margarita',        'Tequila, triple sec y limón',         'COC-003', 20000, 999, 3, 'Cocteles'),
  ('Gin Tonic',        'Gin con agua tónica y limón',         'COC-004', 18000, 999, 3, 'Cocteles'),
  ('Daiquiri de Fresa','Ron, fresa y limón',                  'COC-005', 20000, 999, 3, 'Cocteles');

-- Mesas por defecto
INSERT OR IGNORE INTO mesas (number, capacity, status) VALUES
  (1, 2, 'LIBRE'),
  (2, 2, 'LIBRE'),
  (3, 4, 'LIBRE'),
  (4, 4, 'LIBRE'),
  (5, 4, 'LIBRE'),
  (6, 6, 'LIBRE'),
  (7, 6, 'LIBRE'),
  (8, 8, 'LIBRE');

-- ============================================================
--  DIAGRAMA ENTIDAD-RELACIÓN (descripción textual)
--  Ver archivo PROYECTO.md para el diagrama Mermaid renderizable
-- ============================================================
--
--  products  ──<  sale_items  >──  sales
--                                    │
--                            (venta al cerrar pedido)
--
--  mesas  ──<  pedidos  >──  pedido_items  >──  products (ref)
--    │              │
--    └─ active_pedido_id (FK → pedidos.id, nullable)
--
--  caja_sessions   (independiente, acumula totales de sales)
--
-- ============================================================
