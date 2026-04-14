# -*- coding: utf-8 -*-
"""
gen_docx.py  - Bar POS Manager - PROYECTO.docx
Diseno basado en plantilla de referencia UTS + APA 7a edicion
"""

import os, sys
from docx import Document
from docx.shared  import Pt, Cm, Inches, RGBColor
from docx.enum.text    import WD_ALIGN_PARAGRAPH, WD_LINE_SPACING
from docx.oxml.ns      import qn
from docx.oxml         import OxmlElement

# ── Rutas ─────────────────────────────────────────────────────────────────────
BASE       = os.path.dirname(os.path.abspath(__file__))
OUT        = os.path.join(BASE, "src","pos","system","java","resources","docs","PROYECTO.docx")
SCREENSHOT = os.path.join(BASE, "src","pos","system","java","resources","docs",
                          "Screenshot 2026-04-14 104419.png")

# ── Documento base ─────────────────────────────────────────────────────────────
doc = Document()

# Pagina Letter (igual que referencia)
sec = doc.sections[0]
sec.page_width    = Cm(21.59)
sec.page_height   = Cm(27.94)
sec.left_margin   = Cm(3.00)
sec.right_margin  = Cm(2.96)
sec.top_margin    = Cm(2.60)
sec.bottom_margin = Cm(2.22)

# ── Configurar estilos globales ───────────────────────────────────────────────
def cfg_style(sname, fname, fsize, bold=None, italic=None,
              color=None, before=0, after=0,
              line_rule=WD_LINE_SPACING.DOUBLE, align=None):
    st = doc.styles[sname]
    st.font.name = fname
    st.font.size = Pt(fsize)
    if bold   is not None: st.font.bold   = bold
    if italic is not None: st.font.italic = italic
    if color: st.font.color.rgb = color
    pf = st.paragraph_format
    pf.line_spacing_rule = line_rule
    pf.space_before = Pt(before)
    pf.space_after  = Pt(after)
    if align is not None: pf.alignment = align

cfg_style('Normal',    'Times New Roman', 12,
          before=0, after=6, line_rule=WD_LINE_SPACING.DOUBLE)

cfg_style('Heading 1', 'Century Gothic',  11, bold=True,  italic=False,
          color=RGBColor(0,0,0), before=12, after=6,
          line_rule=WD_LINE_SPACING.DOUBLE)

cfg_style('Heading 2', 'Century Gothic',  11, bold=True,  italic=False,
          color=RGBColor(0,0,0), before=8, after=4,
          line_rule=WD_LINE_SPACING.DOUBLE)

cfg_style('Heading 3', 'Century Gothic',  11, bold=True,  italic=True,
          color=RGBColor(0,0,0), before=6, after=3,
          line_rule=WD_LINE_SPACING.DOUBLE)

# ── XML helpers ───────────────────────────────────────────────────────────────
def _set_run_xml_font(run, fname, fsize_pt, bold=None, italic=None, color=None):
    """Aplica fuente directamente en XML del run para garantizar renderizado."""
    rPr = run._r.get_or_add_rPr()
    # rFonts
    rf = OxmlElement('w:rFonts')
    rf.set(qn('w:ascii'),    fname)
    rf.set(qn('w:hAnsi'),    fname)
    rf.set(qn('w:eastAsia'), fname)
    ex = rPr.find(qn('w:rFonts'))
    if ex is not None: rPr.remove(ex)
    rPr.insert(0, rf)
    # Tamanio
    half = str(int(fsize_pt * 2))
    for tag in ['w:sz', 'w:szCs']:
        ex = rPr.find(qn(tag))
        if ex is not None: rPr.remove(ex)
    for tag in ['w:sz', 'w:szCs']:
        el = OxmlElement(tag); el.set(qn('w:val'), half); rPr.append(el)
    # Negrita
    if bold is not None:
        ex = rPr.find(qn('w:b'))
        if ex is not None: rPr.remove(ex)
        if bold:
            rPr.append(OxmlElement('w:b'))
    # Cursiva
    if italic is not None:
        ex = rPr.find(qn('w:i'))
        if ex is not None: rPr.remove(ex)
        if italic:
            rPr.append(OxmlElement('w:i'))
    # Color
    if color:
        ex = rPr.find(qn('w:color'))
        if ex is not None: rPr.remove(ex)
        c = OxmlElement('w:color')
        c.set(qn('w:val'), str(color))   # RGBColor es subclase de str ('RRGGBB')
        rPr.append(c)

def _para_fmt(p, align=None, before=0, after=6,
              rule=WD_LINE_SPACING.DOUBLE, indent_cm=None):
    pf = p.paragraph_format
    pf.line_spacing_rule = rule
    pf.space_before = Pt(before)
    pf.space_after  = Pt(after)
    if align       is not None: pf.alignment    = align
    if indent_cm   is not None: pf.left_indent  = Cm(indent_cm)

# ── Numero de pagina (cabecera derecha) ──────────────────────────────────────
def _add_page_number_header():
    sec = doc.sections[0]
    header = sec.header
    hp = header.paragraphs[0] if header.paragraphs else header.add_paragraph()
    hp.clear()
    hp.alignment = WD_ALIGN_PARAGRAPH.RIGHT
    run = hp.add_run()
    _set_run_xml_font(run, 'Times New Roman', 12)
    fc1 = OxmlElement('w:fldChar'); fc1.set(qn('w:fldCharType'), 'begin')
    run._r.append(fc1)
    instr = OxmlElement('w:instrText'); instr.set(qn('xml:space'),'preserve')
    instr.text = ' PAGE '; run._r.append(instr)
    fc2 = OxmlElement('w:fldChar'); fc2.set(qn('w:fldCharType'), 'end')
    run._r.append(fc2)

_add_page_number_header()

# ── Helpers de contenido ──────────────────────────────────────────────────────
def cover_line(text, size=12, bold=False, after=0):
    """Linea de portada: Arial, centrado."""
    p = doc.add_paragraph()
    _para_fmt(p, align=WD_ALIGN_PARAGRAPH.CENTER, before=6, after=after)
    if text:
        r = p.add_run(text)
        _set_run_xml_font(r, 'Arial', size, bold=bold)
    return p

def blank():
    p = doc.add_paragraph()
    _para_fmt(p, before=0, after=0)
    return p

def body(text, align=WD_ALIGN_PARAGRAPH.JUSTIFY):
    p = doc.add_paragraph(style='Normal')
    _para_fmt(p, align=align, before=0, after=6)
    r = p.add_run(text)
    _set_run_xml_font(r, 'Times New Roman', 12)
    return p

def h1(text):
    p = doc.add_paragraph(style='Heading 1')
    r = p.add_run(text.upper())
    _set_run_xml_font(r, 'Century Gothic', 11, bold=True,
                      color=RGBColor(0,0,0))
    return p

def h2(text):
    p = doc.add_paragraph(style='Heading 2')
    r = p.add_run(text)
    _set_run_xml_font(r, 'Century Gothic', 11, bold=True,
                      color=RGBColor(0,0,0))
    return p

def h3(text):
    p = doc.add_paragraph(style='Heading 3')
    r = p.add_run(text)
    _set_run_xml_font(r, 'Century Gothic', 11, bold=True, italic=True,
                      color=RGBColor(0,0,0))
    return p

def bullet(text):
    p = doc.add_paragraph(style='List Bullet')
    _para_fmt(p, indent_cm=1.27, before=0, after=3)
    r = p.add_run(text)
    _set_run_xml_font(r, 'Times New Roman', 12)
    return p

def numbered(n, text):
    p = doc.add_paragraph(style='Normal')
    _para_fmt(p, align=WD_ALIGN_PARAGRAPH.JUSTIFY, before=0, after=3,
              indent_cm=1.27)
    r = p.add_run('{0}. {1}'.format(n, text))
    _set_run_xml_font(r, 'Times New Roman', 12)
    return p

def code_block(text):
    for line in text.split('\n'):
        p = doc.add_paragraph()
        _para_fmt(p, rule=WD_LINE_SPACING.SINGLE, before=0, after=0,
                  indent_cm=1.5)
        r = p.add_run(line if line else ' ')
        _set_run_xml_font(r, 'Courier New', 9)

def page_break():
    doc.add_page_break()

# ── Indice / TOC ──────────────────────────────────────────────────────────────
def insert_toc():
    """Campo TOC que Word actualiza al abrir con Ctrl+A, F9."""
    p = doc.add_paragraph()
    _para_fmt(p, align=WD_ALIGN_PARAGRAPH.LEFT, before=0, after=0)
    r1 = p.add_run()
    fc1 = OxmlElement('w:fldChar'); fc1.set(qn('w:fldCharType'),'begin')
    r1._r.append(fc1)
    r2 = p.add_run()
    instr = OxmlElement('w:instrText')
    instr.set(qn('xml:space'),'preserve')
    instr.text = ' TOC \\o "1-3" \\h \\z \\u '
    r2._r.append(instr)
    r3 = p.add_run()
    fc2 = OxmlElement('w:fldChar'); fc2.set(qn('w:fldCharType'),'end')
    r3._r.append(fc2)
    return p

# ── Tabla APA (solo bordes horizontales) ────────────────────────────────────
def _clear_borders(cell):
    tc  = cell._tc
    tcP = tc.get_or_add_tcPr()
    tcB = OxmlElement('w:tcBorders')
    for s in ['top','bottom','left','right','insideH','insideV']:
        b = OxmlElement('w:'+s)
        b.set(qn('w:val'),'none'); b.set(qn('w:sz'),'0')
        b.set(qn('w:color'),'auto'); tcB.append(b)
    ex = tcP.find(qn('w:tcBorders'))
    if ex is not None: tcP.remove(ex)
    tcP.append(tcB)

def _set_border(cell, side, color='000000', sz=6):
    tc  = cell._tc
    tcP = tc.get_or_add_tcPr()
    tcB = tcP.find(qn('w:tcBorders'))
    if tcB is None: tcB = OxmlElement('w:tcBorders'); tcP.append(tcB)
    b = OxmlElement('w:'+side)
    b.set(qn('w:val'),'single'); b.set(qn('w:sz'),str(sz))
    b.set(qn('w:color'),color)
    ex = tcB.find(qn('w:'+side))
    if ex is not None: tcB.remove(ex)
    tcB.append(b)

def apa_table(headers, rows, note=None):
    all_rows = [headers] + rows
    n_cols   = len(headers)
    tbl = doc.add_table(rows=len(all_rows), cols=n_cols)
    tbl.style = 'Table Grid'
    for ri, row_data in enumerate(all_rows):
        row     = tbl.rows[ri]
        is_hdr  = (ri == 0)
        is_last = (ri == len(all_rows)-1)
        for ci, txt in enumerate(row_data):
            cell = row.cells[ci]
            _clear_borders(cell)
            cell.text = ''
            p = cell.paragraphs[0]
            p.paragraph_format.line_spacing_rule = WD_LINE_SPACING.DOUBLE
            p.paragraph_format.space_before = Pt(0)
            p.paragraph_format.space_after  = Pt(0)
            r = p.add_run(txt)
            _set_run_xml_font(r, 'Times New Roman', 12, bold=is_hdr)
            if ri == 0:
                _set_border(cell, 'top');    _set_border(cell, 'bottom')
            elif is_last:
                _set_border(cell, 'bottom')
    if note:
        p_note = doc.add_paragraph()
        _para_fmt(p_note, before=0, after=6, align=WD_ALIGN_PARAGRAPH.JUSTIFY)
        r_lbl  = p_note.add_run('Nota. ')
        _set_run_xml_font(r_lbl, 'Times New Roman', 12, italic=True)
        r_txt  = p_note.add_run(note)
        _set_run_xml_font(r_txt, 'Times New Roman', 12)
    return tbl

# =============================================================================
#  PORTADA
# =============================================================================
blank(); blank(); blank()
cover_line("BAR POS MANAGER", size=14, bold=True)
blank()
cover_line("EDGAR BENJAMIN DAVID ALBARRACIN SANABRIA")
cover_line("CC: 1007438988")
blank()
cover_line("JONATAN DAVID HERRERA ANGARITA")
cover_line("CC: 1005331212")
blank(); blank()
cover_line("INSTRUCTOR: MAG. CARLOS ADOLFO BELTRAN CASTRO")
blank(); blank()
cover_line("UNIDADES TECNOLOGICAS DE SANTANDER (UTS)")
cover_line("GRUPO E194")
cover_line("TALLER DE PANEL ADMINISTRATIVO")
cover_line("TECNOLOGIA DE DESARROLLOS DE SISTEMAS INFORMATICOS")
cover_line("BUCARAMANGA - SANTANDER")
cover_line("14/04/2026")

page_break()

# =============================================================================
#  TABLA DE CONTENIDO (INDICE)
# =============================================================================
h1("TABLA DE CONTENIDO")
blank()
insert_toc()
p_note_toc = doc.add_paragraph()
_para_fmt(p_note_toc, before=12, after=0, align=WD_ALIGN_PARAGRAPH.CENTER)
r_n = p_note_toc.add_run("(Actualizar con Ctrl+A, F9 al abrir en Word)")
_set_run_xml_font(r_n, 'Times New Roman', 10, italic=True,
                  color=RGBColor(128,128,128))

page_break()

# =============================================================================
#  1. DESCRIPCION DEL PROYECTO
# =============================================================================
h1("1. DESCRIPCION DEL PROYECTO")
body(
    "Bar POS Manager es un Sistema de Punto de Venta (POS) para bar desarrollado "
    "con Java SE y Swing. Simula el ciclo completo de atencion en un establecimiento "
    "de bar: apertura de caja, gestion de mesas, toma de pedidos, cobro y registro "
    "de ventas."
)
body(
    "El sistema incluye navegacion moderna entre diferentes secciones mediante una "
    "barra lateral tipo dashboard, visualizacion de productos con imagenes en "
    "cuadricula, y la funcionalidad completa de los CRUD de Productos y Mesas, "
    "ambos con acceso directo a la base de datos SQLite."
)

# Captura de pantalla
if os.path.exists(SCREENSHOT):
    blank()
    p_img = doc.add_paragraph()
    _para_fmt(p_img, align=WD_ALIGN_PARAGRAPH.CENTER, before=6, after=3)
    p_img.add_run().add_picture(SCREENSHOT, width=Inches(5.5))
    p_cap = doc.add_paragraph()
    _para_fmt(p_cap, align=WD_ALIGN_PARAGRAPH.CENTER, before=0, after=6)
    r_fig  = p_cap.add_run("Figura 1. ")
    _set_run_xml_font(r_fig, 'Times New Roman', 12, bold=True, italic=True)
    r_desc = p_cap.add_run(
        "Pantalla inicial con menu principal del sistema Bar POS Manager. "
        "I Semestre 2026."
    )
    _set_run_xml_font(r_desc, 'Times New Roman', 12, italic=True)

# =============================================================================
#  2. ESTRUCTURA DEL PROYECTO
# =============================================================================
h1("2. ESTRUCTURA DEL PROYECTO")

h2("2.1 Menu de Navegacion - Barra Lateral")
body("La interfaz se organiza mediante una barra lateral con dos secciones principales:")

h3("2.1.1 Seccion BAR")
body("Mesas: Mapa visual de las mesas del bar; gestion de pedidos por mesa.")
body("Caja: Apertura y cierre de sesion de caja registradora.")
body("Mostrador: Punto de venta directo en modo mostrador y modo mesa.")

h3("2.1.2 Seccion INVENTARIO")
body("Productos: CRUD completo del catalogo de productos con imagenes.")
body("Dashboard: Resumen de estadisticas de ventas, ingresos y stock.")
body("Historial: Registro de todas las ventas con filtros por fecha.")

# =============================================================================
#  3. CRUD 1 - PRODUCTOS
# =============================================================================
h1("3. CRUD 1 - PRODUCTOS")

h2("3.1 Responsable")
body("Edgar Benjamin David Albarracin Sanabria")
body("CC: 1007438988")
body("email: ebalbarracin@uts.edu.co")

h2("3.2 Descripcion")
body(
    "Gestion completa del catalogo de productos del bar. Permite registrar, "
    "consultar, modificar y eliminar productos con sus imagenes, precios, "
    "stock y categorias."
)

h2("3.3 Operaciones del CRUD")
apa_table(
    ["Operacion", "Descripcion"],
    [
        ["Crear",
         "Formulario con nombre, codigo, descripcion, precio, stock, "
         "categoria e imagen del producto"],
        ["Leer",
         "Vista tabla y vista grid con imagenes de producto; filtro "
         "por categoria y busqueda en tiempo real"],
        ["Actualizar",
         "Dialogo de edicion con precarga de datos actuales y "
         "selector de imagen"],
        ["Eliminar",
         "Confirmacion antes de borrar; la tabla/grid se actualiza "
         "en tiempo real"],
    ],
    note="Tabla 1. Operaciones CRUD implementadas en el modulo de Productos."
)

h2("3.4 Categorias Disponibles")
for cat in ["Cervezas", "Licores", "Cocteles",
            "Bebidas No Alcoholicas", "Snacks/Picada", "Comida", "Otros"]:
    bullet(cat)

h2("3.5 Archivos Principales")
apa_table(
    ["Archivo", "Descripcion"],
    [
        ["ProductPanel.java",      "Vista con toggle lista/grid"],
        ["ProductDialog.java",     "Formulario crear/editar con selector de imagen"],
        ["ProductController.java", "Validaciones de negocio"],
        ["ProductDAO.java",        "Acceso a la tabla products en SQLite"],
    ],
    note="Tabla 2. Archivos del modulo Productos segun arquitectura MVC."
)

# =============================================================================
#  4. CRUD 2 - MESAS
# =============================================================================
h1("4. CRUD 2 - MESAS")

h2("4.1 Responsable")
body("Jonatan David Herrera Angarita")
body("CC: 1005331212")
body("email: jonatandherrera@uts.edu.co")

h2("4.2 Descripcion")
body(
    "Gestion de las mesas fisicas del bar y sus pedidos activos. "
    "La visualizacion se realiza mediante tarjetas de colores segun "
    "el estado de cada mesa: verde (Libre), ambar (Ocupada) y "
    "rojo (Cuenta pendiente)."
)

h2("4.3 Operaciones del CRUD")
apa_table(
    ["Operacion", "Descripcion"],
    [
        ["Crear",
         "Agregar nueva mesa con numero y capacidad personalizados"],
        ["Leer",
         "Grid visual de tarjetas de colores por estado "
         "(Libre / Ocupada / Cuenta pendiente)"],
        ["Actualizar",
         "Cambio de estado mediante el flujo de pedido: "
         "LIBRE - OCUPADA - CUENTA_PENDIENTE - LIBRE"],
        ["Eliminar",
         "Solo mesas en estado LIBRE; requiere confirmacion previa"],
    ],
    note="Tabla 3. Operaciones CRUD implementadas en el modulo de Mesas."
)

h2("4.4 Flujo de Atencion")
numbered(1, "Clic en mesa libre: el Mostrador se abre en modo mesa.")
numbered(2, "Agregar productos del catalogo (clic = +1 item acumulable).")
numbered(3, "Enviar Cuenta: bloquea el agregado de nuevos items.")
numbered(4, "Cobrar y Cerrar: registra la venta y libera la mesa.")

h2("4.5 Archivos Principales")
apa_table(
    ["Archivo", "Descripcion"],
    [
        ["MesasPanel.java",     "Vista grid de mesas con tarjetas de color"],
        ["MesaController.java", "Logica de apertura/cierre de pedidos"],
        ["MesaDAO.java",        "Acceso a la tabla mesas en SQLite"],
        ["PedidoDAO.java",      "Acceso a las tablas pedidos y pedido_items"],
    ],
    note="Tabla 4. Archivos del modulo Mesas segun arquitectura MVC."
)

# =============================================================================
#  5. DIAGRAMA ENTIDAD-RELACION
# =============================================================================
h1("5. DIAGRAMA ENTIDAD-RELACION")
body(
    "El siguiente diagrama describe las entidades y relaciones de la base "
    "de datos del sistema. La base de datos se implementa en SQLite con "
    "siete tablas interrelacionadas."
)

h2("5.1 Entidades")
apa_table(
    ["Entidad", "Atributos Principales", "Descripcion"],
    [
        ["products",
         "id, name, barcode, price, stock, category_id, image_path",
         "Catalogo de productos del bar"],
        ["sales",
         "id, date, customer_name, payment_method, total",
         "Cabecera de cada venta registrada"],
        ["sale_items",
         "id, sale_id (FK), product_id, quantity, unit_price",
         "Lineas de detalle de cada venta"],
        ["mesas",
         "id, number, capacity, status, active_pedido_id (FK)",
         "Mesas fisicas del bar con estado actual"],
        ["pedidos",
         "id, mesa_id (FK), open_time, close_time, status",
         "Comandas abiertas por mesa"],
        ["pedido_items",
         "id, pedido_id (FK), product_id, quantity, unit_price",
         "Items de cada comanda"],
        ["caja_sessions",
         "id, open_time, close_time, opening_amount, total_sales",
         "Sesiones de caja registradora"],
    ],
    note="Tabla 5. Entidades de la base de datos del sistema Bar POS Manager."
)

h2("5.2 Relaciones")
apa_table(
    ["Relacion", "Cardinalidad", "Descripcion"],
    [
        ["sales - sale_items",              "1 : N",
         "Una venta contiene uno o mas items"],
        ["mesas - pedidos",                 "1 : N",
         "Una mesa puede tener multiples pedidos historicos"],
        ["pedidos - pedido_items",          "1 : N",
         "Un pedido contiene uno o mas items"],
        ["mesas.active_pedido_id - pedidos","1 : 0..1",
         "Referencia al pedido abierto; NULL si la mesa esta libre"],
        ["caja_sessions",                   "Independiente",
         "Acumula los totales de ventas por turno de caja"],
    ],
    note="Tabla 6. Relaciones entre entidades del modelo de datos."
)

# =============================================================================
#  6. CONEXION A BASE DE DATOS
# =============================================================================
h1("6. CONEXION A BASE DE DATOS")

h2("6.1 Tecnologia")
apa_table(
    ["Componente", "Detalle"],
    [
        ["Motor",        "SQLite 3.x (archivo embebido, sin servidor)"],
        ["Driver Java",  "sqlite-jdbc-3.51.0.0.jar"],
        ["Archivo BD",   "~/Documents/PosSystem/pos_system.db"],
        ["Imagenes",     "~/Documents/PosSystem/images/"],
    ],
    note="Tabla 7. Componentes de conexion a la base de datos."
)

h2("6.2 Patron Singleton")
body(
    "La clase DatabaseManager implementa el patron Singleton para "
    "garantizar una unica conexion a la base de datos durante toda "
    "la ejecucion del sistema."
)
code_block(
    "// DatabaseManager.java -- conexion unica durante toda la ejecucion\n"
    "public static DatabaseManager getInstance() {\n"
    "    if (instance == null) instance = new DatabaseManager();\n"
    "    return instance;\n"
    "}\n"
    "\n"
    "public Connection getConnection() { return connection; }"
)

h2("6.3 Creacion Automatica del Esquema")
body(
    "Al ejecutar por primera vez, DatabaseManager crea todas las tablas "
    "automaticamente mediante el metodo createSchema(), eliminando la "
    "necesidad de ejecutar el script SQL manualmente."
)
code_block(
    "// Extracto de createSchema()\n"
    "st.execute(\"\"\"\n"
    "    CREATE TABLE IF NOT EXISTS products (\n"
    "        id            INTEGER PRIMARY KEY AUTOINCREMENT,\n"
    "        name          TEXT    NOT NULL,\n"
    "        barcode       TEXT    NOT NULL,\n"
    "        price         REAL    NOT NULL CHECK (price > 0),\n"
    "        stock         INTEGER NOT NULL DEFAULT 0,\n"
    "        category_name TEXT    NOT NULL DEFAULT 'General',\n"
    "        image_path    TEXT    DEFAULT ''\n"
    "    )\n"
    "\"\"\");"
)

h2("6.4 Proteccion del Archivo de Base de Datos")
apa_table(
    ["Sistema Operativo", "Mecanismo", "Efecto"],
    [
        ["Windows",
         "ACL NTFS (AclFileAttributeView)",
         "Solo el propietario del proceso y SYSTEM pueden leer/escribir"],
        ["Linux / macOS",
         "POSIX (PosixFileAttributeView)",
         "Permisos rwx------ (700)"],
    ],
    note="Tabla 8. Mecanismos de proteccion del archivo de base de datos por SO."
)

# =============================================================================
#  7. SCRIPT SQL
# =============================================================================
h1("7. SCRIPT SQL")
body(
    "El script completo de creacion del esquema se encuentra en el archivo "
    "src/pos/system/java/resources/docs/database_script.sql"
)

h2("7.1 Contenido del Script")
bullet("Sentencias CREATE TABLE IF NOT EXISTS para las 7 tablas")
bullet("Restricciones CHECK y FOREIGN KEY en campos criticos")
bullet("Indices para optimizar consultas frecuentes")
bullet("Datos de muestra: 27 productos y 8 mesas")
bullet("Activacion de claves foraneas: PRAGMA foreign_keys = ON")

h2("7.2 Extracto")
code_block(
    "PRAGMA foreign_keys = ON;\n"
    "\n"
    "CREATE TABLE IF NOT EXISTS products (\n"
    "    id            INTEGER PRIMARY KEY AUTOINCREMENT,\n"
    "    name          TEXT    NOT NULL,\n"
    "    barcode       TEXT    NOT NULL,\n"
    "    price         REAL    NOT NULL CHECK (price > 0),\n"
    "    stock         INTEGER NOT NULL DEFAULT 0 CHECK (stock >= 0),\n"
    "    category_id   INTEGER NOT NULL DEFAULT 1,\n"
    "    category_name TEXT    NOT NULL DEFAULT 'General',\n"
    "    image_path    TEXT    DEFAULT ''\n"
    ");\n"
    "\n"
    "CREATE TABLE IF NOT EXISTS mesas (\n"
    "    id               INTEGER PRIMARY KEY AUTOINCREMENT,\n"
    "    number           INTEGER NOT NULL UNIQUE,\n"
    "    capacity         INTEGER NOT NULL DEFAULT 4 CHECK (capacity > 0),\n"
    "    status           TEXT    NOT NULL DEFAULT 'LIBRE'\n"
    "                         CHECK (status IN ('LIBRE','OCUPADA','CUENTA_PENDIENTE')),\n"
    "    active_pedido_id INTEGER\n"
    ");\n"
    "\n"
    "CREATE INDEX IF NOT EXISTS idx_sales_date ON sales (date);\n"
    "CREATE INDEX IF NOT EXISTS idx_mesas_status ON mesas (status);"
)

# =============================================================================
#  8. TECNOLOGIAS USADAS
# =============================================================================
h1("8. TECNOLOGIAS USADAS")

apa_table(
    ["Tecnologia", "Version", "Uso en el Proyecto"],
    [
        ["Java SE",          "21+",          "Lenguaje de programacion principal"],
        ["Java Swing",       "JDK incluido", "Interfaz grafica de escritorio"],
        ["Nimbus Look & Feel","JDK incluido","Tema visual base del sistema"],
        ["SQLite",           "3.x",          "Base de datos local embebida"],
        ["sqlite-jdbc",      "3.51.0.0",     "Driver de conexion Java - SQLite"],
        ["NetBeans IDE",     "21+",          "Entorno de desarrollo (proyecto Ant)"],
        ["Git",              "--",           "Control de versiones"],
    ],
    note="Tabla 9. Tecnologias y versiones utilizadas en el desarrollo."
)

h2("8.1 Patrones de Diseno Aplicados")
apa_table(
    ["Patron",   "Implementacion en el Proyecto"],
    [
        ["MVC",
         "Separacion en capas model / dao+controller / view"],
        ["Singleton",
         "DatabaseManager garantiza una unica conexion a la BD"],
        ["DAO (Data Access Object)",
         "ProductDAO, SaleDAO, MesaDAO, PedidoDAO, CajaDAO"],
        ["Observer (simplificado)",
         "DocumentListener en campos de busqueda en tiempo real"],
        ["State",
         "Mesa.Status (LIBRE/OCUPADA/CUENTA_PENDIENTE) y Pedido.Status"],
        ["Factory",
         "UITheme: fabrica de botones, tarjetas y estilos de tabla"],
    ],
    note="Tabla 10. Patrones de diseno aplicados en la arquitectura del sistema."
)

# =============================================================================
#  9. INSTALACION Y EJECUCION
# =============================================================================
h1("9. INSTALACION Y EJECUCION")

h2("9.1 Requisitos Previos")
bullet("Java Development Kit (JDK) 21 o superior")
bullet("NetBeans IDE 21+ (o cualquier IDE compatible con proyectos Ant)")

h2("9.2 Desde NetBeans")
numbered(1, "File - Open Project - seleccionar la carpeta pos-system-java.")
numbered(2, "Verificar que lib/sqlite-jdbc-3.51.0.0.jar esta en el classpath.")
numbered(3, "Presionar F6 (Run Project).")
body(
    "El sistema crea automaticamente la base de datos y carga los datos de "
    "muestra en el primer inicio."
)

h2("9.3 Desde Linea de Comandos (Windows)")
code_block(
    ":: Compilar\n"
    "javac -cp \"lib\\sqlite-jdbc-3.51.0.0.jar\" ^\n"
    "      -d build\\classes -sourcepath src ^\n"
    "      src\\pos\\system\\java\\PosSystemJava.java\n"
    "\n"
    ":: Copiar iconos\n"
    "xcopy /E /I src\\pos\\system\\java\\resources "
    "build\\classes\\pos\\system\\java\\resources\n"
    "\n"
    ":: Ejecutar\n"
    "java -cp \"build\\classes;lib\\sqlite-jdbc-3.51.0.0.jar\" ^\n"
    "     pos.system.java.PosSystemJava"
)

h2("9.4 Desde Linea de Comandos (Linux / macOS)")
code_block(
    "# Compilar\n"
    "javac -cp \"lib/sqlite-jdbc-3.51.0.0.jar\" \\\n"
    "      -d build/classes -sourcepath src \\\n"
    "      $(find src -name \"*.java\" | tr '\\n' ' ')\n"
    "\n"
    "# Ejecutar\n"
    "java -cp \"build/classes:lib/sqlite-jdbc-3.51.0.0.jar\" \\\n"
    "     pos.system.java.PosSystemJava"
)

# =============================================================================
#  10. ESTRUCTURA DE ARCHIVOS DEL PROYECTO
# =============================================================================
h1("10. ESTRUCTURA DE ARCHIVOS DEL PROYECTO")
body(
    "La siguiente estructura muestra la organizacion del proyecto siguiendo "
    "el patron de arquitectura MVC (Modelo - Vista - Controlador)."
)
code_block(
    "pos-system-java/\n"
    "|-  src/pos/system/java/\n"
    "|   |-  PosSystemJava.java          <-- main(), arranque del sistema\n"
    "|   |-  model/\n"
    "|   |   |-  Product.java\n"
    "|   |   |-  Category.java\n"
    "|   |   |-  Sale.java\n"
    "|   |   |-  SaleItem.java\n"
    "|   |   |-  Mesa.java               <-- LIBRE/OCUPADA/CUENTA_PENDIENTE\n"
    "|   |   |-  Pedido.java             <-- ABIERTO/CUENTA_ENVIADA/CERRADO\n"
    "|   |   `-- CajaSession.java        <-- ABIERTA/CERRADA\n"
    "|   |-  dao/\n"
    "|   |   |-  DatabaseManager.java    <-- Singleton SQLite\n"
    "|   |   |-  ProductDAO.java\n"
    "|   |   |-  SaleDAO.java\n"
    "|   |   |-  MesaDAO.java\n"
    "|   |   |-  PedidoDAO.java\n"
    "|   |   `-- CajaDAO.java\n"
    "|   |-  controller/\n"
    "|   |   |-  ProductController.java\n"
    "|   |   |-  SaleController.java\n"
    "|   |   |-  MesaController.java\n"
    "|   |   `-- CajaController.java\n"
    "|   |-  view/\n"
    "|   |   |-  MainFrame.java          <-- Ventana principal + sidebar\n"
    "|   |   |-  panels/\n"
    "|   |   |   |-  DashboardPanel.java\n"
    "|   |   |   |-  MesasPanel.java\n"
    "|   |   |   |-  SalePanel.java\n"
    "|   |   |   |-  ProductPanel.java\n"
    "|   |   |   |-  HistoryPanel.java\n"
    "|   |   |   `-- CajaPanel.java\n"
    "|   |   `-- dialogs/\n"
    "|   |       |-  ProductDialog.java\n"
    "|   |       `-- SaleDetailDialog.java\n"
    "|   `-- util/\n"
    "|       |-  UITheme.java\n"
    "|       `-- ImageUtil.java\n"
    "`-- lib/\n"
    "    `-- sqlite-jdbc-3.51.0.0.jar"
)

# ── Guardar ────────────────────────────────────────────────────────────────────
doc.save(OUT)
print("Documento generado: " + OUT)
