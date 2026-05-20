package pos.system.java.view.panels;

import pos.system.java.controller.CajaController;
import pos.system.java.controller.MesaController;
import pos.system.java.controller.ProductController;
import pos.system.java.controller.SaleController;
import pos.system.java.dao.MesaDAO;
import pos.system.java.model.*;
import pos.system.java.util.ImageUtil;
import pos.system.java.util.UITheme;
import pos.system.java.view.MainFrame;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

/**
 * Panel Mostrador — funciona en dos modos:
 *  - MOSTRADOR: venta directa en caja (sin mesa asignada)
 *  - MESA: gestión del pedido de una mesa específica
 *
 * Se entra al modo MESA desde MesasPanel → mainFrame.openSaleForMesa(mesa).
 * Se vuelve al modo MOSTRADOR al navegar via la barra lateral.
 */
public class SalePanel extends JPanel {

    // ── Colores ───────────────────────────────────────────────────────────────
    private static final Color HDR_BLUE   = new Color(18, 74, 154);
    private static final Color HDR_STRIPE = new Color(28, 96, 192);
    private static final Color CART_HDR   = new Color(5, 150, 105);
    private static final NumberFormat COP = NumberFormat.getCurrencyInstance(new Locale("es", "CO"));

    // Nombres de tarjetas de botones
    private static final String CARD_MOSTRADOR   = "mostrador";
    private static final String CARD_MESA_ABIERTA = "mesa-abierta";
    private static final String CARD_MESA_CUENTA  = "mesa-cuenta";

    private static final String[] CATEGORIES = {
        "Todas", "Cervezas", "Licores", "Cocteles",
        "Bebidas No Alcohólicas", "Snacks / Picada", "Comida", "Otros"
    };
    private static final String[] C_COLS = {"Stock", "Producto", "Cant.", "Valor", "Subtotal", ""};

    // ── Controladores ─────────────────────────────────────────────────────────
    private final MainFrame         mainFrame;
    private final ProductController prodCtrl  = new ProductController();
    private final SaleController    saleCtrl  = new SaleController();
    private final CajaController    cajaCtrl  = new CajaController();
    private final MesaController    mesaCtrl  = new MesaController();

    // ── Estado del modo ───────────────────────────────────────────────────────
    private Sale   current      = new Sale();   // carrito para modo MOSTRADOR
    private Mesa   currentMesa  = null;          // null → modo MOSTRADOR
    private Pedido currentPedido = null;          // null → modo MOSTRADOR

    // ── Componentes izquierda ─────────────────────────────────────────────────
    private JTextField txtSearch;
    private JPanel     catPanel;
    private JPanel     gridPanel;
    private String     selectedCategory = "Todas";

    // ── Componentes derecha ───────────────────────────────────────────────────
    private JLabel            lblHeaderTitle;
    private JLabel            lblHeaderStatus;
    private JLabel            lblCajaWarning;
    private DefaultTableModel cartModel;
    private JTable            cartTable;
    private JLabel            lblTotal;
    private CardLayout        btnCardLayout;
    private JPanel            btnCardPanel;

    // ── Constructor ───────────────────────────────────────────────────────────

    public SalePanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        setBackground(UITheme.PAGE_BG);
        setLayout(new BorderLayout());
        initComponents();
    }

    private void initComponents() {
        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,
                buildLeftPanel(), buildRightPanel());
        split.setDividerLocation(660);
        split.setDividerSize(0);
        split.setBorder(null);
        split.setBackground(UITheme.PAGE_BG);
        add(split, BorderLayout.CENTER);
        loadProducts();
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  PANEL IZQUIERDO — Catálogo de productos
    // ══════════════════════════════════════════════════════════════════════════

    private JPanel buildLeftPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.setBackground(UITheme.PAGE_BG);
        panel.setBorder(new EmptyBorder(12, 12, 12, 6));

        JPanel top = new JPanel(new BorderLayout(0, 8));
        top.setOpaque(false);
        top.add(buildSearchBar(),    BorderLayout.NORTH);
        top.add(buildCategoryRow(), BorderLayout.SOUTH);

        gridPanel = new JPanel(new WrapLayout(FlowLayout.LEFT, 10, 10));
        gridPanel.setBackground(UITheme.PAGE_BG);

        JScrollPane scroll = new JScrollPane(gridPanel);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(UITheme.PAGE_BG);
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

        panel.add(top,    BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildSearchBar() {
        JPanel outer = new JPanel(new BorderLayout());
        outer.setBackground(UITheme.CARD_BG);
        outer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.BORDER, 1),
                new EmptyBorder(0, 10, 0, 10)));

        ImageIcon ic = ImageUtil.getIcon("ic_search.png", 15, 15);
        JLabel icon = ic != null ? new JLabel(ic) : new JLabel("⌕");
        icon.setBorder(new EmptyBorder(0, 0, 0, 6));

        txtSearch = new JTextField();
        txtSearch.setFont(UITheme.body());
        txtSearch.setBorder(new EmptyBorder(10, 4, 10, 4));
        txtSearch.setBackground(UITheme.CARD_BG);
        txtSearch.setForeground(UITheme.TXT_BODY);
        txtSearch.addActionListener(e -> loadProducts());
        txtSearch.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e)  { loadProducts(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e)  { loadProducts(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) {}
        });

        outer.add(icon,      BorderLayout.WEST);
        outer.add(txtSearch, BorderLayout.CENTER);
        return outer;
    }

    private JPanel buildCategoryRow() {
        catPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        catPanel.setOpaque(false);
        for (String cat : CATEGORIES) {
            catPanel.add(buildCatChip(cat, cat.equals("Todas")));
        }
        return catPanel;
    }

    private JButton buildCatChip(String cat, boolean startActive) {
        JButton btn = new JButton(cat) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                boolean active = Boolean.TRUE.equals(getClientProperty("active"));
                g2.setColor(active ? UITheme.PRIMARY : UITheme.CARD_BG);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
                if (!active) {
                    g2.setColor(UITheme.BORDER);
                    g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 20, 20);
                }
                g2.dispose();
                super.paintComponent(g);
            }
            @Override public boolean isOpaque() { return false; }
        };
        btn.putClientProperty("active", startActive);
        btn.setForeground(startActive ? Color.WHITE : UITheme.TXT_BODY);
        btn.setFont(UITheme.small());
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setFocusPainted(false);
        btn.setBorder(new EmptyBorder(5, 13, 5, 13));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.addActionListener(e -> selectCategory(cat));
        return btn;
    }

    private void selectCategory(String cat) {
        selectedCategory = cat;
        for (Component c : catPanel.getComponents()) {
            if (c instanceof JButton b) {
                boolean active = b.getText().equals(cat);
                b.putClientProperty("active", active);
                b.setForeground(active ? Color.WHITE : UITheme.TXT_BODY);
                b.repaint();
            }
        }
        loadProducts();
    }

    private void loadProducts() {
        String q = txtSearch == null ? "" : txtSearch.getText().trim();
        List<Product> all = q.isEmpty() ? prodCtrl.getAll() : prodCtrl.search(q);
        gridPanel.removeAll();
        for (Product p : all) {
            if (p.getStock() > 0 && matchesCategory(p)) {
                gridPanel.add(buildProductCard(p));
            }
        }
        gridPanel.revalidate();
        gridPanel.repaint();

        // Forzar repaint del viewport y scroll al inicio para evitar
        // residuos visuales (imágenes "fantasma") al cambiar de categoría.
        SwingUtilities.invokeLater(() -> {
            JViewport vp = (JViewport) SwingUtilities.getAncestorOfClass(
                    JViewport.class, gridPanel);
            if (vp != null) {
                vp.setViewPosition(new Point(0, 0));
                vp.revalidate();
                vp.repaint();
            }
        });
    }

    private boolean matchesCategory(Product p) {
        if ("Todas".equals(selectedCategory)) return true;
        String cat = p.getCategory() != null ? p.getCategory().getName() : "";
        return cat.equals(selectedCategory);
    }

    // ── Tarjeta de producto ───────────────────────────────────────────────────

    private JPanel buildProductCard(Product p) {
        JPanel card = new JPanel(new BorderLayout(0, 4)) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(0, 0, 0, 10));
                g2.fillRoundRect(2, 3, getWidth()-2, getHeight()-2, 10, 10);
                g2.setColor(UITheme.CARD_BG);
                g2.fillRoundRect(0, 0, getWidth()-4, getHeight()-4, 10, 10);
                g2.setColor(UITheme.BORDER);
                g2.drawRoundRect(0, 0, getWidth()-5, getHeight()-5, 10, 10);
                g2.dispose();
                super.paintComponent(g);
            }
            @Override public boolean isOpaque() { return false; }
        };
        card.setPreferredSize(new Dimension(148, 180));
        card.setBorder(new EmptyBorder(8, 8, 8, 8));
        card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        // Precio
        JLabel priceL = new JLabel(COP.format(p.getPrice()));
        priceL.setFont(new Font("Segoe UI", Font.BOLD, 12));
        priceL.setForeground(UITheme.TXT_H);
        card.add(priceL, BorderLayout.NORTH);

        // Imagen
        ImageIcon img = p.hasImage()
                ? ImageUtil.loadProductImage(p.getImagePath(), 96, 76)
                : null;
        if (img == null) img = ImageUtil.productPlaceholder(96, 76);
        JLabel imgLbl = new JLabel(img);
        imgLbl.setHorizontalAlignment(SwingConstants.CENTER);
        card.add(imgLbl, BorderLayout.CENTER);

        // Nombre
        JLabel nameL = new JLabel("<html><center>" + htmlWrap(p.getName(), 16) + "</center></html>");
        nameL.setFont(UITheme.small());
        nameL.setForeground(UITheme.TXT_BODY);
        nameL.setHorizontalAlignment(SwingConstants.CENTER);
        card.add(nameL, BorderLayout.SOUTH);

        MouseAdapter click = new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) { addToCart(p); }
        };
        UITheme.addRecursiveMouseListener(card, click);
        return card;
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  PANEL DERECHO — Carrito / Comanda
    // ══════════════════════════════════════════════════════════════════════════

    private JPanel buildRightPanel() {
        JPanel outer = new JPanel(new BorderLayout());
        outer.setBackground(UITheme.PAGE_BG);
        outer.setBorder(new EmptyBorder(12, 6, 12, 12));

        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(UITheme.CARD_BG);
        card.setBorder(BorderFactory.createLineBorder(UITheme.BORDER));

        card.add(buildCartHeader(),     BorderLayout.NORTH);
        card.add(buildCartScrollPane(), BorderLayout.CENTER);
        card.add(buildCartFooter(),     BorderLayout.SOUTH);

        outer.add(card, BorderLayout.CENTER);
        return outer;
    }

    // ── Header azul ───────────────────────────────────────────────────────────

    private JPanel buildCartHeader() {
        JPanel hdr = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setPaint(new GradientPaint(0, 0, HDR_BLUE, getWidth(), 0, HDR_STRIPE));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        hdr.setPreferredSize(new Dimension(0, 58));
        hdr.setBorder(new EmptyBorder(0, 18, 0, 16));

        lblHeaderTitle = new JLabel("ATENDIENDO");
        lblHeaderTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblHeaderTitle.setForeground(Color.WHITE);

        lblHeaderStatus = new JLabel("");
        lblHeaderStatus.setFont(UITheme.bold());
        lblHeaderStatus.setForeground(new Color(134, 239, 172));
        lblHeaderStatus.setVisible(false);

        lblCajaWarning = new JLabel("  ⚠ Caja cerrada");
        lblCajaWarning.setFont(UITheme.small());
        lblCajaWarning.setForeground(new Color(253, 224, 71));
        lblCajaWarning.setVisible(!cajaCtrl.isOpen());

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        left.setOpaque(false);
        ImageIcon ic = ImageUtil.getIcon("ic_compose.png", 18, 18);
        if (ic != null) left.add(new JLabel(ic));
        left.add(lblHeaderTitle);
        left.add(lblHeaderStatus);
        left.add(lblCajaWarning);
        hdr.add(left, BorderLayout.CENTER);
        return hdr;
    }

    // ── Tabla carrito ─────────────────────────────────────────────────────────

    private JScrollPane buildCartScrollPane() {
        cartModel = new DefaultTableModel(C_COLS, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        cartTable = new JTable(cartModel);
        cartTable.setFont(UITheme.body());
        cartTable.setRowHeight(34);
        cartTable.setShowHorizontalLines(true);
        cartTable.setShowVerticalLines(false);
        cartTable.setGridColor(UITheme.DIVIDER);
        cartTable.setSelectionBackground(new Color(219, 234, 254));
        cartTable.setFillsViewportHeight(true);

        JTableHeader th = cartTable.getTableHeader();
        th.setBackground(CART_HDR);
        th.setForeground(Color.WHITE);
        th.setFont(UITheme.bold());
        th.setPreferredSize(new Dimension(0, 34));
        th.setReorderingAllowed(false);
        th.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(
                    JTable t, Object v, boolean s, boolean f, int r, int c) {
                super.getTableCellRendererComponent(t, v, s, f, r, c);
                setBackground(CART_HDR); setForeground(Color.WHITE);
                setFont(UITheme.bold()); setBorder(new EmptyBorder(0, 8, 0, 8));
                return this;
            }
        });
        cartTable.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(
                    JTable t, Object v, boolean sel, boolean f, int row, int col) {
                super.getTableCellRendererComponent(t, v, sel, f, row, col);
                if (!sel) setBackground(row % 2 == 0 ? UITheme.CARD_BG : UITheme.ROW_ALT);
                setForeground(sel ? new Color(30, 58, 138) : UITheme.TXT_BODY);
                setFont(UITheme.body()); setBorder(new EmptyBorder(0, 8, 0, 8));
                return this;
            }
        });
        cartTable.setDefaultRenderer(Integer.class, cartTable.getDefaultRenderer(Object.class));

        // Anchos: Stock, Producto, Cant, Valor, Subtotal, X
        int[] w = {46, 0, 44, 90, 90, 34};
        for (int i = 0; i < w.length; i++)
            if (w[i] > 0) cartTable.getColumnModel().getColumn(i).setPreferredWidth(w[i]);
        cartTable.getColumnModel().getColumn(5).setMaxWidth(34);

        DefaultTableCellRenderer right = new DefaultTableCellRenderer();
        right.setHorizontalAlignment(SwingConstants.RIGHT);
        for (int c : new int[]{0, 2, 3, 4})
            cartTable.getColumnModel().getColumn(c).setCellRenderer(right);

        cartTable.getColumnModel().getColumn(5).setCellRenderer(new DeleteBtnRenderer());
        cartTable.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                int row = cartTable.rowAtPoint(e.getPoint());
                int col = cartTable.columnAtPoint(e.getPoint());
                if (row >= 0 && col == 5) removeFromCart(row);
            }
        });

        JScrollPane scroll = new JScrollPane(cartTable);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(UITheme.CARD_BG);
        return scroll;
    }

    // ── Footer: total + botones ───────────────────────────────────────────────

    private JPanel buildCartFooter() {
        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(UITheme.CARD_BG);

        // Barra verde de total
        JPanel totalBar = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(UITheme.SUCCESS_BG);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(new Color(167, 243, 208));
                g2.fillRect(0, 0, getWidth(), 1);
                g2.dispose();
            }
            @Override public boolean isOpaque() { return false; }
        };
        totalBar.setBorder(new EmptyBorder(10, 16, 10, 16));
        JLabel lbL = new JLabel("TOTAL:");
        lbL.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lbL.setForeground(UITheme.SUCCESS_FG);
        lblTotal = new JLabel(COP.format(BigDecimal.ZERO));
        lblTotal.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblTotal.setForeground(UITheme.SUCCESS);
        totalBar.add(lbL,      BorderLayout.WEST);
        totalBar.add(lblTotal, BorderLayout.EAST);

        // Botones con CardLayout
        btnCardLayout = new CardLayout();
        btnCardPanel  = new JPanel(btnCardLayout);
        btnCardPanel.setBackground(UITheme.CARD_BG);
        btnCardPanel.add(buildCardMostrador(),  CARD_MOSTRADOR);
        btnCardPanel.add(buildCardMesaAbierta(), CARD_MESA_ABIERTA);
        btnCardPanel.add(buildCardMesaCuenta(), CARD_MESA_CUENTA);
        btnCardLayout.show(btnCardPanel, CARD_MOSTRADOR);

        footer.add(totalBar,    BorderLayout.NORTH);
        footer.add(btnCardPanel, BorderLayout.SOUTH);
        return footer;
    }

    private JPanel buildCardMostrador() {
        JPanel p = cardBtnsWrap();
        JButton btnPagar   = UITheme.btnPrimary("  PAGAR",
                ImageUtil.getIcon("ic_save.png", 16, 16));
        btnPagar.setFont(new Font("Segoe UI", Font.BOLD, 15));
        btnPagar.setPreferredSize(new Dimension(0, 48));
        btnPagar.addActionListener(e -> confirmSale());

        JPanel row = rowPanel();
        JButton btnMesa  = UITheme.btnWarning("Enviar a Mesa",
                ImageUtil.getIcon("ic_compose.png", 14, 14));
        JButton btnLimp  = UITheme.btnGray("Limpiar",
                ImageUtil.getIcon("ic_cancel.png", 14, 14));
        JButton btnCanc  = UITheme.btnDanger("Cancelar",
                ImageUtil.getIcon("ic_delete.png", 14, 14));
        btnMesa.addActionListener(e -> sendToMesa());
        btnLimp.addActionListener(e -> clearCart());
        btnCanc.addActionListener(e -> clearCart());
        row.add(btnMesa); row.add(btnLimp); row.add(btnCanc);

        p.add(btnPagar, BorderLayout.NORTH);
        p.add(row,      BorderLayout.SOUTH);
        return p;
    }

    private JPanel buildCardMesaAbierta() {
        JPanel p = cardBtnsWrap();
        JButton btnEnvCuenta = UITheme.btnWarning("  Enviar Cuenta",
                ImageUtil.getIcon("ic_info.png", 16, 16));
        btnEnvCuenta.setFont(new Font("Segoe UI", Font.BOLD, 15));
        btnEnvCuenta.setPreferredSize(new Dimension(0, 48));
        btnEnvCuenta.addActionListener(e -> sendBill());

        JPanel row = rowPanel();
        JButton btnCanc  = UITheme.btnDanger("Cancelar pedido",
                ImageUtil.getIcon("ic_delete.png", 14, 14));
        JButton btnVolver = UITheme.btnGray("← Mesas",
                ImageUtil.getIcon("ic_dashboard.png", 14, 14));
        btnCanc.addActionListener(e  -> cancelPedido());
        btnVolver.addActionListener(e -> backToMesas());
        row.add(btnCanc); row.add(btnVolver);

        p.add(btnEnvCuenta, BorderLayout.NORTH);
        p.add(row,          BorderLayout.SOUTH);
        return p;
    }

    private JPanel buildCardMesaCuenta() {
        JPanel p = cardBtnsWrap();
        JButton btnCobrar = UITheme.btnSuccess("  Cobrar y Cerrar",
                ImageUtil.getIcon("ic_save.png", 16, 16));
        btnCobrar.setFont(new Font("Segoe UI", Font.BOLD, 15));
        btnCobrar.setPreferredSize(new Dimension(0, 48));
        btnCobrar.addActionListener(e -> payAndClose());

        JPanel row = rowPanel();
        JButton btnVolver = UITheme.btnGray("← Mesas",
                ImageUtil.getIcon("ic_dashboard.png", 14, 14));
        btnVolver.addActionListener(e -> backToMesas());
        row.add(btnVolver);

        p.add(btnCobrar, BorderLayout.NORTH);
        p.add(row,       BorderLayout.SOUTH);
        return p;
    }

    // helpers para tarjetas de botones
    private JPanel cardBtnsWrap() {
        JPanel p = new JPanel(new BorderLayout(0, 6));
        p.setBackground(UITheme.CARD_BG);
        p.setBorder(new EmptyBorder(10, 10, 10, 10));
        return p;
    }

    private JPanel rowPanel() {
        JPanel r = new JPanel(new GridLayout(1, 0, 6, 0));
        r.setOpaque(false);
        return r;
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  MODO MESA — entrada pública desde MainFrame / MesasPanel
    // ══════════════════════════════════════════════════════════════════════════

    /**
     * Abre el mostrador en modo mesa.
     * Llamado por MainFrame.openSaleForMesa().
     */
    public void openForMesa(Mesa mesaArg) {
        // Recargar estado fresco de la BD
        Mesa mesa = MesaDAO.findById(mesaArg.getId()).orElse(mesaArg);
        try {
            if (mesa.getStatus() == Mesa.Status.LIBRE) {
                currentPedido = mesaCtrl.openPedido(mesa);
                // Recargar mesa para tener activePedidoId actualizado
                currentMesa = MesaDAO.findById(mesa.getId()).orElse(mesa);
            } else {
                currentMesa  = mesa;
                currentPedido = mesaCtrl.loadActivePedido(mesa);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "<html><b>Error al abrir mesa:</b><br>" + ex.getMessage() + "</html>",
                    "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        updateHeader();
        updateButtonCard();
        loadProducts();
        refreshCart();
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  LÓGICA — Agregar / Quitar
    // ══════════════════════════════════════════════════════════════════════════

    private void addToCart(Product p) {
        if (!assertCajaOpen()) return;

        // ── Modo MESA ──────────────────────────────────────────────────────────
        if (currentMesa != null) {
            if (currentPedido.getStatus() == Pedido.Status.CUENTA_ENVIADA) {
                warn("<html>La cuenta ya fue enviada a la mesa.<br>"
                        + "Solo puede cobrar o volver a mesas.</html>");
                return;
            }
            // Verificar stock finito
            if (p.getStock() < 999) {
                int yaEnPedido = currentPedido.getItems().stream()
                        .filter(si -> si.getProduct().getId() == p.getId())
                        .mapToInt(SaleItem::getQuantity).sum();
                if (yaEnPedido >= p.getStock()) {
                    warn("Stock insuficiente. Máximo disponible: " + p.getStock());
                    return;
                }
            }
            try {
                mesaCtrl.addItem(currentPedido.getId(), p, 1);
                currentPedido = mesaCtrl.loadActivePedido(currentMesa);
                refreshCart();
            } catch (Exception ex) {
                warn("Error al agregar: " + ex.getMessage());
            }
            return;
        }

        // ── Modo MOSTRADOR ─────────────────────────────────────────────────────
        if (p.getStock() < 999) {
            int inCart = current.getItems().stream()
                    .filter(si -> si.getProduct().getId() == p.getId())
                    .mapToInt(SaleItem::getQuantity).sum();
            if (inCart >= p.getStock()) {
                warn("Stock insuficiente. Máximo: " + p.getStock());
                return;
            }
        }
        current.addItem(p, 1);
        refreshCart();
    }

    private void removeFromCart(int row) {
        // ── Modo MESA ──────────────────────────────────────────────────────────
        if (currentMesa != null) {
            if (currentPedido.getStatus() == Pedido.Status.CUENTA_ENVIADA) {
                warn("No puede modificar el pedido cuando la cuenta ya fue enviada.");
                return;
            }
            List<SaleItem> items = currentPedido.getItems();
            if (row < 0 || row >= items.size()) return;
            SaleItem item = items.get(row);
            int ok = JOptionPane.showConfirmDialog(this,
                    "¿Quitar «" + item.getProduct().getName() + "» del pedido?",
                    "Confirmar", JOptionPane.YES_NO_OPTION);
            if (ok == JOptionPane.YES_OPTION) {
                mesaCtrl.deleteItem(item.getItemId());
                currentPedido = mesaCtrl.loadActivePedido(currentMesa);
                refreshCart();
            }
            return;
        }

        // ── Modo MOSTRADOR ─────────────────────────────────────────────────────
        List<SaleItem> items = current.getItems();
        if (row >= 0 && row < items.size()) {
            current.removeItem(items.get(row));
            refreshCart();
        }
    }

    // ── Acciones MOSTRADOR ────────────────────────────────────────────────────

    private void clearCart() {
        if (current.getItems().isEmpty()) return;
        int ok = JOptionPane.showConfirmDialog(this,
                "¿Limpiar el carrito?", "Confirmar", JOptionPane.YES_NO_OPTION);
        if (ok == JOptionPane.YES_OPTION) { current = new Sale(); refreshCart(); }
    }

    private void confirmSale() {
        if (current.getItems().isEmpty()) { warn("El carrito está vacío."); return; }
        if (!assertCajaOpen()) return;

        String[] methods = {"Efectivo","Tarjeta Débito","Tarjeta Crédito","Transferencia","Nequi"};
        String payment = (String) JOptionPane.showInputDialog(this,
                "<html><b>Total: " + COP.format(current.getTotal())
                + "</b><br>Método de pago:</html>",
                "Confirmar Venta", JOptionPane.QUESTION_MESSAGE, null, methods, methods[0]);
        if (payment == null) return;
        try {
            current.setCustomerName("Mostrador");
            current.setPaymentMethod(payment);
            saleCtrl.complete(current);
            JOptionPane.showMessageDialog(this,
                    "<html>✅ <b>Venta registrada</b><br>Total: "
                    + COP.format(current.getTotal()) + "</html>",
                    "Venta completada", JOptionPane.INFORMATION_MESSAGE);
            current = new Sale();
            refreshCart();
            loadProducts();
        } catch (Exception ex) {
            warn(ex.getMessage());
        }
    }

    private void sendToMesa() {
        if (current.getItems().isEmpty()) { warn("El carrito está vacío."); return; }
        if (!assertCajaOpen()) return;

        List<Mesa> libres = mesaCtrl.getAll().stream()
                .filter(m -> m.getStatus() == Mesa.Status.LIBRE).toList();
        if (libres.isEmpty()) { warn("No hay mesas libres disponibles."); return; }

        Mesa[] arr = libres.toArray(new Mesa[0]);
        Mesa sel = (Mesa) JOptionPane.showInputDialog(this,
                "<html>Mesa destino:<br>Total: <b>" + COP.format(current.getTotal()) + "</b></html>",
                "Enviar a Mesa", JOptionPane.QUESTION_MESSAGE, null, arr, arr[0]);
        if (sel == null) return;
        try {
            Pedido p = mesaCtrl.openPedido(sel);
            for (SaleItem si : current.getItems())
                mesaCtrl.addItem(p.getId(), si.getProduct(), si.getQuantity());
            current = new Sale();
            refreshCart();
            JOptionPane.showMessageDialog(this,
                    "<html>✅ Pedido enviado a <b>" + sel.getLabel() + "</b></html>",
                    "Enviado a Mesa", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            warn("Error al enviar a mesa: " + ex.getMessage());
        }
    }

    // ── Acciones MESA ─────────────────────────────────────────────────────────

    private void sendBill() {
        if (currentPedido.getItems().isEmpty()) { warn("El pedido está vacío."); return; }
        mesaCtrl.sendBill(currentPedido.getId(), currentMesa.getId());
        // Recargar estado actualizado desde BD
        currentMesa   = MesaDAO.findById(currentMesa.getId()).orElse(currentMesa);
        currentPedido = mesaCtrl.loadActivePedido(currentMesa);
        updateHeader();
        updateButtonCard();
        JOptionPane.showMessageDialog(this,
                "<html>✅ Cuenta enviada a <b>Mesa " + currentMesa.getNumber()
                + "</b><br>Total: " + COP.format(currentPedido.getTotal()) + "</html>",
                "Cuenta Enviada", JOptionPane.INFORMATION_MESSAGE);
    }

    private void payAndClose() {
        if (currentPedido.getItems().isEmpty()) { warn("El pedido está vacío."); return; }
        String[] methods = {"Efectivo","Tarjeta Débito","Tarjeta Crédito","Transferencia","Nequi"};
        String payment = (String) JOptionPane.showInputDialog(this,
                "<html><b>Mesa " + currentMesa.getNumber()
                + " — Cobro</b><br>Total: <b>" + COP.format(currentPedido.getTotal())
                + "</b><br><br>Método de pago:</html>",
                "Cobrar Mesa", JOptionPane.QUESTION_MESSAGE, null, methods, methods[0]);
        if (payment == null) return;
        try {
            mesaCtrl.closePedido(currentPedido.getId(), currentMesa.getId(), payment);
            JOptionPane.showMessageDialog(this,
                    "<html>✅ Mesa " + currentMesa.getNumber()
                    + " cobrada y liberada<br>Total: "
                    + COP.format(currentPedido.getTotal()) + " — " + payment + "</html>",
                    "Pago Registrado", JOptionPane.INFORMATION_MESSAGE);
            currentMesa   = null;
            currentPedido = null;
            current = new Sale();
            mainFrame.showPanel("mesas");  // Vuelve a mesas (refresca grid)
        } catch (Exception ex) {
            warn("Error al cerrar pedido: " + ex.getMessage());
        }
    }

    private void cancelPedido() {
        int ok = currentPedido.getItems().isEmpty() ? JOptionPane.YES_OPTION
                : JOptionPane.showConfirmDialog(this,
                "<html>¿Cancelar el pedido de Mesa " + currentMesa.getNumber()
                + "?<br>Se perderán todos los ítems.</html>",
                "Cancelar Pedido", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (ok == JOptionPane.YES_OPTION) {
            mesaCtrl.cancelPedido(currentPedido.getId(), currentMesa.getId());
            currentMesa   = null;
            currentPedido = null;
            current = new Sale();
            mainFrame.showPanel("mesas");
        }
    }

    private void backToMesas() {
        releaseEmptyMesaIfNeeded();
        currentMesa   = null;
        currentPedido = null;
        current = new Sale();
        updateHeader();
        updateButtonCard();
        refreshCart();
        mainFrame.showPanel("mesas");
    }

    /**
     * Si la mesa actual quedó con un pedido sin ítems y no está en CUENTA_ENVIADA,
     * lo cancela y libera la mesa. Evita el estado "mesa OCUPADA sin items".
     */
    private void releaseEmptyMesaIfNeeded() {
        if (currentMesa == null || currentPedido == null) return;
        if (currentPedido.getStatus() == Pedido.Status.CUENTA_ENVIADA) return;
        if (currentPedido.getItems() == null || currentPedido.getItems().isEmpty()) {
            try {
                mesaCtrl.cancelPedido(currentPedido.getId(), currentMesa.getId());
            } catch (Exception ignored) {}
        }
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  ACTUALIZACIÓN DE UI
    // ══════════════════════════════════════════════════════════════════════════

    private void updateHeader() {
        if (currentMesa == null) {
            lblHeaderTitle.setText("ATENDIENDO");
            lblHeaderStatus.setVisible(false);
        } else {
            lblHeaderTitle.setText("Mesa " + currentMesa.getNumber());
            if (currentPedido != null) {
                boolean cuentaEnviada =
                        currentPedido.getStatus() == Pedido.Status.CUENTA_ENVIADA;
                lblHeaderStatus.setText(cuentaEnviada ? "  ● CUENTA ENVIADA" : "  ● ABIERTA");
                lblHeaderStatus.setForeground(cuentaEnviada
                        ? UITheme.WARNING : new Color(134, 239, 172));
            }
            lblHeaderStatus.setVisible(true);
        }
        if (lblCajaWarning != null) lblCajaWarning.setVisible(!cajaCtrl.isOpen());
    }

    private void updateButtonCard() {
        if (currentMesa == null) {
            btnCardLayout.show(btnCardPanel, CARD_MOSTRADOR);
        } else if (currentPedido != null
                && currentPedido.getStatus() == Pedido.Status.CUENTA_ENVIADA) {
            btnCardLayout.show(btnCardPanel, CARD_MESA_CUENTA);
        } else {
            btnCardLayout.show(btnCardPanel, CARD_MESA_ABIERTA);
        }
    }

    private void refreshCart() {
        if (cartModel == null) return;
        if (lblCajaWarning != null) lblCajaWarning.setVisible(!cajaCtrl.isOpen());

        List<SaleItem> items;
        BigDecimal total;
        if (currentMesa != null && currentPedido != null) {
            items = currentPedido.getItems();
            total = currentPedido.getTotal();
        } else {
            items = current.getItems();
            total = current.getTotal();
        }

        cartModel.setRowCount(0);
        for (SaleItem item : items) {
            int stock = item.getProduct().getStock();
            cartModel.addRow(new Object[]{
                stock >= 999 ? "∞" : String.valueOf(stock),
                item.getProduct().getName(),
                item.getQuantity(),
                COP.format(item.getUnitPrice()),
                COP.format(item.getSubtotal()),
                "✕"
            });
        }
        if (lblTotal != null) lblTotal.setText(COP.format(total));
    }

    // ── Refresh desde MainFrame (nav barra lateral → resetear a MOSTRADOR) ────

    public void refresh() {
        // Al navegar al panel via sidebar, volver a modo MOSTRADOR.
        // Si veníamos de una mesa abierta sin items, liberarla antes de resetear.
        releaseEmptyMesaIfNeeded();
        currentMesa   = null;
        currentPedido = null;
        current = new Sale();
        if (lblHeaderTitle != null) updateHeader();
        if (btnCardLayout  != null) updateButtonCard();
        refreshCart();
        loadProducts();
    }

    // ── Verificar caja abierta ────────────────────────────────────────────────

    private boolean assertCajaOpen() {
        if (cajaCtrl.isOpen()) return true;
        int c = JOptionPane.showConfirmDialog(this,
                "<html><b>La caja está cerrada.</b><br>"
                + "Debe abrir la caja antes de operar.<br><br>¿Ir a Caja ahora?</html>",
                "Caja cerrada", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (c == JOptionPane.YES_OPTION) mainFrame.showPanel("caja");
        return false;
    }

    private void warn(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Atención", JOptionPane.WARNING_MESSAGE);
    }

    private String htmlWrap(String s, int max) {
        if (s.length() <= max) return s;
        int idx = s.lastIndexOf(' ', max);
        if (idx <= 0) idx = max;
        return s.substring(0, idx) + "<br>" + s.substring(idx).trim();
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  INNER CLASSES
    // ══════════════════════════════════════════════════════════════════════════

    static class DeleteBtnRenderer extends DefaultTableCellRenderer {
        @Override public Component getTableCellRendererComponent(
                JTable t, Object v, boolean sel, boolean f, int row, int col) {
            JLabel lbl = new JLabel("✕") {
                @Override protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(UITheme.DANGER_BG);
                    g2.fillRoundRect(3, 4, getWidth()-6, getHeight()-8, 8, 8);
                    g2.dispose();
                    super.paintComponent(g);
                }
                @Override public boolean isOpaque() { return false; }
            };
            lbl.setHorizontalAlignment(SwingConstants.CENTER);
            lbl.setForeground(UITheme.DANGER);
            lbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
            JPanel wrap = new JPanel(new GridBagLayout());
            wrap.setBackground(row % 2 == 0 ? UITheme.CARD_BG : UITheme.ROW_ALT);
            if (sel) wrap.setBackground(new Color(219, 234, 254));
            wrap.add(lbl);
            return wrap;
        }
    }

    static class WrapLayout extends FlowLayout {
        WrapLayout(int align, int hgap, int vgap) { super(align, hgap, vgap); }
        @Override public Dimension preferredLayoutSize(Container t) { return calc(t, true);  }
        @Override public Dimension minimumLayoutSize(Container t)   { return calc(t, false); }
        private Dimension calc(Container t, boolean pref) {
            synchronized (t.getTreeLock()) {
                int tw = t.getWidth(); if (tw == 0) tw = Integer.MAX_VALUE;
                int hg = getHgap(), vg = getVgap();
                Insets ins = t.getInsets();
                int maxW = tw - ins.left - ins.right - hg * 2;
                int rw = 0, rh = 0, h = vg;
                for (Component c : t.getComponents()) {
                    if (!c.isVisible()) continue;
                    Dimension d = pref ? c.getPreferredSize() : c.getMinimumSize();
                    if (rw + d.width > maxW) { h += rh + vg; rw = 0; rh = 0; }
                    rw += d.width + hg;
                    rh = Math.max(rh, d.height);
                }
                return new Dimension(tw, h + rh + vg + ins.top + ins.bottom);
            }
        }
    }
}
