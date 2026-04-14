# Bar POS Manager

**Sistema de Punto de Venta para Bar**  
Unidades Tecnológicas de Santander (UTS) — Grupo E194  
Programación Orientada a Objetos — 2026

---

## Integrantes

| Nombre | Rol |
|--------|-----|
| Edgar Benjamin David Albarracin Sanabria | Desarrollador |
| Jonatan David Herrera Angarita | Desarrollador |

**Instructor:** Carlos Adolfo Beltran Castro

---

## Descripción

Bar POS Manager es una aplicación de escritorio desarrollada en Java con interfaz gráfica Swing que implementa un sistema completo de punto de venta orientado a bares. El sistema permite gestionar mesas, pedidos, inventario de productos con imágenes, sesiones de caja y un historial de ventas con filtros.

---

## Tecnologías

| Componente | Detalle |
|------------|---------|
| Lenguaje | Java 21+ |
| Interfaz gráfica | Java Swing (Nimbus Look & Feel) |
| Base de datos | SQLite 3.51 (archivo local) |
| Driver JDBC | `sqlite-jdbc-3.51.0.0.jar` |
| IDE | NetBeans (proyecto Ant) |
| Arquitectura | MVC (Modelo – Vista – Controlador) |

---

## Características del sistema

### Mesas
- Visualización en grid con tarjetas de color por estado
  - **Verde** — Libre
  - **Ámbar** — Ocupada (pedido activo)
  - **Rojo** — Cuenta pendiente de cobro
- Crear y eliminar mesas con capacidad configurable
- Clic en una mesa → abre el Mostrador en modo mesa

### Mostrador (Punto de Venta)
- **Modo mostrador**: venta directa sin mesa asignada
- **Modo mesa**: gestión del pedido de una mesa específica
- Grid de productos con imagen, precio y nombre
- Búsqueda en tiempo real y filtrado por categoría
- Agregar productos con un clic (cantidad acumulable)
- Flujo de mesa:
  1. Mesa libre → se crea pedido automáticamente
  2. Mesa ocupada → se pueden agregar productos libremente
  3. Enviar cuenta → bloquea agregar; solo permite cobrar
  4. Cobrar y cerrar → registra la venta, libera la mesa
- Función **"Enviar a Mesa"** desde mostrador normal

### Caja
- Apertura con monto inicial
- Cierre con monto de arqueo (muestra diferencia esperado vs real)
- Solo permite vender/operar si la caja está abierta
- Historial de sesiones de caja con totales

### Productos
- Vista lista (tabla) y vista grid con imágenes
- Agregar imagen por producto (JPG, PNG, GIF)
- Imágenes almacenadas en `~/Documents/PosSystem/images/`
- Categorías del bar: Cervezas, Licores, Cocteles, Bebidas No Alcohólicas, Snacks / Picada, Comida, Otros

### Historial de Ventas
- Tabla con todas las transacciones
- Filtros: Todas / Hoy / Ayer / Esta semana / Este mes / Por fecha (rango)
- Detalle completo de cada venta (ítems, cantidades, precios)
- Estadísticas: ventas totales, ingresos totales, ventas de hoy, ingresos de hoy

### Dashboard
- Resumen general: total productos, stock bajo, ventas del día, ingresos del día

---

## Arquitectura

```
pos-system-java/
├── src/pos/system/java/
│   ├── PosSystemJava.java          # Clase principal (main)
│   │
│   ├── model/                      # Capa de datos (POJOs)
│   │   ├── Product.java
│   │   ├── Category.java
│   │   ├── Sale.java
│   │   ├── SaleItem.java
│   │   ├── Mesa.java               # Estado: LIBRE / OCUPADA / CUENTA_PENDIENTE
│   │   ├── Pedido.java             # Estado: ABIERTO / CUENTA_ENVIADA / CERRADO
│   │   └── CajaSession.java        # Estado: ABIERTA / CERRADA
│   │
│   ├── dao/                        # Acceso a datos (SQLite)
│   │   ├── DatabaseManager.java    # Singleton de conexión + creación de esquema
│   │   ├── ProductDAO.java
│   │   ├── SaleDAO.java
│   │   ├── MesaDAO.java
│   │   ├── PedidoDAO.java
│   │   └── CajaDAO.java
│   │
│   ├── controller/                 # Lógica de negocio
│   │   ├── ProductController.java
│   │   ├── SaleController.java
│   │   ├── MesaController.java
│   │   └── CajaController.java
│   │
│   ├── view/                       # Interfaz gráfica (Swing)
│   │   ├── MainFrame.java          # Ventana principal + navegación sidebar
│   │   ├── panels/
│   │   │   ├── DashboardPanel.java
│   │   │   ├── MesasPanel.java
│   │   │   ├── SalePanel.java      # Mostrador (modo mostrador + modo mesa)
│   │   │   ├── ProductPanel.java
│   │   │   ├── HistoryPanel.java
│   │   │   └── CajaPanel.java
│   │   └── dialogs/
│   │       ├── ProductDialog.java
│   │       ├── SaleDetailDialog.java
│   │       └── MesaPedidoDialog.java
│   │
│   └── util/
│       ├── UITheme.java            # Paleta de colores, tipografía, fábricas de botones
│       └── ImageUtil.java          # Carga/copia de imágenes de producto
│
└── lib/
    └── sqlite-jdbc-3.51.0.0.jar
```

---

## Base de datos

El archivo de base de datos se almacena en:

```
~/Documents/PosSystem/pos_system.db
```

Las imágenes de productos se guardan en:

```
~/Documents/PosSystem/images/
```

### Tablas

| Tabla | Descripción |
|-------|-------------|
| `products` | Catálogo de productos con precio, stock e imagen |
| `categories` | Categorías de productos |
| `sales` | Ventas registradas |
| `sale_items` | Ítems de cada venta |
| `mesas` | Mesas del bar con estado actual |
| `pedidos` | Pedidos activos e históricos por mesa |
| `pedido_items` | Ítems de cada pedido |
| `caja_sessions` | Sesiones de apertura/cierre de caja |

### Protección del archivo

Al crear la base de datos por primera vez, el sistema aplica permisos de sistema operativo:
- **Windows**: ACL NTFS — solo el propietario y SYSTEM pueden leer/escribir
- **Linux/macOS**: permisos `rwx------` (700)

---

## Instalación y ejecución

### Requisitos

- Java 21 o superior instalado
- NetBeans IDE (recomendado) o cualquier IDE compatible con proyectos Ant

### Desde NetBeans

1. Abrir el proyecto: `File → Open Project` → seleccionar la carpeta `pos-system-java`
2. Verificar que `lib/sqlite-jdbc-3.51.0.0.jar` esté en el classpath (ya configurado)
3. Ejecutar con `F6` o `Run → Run Project`

### Desde línea de comandos

```bash
# Compilar
javac -cp "lib/sqlite-jdbc-3.51.0.0.jar" \
      -d build/classes \
      -sourcepath src \
      $(find src -name "*.java" | tr '\n' ' ')

# Copiar recursos (iconos)
cp -r src/pos/system/java/resources build/classes/pos/system/java/

# Ejecutar
java -cp "build/classes:lib/sqlite-jdbc-3.51.0.0.jar" \
     pos.system.java.PosSystemJava
```

> En Windows usar `;` en lugar de `:` como separador del classpath.

---

## Datos de muestra

Al ejecutar por primera vez, el sistema carga automáticamente:

- **27 productos** distribuidos en 6 categorías de bar (Cervezas, Licores, Cocteles, Bebidas No Alcohólicas, Snacks, Comida)
- **8 mesas** con capacidades variadas (2, 2, 4, 4, 4, 6, 6, 8 personas)

---

## Flujo de trabajo típico

```
1. Abrir Caja
   └── Caja → "Abrir Caja" → ingresar monto inicial

2. Atender una mesa
   └── Mesas → clic en mesa libre
       → Mostrador se abre en modo mesa
       → Agregar productos del grid (clic = +1)
       → "Enviar Cuenta" cuando el cliente pida la cuenta
       → "Cobrar y Cerrar" → seleccionar método de pago → mesa liberada

3. Venta directa (mostrador / para llevar)
   └── Mostrador → agregar productos → "PAGAR"

4. Cerrar Caja
   └── Caja → "Cerrar Caja" → ingresar monto de arqueo

5. Revisar ventas del día
   └── Historial → filtrar por "Hoy"
```

---

## Paleta de colores UI

| Token | Color | Uso |
|-------|-------|-----|
| `PRIMARY` | `#2563EB` | Botones principales, nav activo |
| `SUCCESS` | `#10B981` | Confirmaciones, total de venta |
| `WARNING` | `#F59E0B` | Acento barra lateral, mesas ocupadas |
| `DANGER` | `#EF4444` | Eliminar, cancelar, alertas |
| `PURPLE` | `#8B5CF6` | Historial, detalles |
| `SIDEBAR_BG` | `#0F172A` | Fondo sidebar |

---

## Licencia

Proyecto académico — Unidades Tecnológicas de Santander (UTS)  
Uso educativo. No para distribución comercial.
