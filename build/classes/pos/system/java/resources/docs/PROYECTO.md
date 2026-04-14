# Bar POS Manager

**Proyecto del Taller de Panel Administrativo**
Tecnología de Desarrollos de Sistemas Informáticos
📅 I Semestre 2026
👨‍🏫 Profesor: Mag. Carlos Adolfo Beltrán Castro
👨‍💻 Estudiantes:
- Edgar Benjamin David Albarracin Sanabria — CC: 1007438988
- Jonatan David Herrera Angarita — CC: 1005331212

---

> **Imagen de Pantalla Inicial con Menú del Proyecto**
> *./Screenshot 2026-04-14 104419*

---

## Descripción del Proyecto

Este proyecto es un **Sistema de Punto de Venta (POS) para Bar** desarrollado con **Java SE + Swing**. Simula el ciclo completo de atención en un establecimiento de bar: apertura de caja, gestión de mesas, toma de pedidos, cobro y registro de ventas.

Incluye navegación moderna entre diferentes secciones mediante una barra lateral tipo dashboard, visualización de productos con imágenes en cuadrícula, y la funcionalidad completa de los CRUD de **Productos** y **Mesas**, ambos con acceso directo a la base de datos SQLite.

---

## Estructura del Proyecto

### Menú de Navegación (Barra Lateral)

**Sección BAR**
- **Mesas** — Mapa visual de las mesas del bar; gestión de pedidos por mesa
- **Caja** — Apertura y cierre de sesión de caja registradora
- **Mostrador** — Punto de venta directo (modo mostrador y modo mesa)

**Sección INVENTARIO**
- **Productos** — CRUD completo del catálogo de productos con imágenes
- **Dashboard** — Resumen de estadísticas (ventas, ingresos, stock)
- **Historial** — Registro de todas las ventas con filtros por fecha

---

### Vistas / CRUD

#### CRUD 1 — Productos *(Edgar Benjamin David Albarracin Sanabria)*

Gestión completa del catálogo de productos del bar.

| Operación | Descripción |
|-----------|-------------|
| **Crear** | Formulario con nombre, código, descripción, precio, stock, categoría e imagen |
| **Leer** | Vista tabla y vista grid con imágenes de producto |
| **Actualizar** | Diálogo de edición con precarga de datos actuales |
| **Eliminar** | Confirmación antes de borrar; actualiza la tabla/grid en tiempo real |

**Categorías disponibles:** Cervezas · Licores · Cocteles · Bebidas No Alcohólicas · Snacks/Picada · Comida · Otros

Archivos principales:
- `ProductPanel.java` — Vista con toggle lista/grid
- `ProductDialog.java` — Formulario crear/editar con selector de imagen
- `ProductController.java` — Validaciones de negocio
- `ProductDAO.java` — Acceso a la tabla `products` en SQLite

---

#### CRUD 2 — Mesas *(Jonatan David Herrera Angarita)*

Gestión de las mesas físicas del bar y sus pedidos activos.

| Operación | Descripción |
|-----------|-------------|
| **Crear** | Agregar nueva mesa con número y capacidad personalizados |
| **Leer** | Grid visual de tarjetas de colores por estado (Libre / Ocupada / Cuenta pendiente) |
| **Actualizar** | Cambio de estado mediante el flujo de pedido: LIBRE → OCUPADA → CUENTA_PENDIENTE → LIBRE |
| **Eliminar** | Solo mesas en estado LIBRE; confirmación previa |

**Flujo de atención:**
1. Clic en mesa libre → Mostrador en modo mesa
2. Agregar productos del catálogo (clic = +1 ítem)
3. "Enviar Cuenta" → bloquea nuevos ítems
4. "Cobrar y Cerrar" → registra venta, libera la mesa

Archivos principales:
- `MesasPanel.java` — Vista grid de mesas
- `MesaController.java` — Lógica de apertura/cierre de pedidos
- `MesaDAO.java` — Acceso a la tabla `mesas` en SQLite
- `PedidoDAO.java` — Acceso a las tablas `pedidos` y `pedido_items`

---

### Salir

El sistema cierra la conexión SQLite al salir (ShutdownHook registrado en `PosSystemJava.java`) y muestra confirmación al usuario.

---

## Diagrama Entidad-Relación

```mermaid
erDiagram
    products {
        INTEGER id PK
        TEXT    name
        TEXT    description
        TEXT    barcode
        REAL    price
        INTEGER stock
        INTEGER category_id
        TEXT    category_name
        TEXT    image_path
    }

    sales {
        INTEGER id PK
        TEXT    date
        TEXT    customer_name
        TEXT    payment_method
        REAL    total
    }

    sale_items {
        INTEGER id PK
        INTEGER sale_id FK
        INTEGER product_id
        TEXT    product_name
        INTEGER quantity
        REAL    unit_price
    }

    mesas {
        INTEGER id PK
        INTEGER number
        INTEGER capacity
        TEXT    status
        INTEGER active_pedido_id FK
    }

    pedidos {
        INTEGER id PK
        INTEGER mesa_id FK
        INTEGER mesa_number
        TEXT    open_time
        TEXT    close_time
        TEXT    status
        TEXT    notes
    }

    pedido_items {
        INTEGER id PK
        INTEGER pedido_id FK
        INTEGER product_id
        TEXT    product_name
        INTEGER quantity
        REAL    unit_price
    }

    caja_sessions {
        INTEGER id PK
        TEXT    open_time
        TEXT    close_time
        REAL    opening_amount
        REAL    closing_amount
        REAL    total_sales
        INTEGER sales_count
        TEXT    status
    }

    sales       ||--o{ sale_items    : "contiene"
    mesas       ||--o{ pedidos       : "genera"
    pedidos     ||--o{ pedido_items  : "contiene"
    mesas       |o--o| pedidos       : "activo"
```

### Descripción de relaciones

| Relación | Cardinalidad | Descripción |
|----------|-------------|-------------|
| `sales` → `sale_items` | 1 : N | Una venta tiene uno o más ítems |
| `mesas` → `pedidos` | 1 : N | Una mesa puede tener múltiples pedidos históricos |
| `pedidos` → `pedido_items` | 1 : N | Un pedido tiene uno o más ítems |
| `mesas.active_pedido_id` → `pedidos` | 1 : 0‥1 | Referencia al pedido abierto actualmente (NULL si está libre) |
| `caja_sessions` | independiente | Acumula los totales de ventas por turno de caja |

> **Nota:** `sale_items.product_id` y `pedido_items.product_id` guardan una referencia lógica al producto, pero almacenan `product_name` y `unit_price` como **snapshot** para preservar el histórico aunque el producto cambie de precio o sea eliminado.

---

## Conexión a Base de Datos

### Tecnología

- **Motor:** SQLite 3.x (archivo embebido, sin servidor)
- **Driver:** `sqlite-jdbc-3.51.0.0.jar`
- **Ubicación del archivo:** `~/Documents/PosSystem/pos_system.db`
- **Imágenes de productos:** `~/Documents/PosSystem/images/`

### Implementación — Patrón Singleton

```java
// DatabaseManager.java — conexión única durante toda la ejecución
public static DatabaseManager getInstance() {
    if (instance == null) instance = new DatabaseManager();
    return instance;
}

public Connection getConnection() { return connection; }
```

### Creación automática del esquema

Al ejecutar por primera vez, `DatabaseManager` crea todas las tablas automáticamente:

```java
// Extracto de createSchema()
st.execute("""
    CREATE TABLE IF NOT EXISTS products (
        id            INTEGER PRIMARY KEY AUTOINCREMENT,
        name          TEXT    NOT NULL,
        barcode       TEXT    NOT NULL,
        price         REAL    NOT NULL,
        stock         INTEGER NOT NULL DEFAULT 0,
        category_id   INTEGER NOT NULL DEFAULT 1,
        category_name TEXT    NOT NULL DEFAULT 'General',
        image_path    TEXT    DEFAULT ''
    )
""");
```

### Protección del archivo de BD

Al crearse por primera vez, el sistema aplica restricciones de sistema operativo:

| Sistema Operativo | Mecanismo | Efecto |
|-------------------|-----------|--------|
| Windows | ACL NTFS (`AclFileAttributeView`) | Solo el propietario del proceso y SYSTEM pueden leer/escribir |
| Linux / macOS | POSIX (`PosixFileAttributeView`) | Permisos `rwx------` (700) |

---

## Script SQL

El script completo de creación del esquema se encuentra en:

```
src/pos/system/java/resources/docs/database_script.sql
```

Incluye:
- Sentencias `CREATE TABLE IF NOT EXISTS` para las 7 tablas
- Restricciones `CHECK` y `FOREIGN KEY`
- Índices para optimizar consultas frecuentes
- Datos de muestra de productos y mesas
- Activación de claves foráneas (`PRAGMA foreign_keys = ON`)

---

## Tecnologías Usadas

| Tecnología | Versión | Uso |
|------------|---------|-----|
| Java SE | 21+ | Lenguaje principal |
| Java Swing | JDK incluido | Interfaz gráfica de escritorio |
| Nimbus Look & Feel | JDK incluido | Tema visual base |
| SQLite | 3.x | Base de datos local embebida |
| sqlite-jdbc | 3.51.0.0 | Driver de conexión Java → SQLite |
| NetBeans IDE | 21+ | Entorno de desarrollo (proyecto Ant) |
| Git | — | Control de versiones |

### Patrones de diseño aplicados

| Patrón | Implementación |
|--------|---------------|
| MVC | Separación en capas `model` / `dao+controller` / `view` |
| Singleton | `DatabaseManager` — única conexión a la BD |
| DAO (Data Access Object) | `ProductDAO`, `SaleDAO`, `MesaDAO`, `PedidoDAO`, `CajaDAO` |
| Observer (simplificado) | `DocumentListener` en campos de búsqueda en tiempo real |
| State | `Mesa.Status` (LIBRE / OCUPADA / CUENTA_PENDIENTE) y `Pedido.Status` (ABIERTO / CUENTA_ENVIADA / CERRADO) |
| Factory | `UITheme` — fábrica de botones, tarjetas y estilos de tabla |

---

## Instalación y Ejecución

### Requisitos previos

- Java Development Kit (JDK) 21 o superior
- NetBeans IDE 21+ (o cualquier IDE compatible con proyectos Ant)

### Desde NetBeans

```
1. File → Open Project → seleccionar carpeta pos-system-java
2. Verificar que lib/sqlite-jdbc-3.51.0.0.jar está en el classpath
3. Presionar F6  (Run Project)
```

El sistema crea automáticamente la base de datos y carga los datos de muestra en el primer inicio.

### Desde línea de comandos (Windows)

```batch
:: Compilar
javac -cp "lib\sqlite-jdbc-3.51.0.0.jar" ^
      -d build\classes -sourcepath src ^
      src\pos\system\java\PosSystemJava.java

:: Copiar iconos
xcopy /E /I src\pos\system\java\resources build\classes\pos\system\java\resources

:: Ejecutar
java -cp "build\classes;lib\sqlite-jdbc-3.51.0.0.jar" ^
     pos.system.java.PosSystemJava
```

### Desde línea de comandos (Linux / macOS)

```bash
# Compilar
javac -cp "lib/sqlite-jdbc-3.51.0.0.jar" \
      -d build/classes -sourcepath src \
      $(find src -name "*.java" | tr '\n' ' ')

# Copiar iconos
cp -r src/pos/system/java/resources build/classes/pos/system/java/

# Ejecutar
java -cp "build/classes:lib/sqlite-jdbc-3.51.0.0.jar" \
     pos.system.java.PosSystemJava
```

---

## Estructura de Archivos del Proyecto

```
pos-system-java/
├── src/pos/system/java/
│   ├── PosSystemJava.java               ← main() — arranque del sistema
│   ├── model/
│   │   ├── Product.java                 ← Producto con precio, stock, imagen
│   │   ├── Category.java                ← Categoría de producto
│   │   ├── Sale.java                    ← Cabecera de venta
│   │   ├── SaleItem.java                ← Línea de venta
│   │   ├── Mesa.java                    ← Mesa (LIBRE/OCUPADA/CUENTA_PENDIENTE)
│   │   ├── Pedido.java                  ← Comanda de mesa
│   │   └── CajaSession.java             ← Sesión de caja
│   ├── dao/
│   │   ├── DatabaseManager.java         ← Singleton SQLite + creación de esquema
│   │   ├── ProductDAO.java              ← CRUD tabla products
│   │   ├── SaleDAO.java                 ← INSERT + consultas tabla sales
│   │   ├── MesaDAO.java                 ← CRUD tabla mesas
│   │   ├── PedidoDAO.java               ← CRUD tablas pedidos/pedido_items
│   │   └── CajaDAO.java                 ← CRUD tabla caja_sessions
│   ├── controller/
│   │   ├── ProductController.java       ← Validaciones de producto
│   │   ├── SaleController.java          ← Flujo de confirmación de venta
│   │   ├── MesaController.java          ← Flujo de pedido por mesa
│   │   └── CajaController.java          ← Apertura/cierre de caja
│   ├── view/
│   │   ├── MainFrame.java               ← Ventana principal + sidebar
│   │   ├── panels/
│   │   │   ├── DashboardPanel.java
│   │   │   ├── MesasPanel.java          ← Grid visual de mesas
│   │   │   ├── SalePanel.java           ← Mostrador (modo mostrador + modo mesa)
│   │   │   ├── ProductPanel.java        ← Vista lista/grid de productos
│   │   │   ├── HistoryPanel.java        ← Historial con filtros
│   │   │   └── CajaPanel.java           ← Control de sesión de caja
│   │   └── dialogs/
│   │       ├── ProductDialog.java       ← Formulario crear/editar producto
│   │       └── SaleDetailDialog.java    ← Detalle de venta
│   ├── util/
│   │   ├── UITheme.java                 ← Tema visual centralizado
│   │   └── ImageUtil.java               ← Manejo de imágenes de producto
│   └── resources/
│       ├── icons/                       ← Iconos de la interfaz (PNG 18×18)
│       └── docs/
│           ├── PROYECTO.md              ← Este documento
│           └── database_script.sql      ← Script SQL del esquema
├── lib/
│   └── sqlite-jdbc-3.51.0.0.jar
├── build.xml                            ← Script Ant (NetBeans)
└── README.md                            ← Guía de instalación y uso
```

---

*Unidades Tecnológicas de Santander (UTS) — Grupo E194 — POO 2026*
