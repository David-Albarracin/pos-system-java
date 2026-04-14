package pos.system.java.view.panels;

import pos.system.java.controller.ProductController;
import pos.system.java.model.Product;
import pos.system.java.util.ImageUtil;
import pos.system.java.util.UITheme;
import pos.system.java.view.MainFrame;
import pos.system.java.view.dialogs.ProductDialog;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.*;
import java.awt.*;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class ProductPanel extends JPanel {

    private static final Color TABLE_HEADER = new Color(29, 78, 216);
    private static final NumberFormat COP   = NumberFormat.getCurrencyInstance(new Locale("es", "CO"));

    private final MainFrame mainFrame;
    private final ProductController ctrl = new ProductController();

    private JTable table;
    private DefaultTableModel model;
    private JTextField txtSearch;
    private JLabel lblCount;
    private JPanel gridPanel;
    private JPanel tableView;
    private JPanel gridView;
    private boolean showingGrid = false;

    private static final String[] COLS = {"#", "Código", "Nombre del Producto", "Categoría", "Precio", "Stock", "Estado"};

    public ProductPanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        setBackground(UITheme.PAGE_BG);
        setLayout(new BorderLayout());
        initComponents();
    }

    private void initComponents() {
        add(UITheme.pageTitleBar("Gestión de Productos", "Agregar, editar y eliminar productos del catálogo"),
                BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(0, 16));
        body.setOpaque(false);
        body.setBorder(new EmptyBorder(20, 20, 20, 20));
        body.add(buildToolbar(), BorderLayout.NORTH);
        body.add(buildTableCard(), BorderLayout.CENTER);

        add(body, BorderLayout.CENTER);
    }

    // ── Toolbar ───────────────────────────────────────────────────────────────

    private JPanel buildToolbar() {
        JPanel bar = new JPanel(new BorderLayout(12, 0));
        bar.setOpaque(false);

        // Search
        JPanel searchBox = new JPanel(new BorderLayout(0, 0)) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(UITheme.CARD_BG);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 8, 8);
                g2.setColor(UITheme.BORDER);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 8, 8);
                g2.dispose();
            }
            @Override public boolean isOpaque() { return false; }
        };
        searchBox.setPreferredSize(new Dimension(300, 38));

        ImageIcon searchIc = ImageUtil.getIcon("ic_search.png", 16, 16);
        JLabel searchIcon = new JLabel(searchIc);
        searchIcon.setBorder(new EmptyBorder(0, 10, 0, 4));

        txtSearch = new JTextField();
        txtSearch.setBorder(new EmptyBorder(5, 4, 5, 10));
        txtSearch.setFont(UITheme.body());
        txtSearch.setOpaque(false);
        txtSearch.setForeground(UITheme.TXT_BODY);
        txtSearch.setCaretColor(UITheme.PRIMARY);
        txtSearch.addActionListener(e -> loadData(txtSearch.getText()));

        JButton btnClear = new JButton("✕");
        btnClear.setBorder(new EmptyBorder(0, 6, 0, 8));
        btnClear.setContentAreaFilled(false);
        btnClear.setBorderPainted(false);
        btnClear.setFocusPainted(false);
        btnClear.setForeground(UITheme.TXT_MUTED);
        btnClear.setFont(UITheme.small());
        btnClear.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnClear.addActionListener(e -> { txtSearch.setText(""); loadData(""); });

        searchBox.add(searchIcon, BorderLayout.WEST);
        searchBox.add(txtSearch,  BorderLayout.CENTER);
        searchBox.add(btnClear,   BorderLayout.EAST);

        JButton btnSearch = UITheme.btnPrimary("Buscar", searchIc);
        btnSearch.setPreferredSize(new Dimension(100, 38));
        btnSearch.addActionListener(e -> loadData(txtSearch.getText()));

        JPanel leftSearch = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        leftSearch.setOpaque(false);
        leftSearch.add(searchBox);
        leftSearch.add(btnSearch);

        // Action buttons
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);

        JButton btnAdd    = UITheme.btnSuccess("Agregar",  ImageUtil.getIcon("ic_add.png",    16, 16));
        JButton btnEdit   = UITheme.btnWarning("Editar",   ImageUtil.getIcon("ic_edit.png",   16, 16));
        JButton btnDelete = UITheme.btnDanger ("Eliminar", ImageUtil.getIcon("ic_delete.png", 16, 16));
        JButton btnRefresh= UITheme.btnPrimary("",         ImageUtil.getIcon("ic_refresh.png", 16, 16));
        JButton btnToggle = UITheme.btnGray   ("⊞ Grid",   null);

        btnAdd.setPreferredSize(new Dimension(110, 38));
        btnEdit.setPreferredSize(new Dimension(90, 38));
        btnDelete.setPreferredSize(new Dimension(100, 38));
        btnRefresh.setPreferredSize(new Dimension(38, 38));
        btnToggle.setPreferredSize(new Dimension(80, 38));

        btnAdd.addActionListener(e     -> onAdd());
        btnEdit.addActionListener(e    -> onEdit());
        btnDelete.addActionListener(e  -> onDelete());
        btnRefresh.addActionListener(e -> refresh());
        btnToggle.addActionListener(e  -> {
            showingGrid = !showingGrid;
            btnToggle.setText(showingGrid ? "☰ Lista" : "⊞ Grid");
            if (tableView != null && gridView != null) {
                tableView.setVisible(!showingGrid);
                gridView.setVisible(showingGrid);
            }
            loadData(txtSearch != null ? txtSearch.getText() : "");
        });

        actions.add(btnAdd);
        actions.add(btnEdit);
        actions.add(btnDelete);
        actions.add(btnRefresh);
        actions.add(btnToggle);

        bar.add(leftSearch, BorderLayout.WEST);
        bar.add(actions,    BorderLayout.EAST);
        return bar;
    }

    // ── Tabla ─────────────────────────────────────────────────────────────────

    private JPanel buildTableCard() {
        JPanel card = UITheme.card();
        card.setLayout(new BorderLayout());

        // Card header
        JPanel cardHeader = new JPanel(new BorderLayout());
        cardHeader.setOpaque(false);
        cardHeader.setBorder(new EmptyBorder(14, 16, 10, 16));

        JLabel cardTitle = new JLabel("Catálogo de Productos");
        cardTitle.setFont(UITheme.h3());
        cardTitle.setForeground(UITheme.TXT_H);

        lblCount = new JLabel();
        lblCount.setFont(UITheme.small());
        lblCount.setForeground(UITheme.TXT_MUTED);

        cardHeader.add(cardTitle, BorderLayout.WEST);
        cardHeader.add(lblCount,  BorderLayout.EAST);

        // Table
        model = new DefaultTableModel(COLS, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(model);
        UITheme.styleTable(table, TABLE_HEADER);

        // Custom status renderer
        table.getColumnModel().getColumn(6).setCellRenderer(new StatusChipRenderer());

        // Right-align price & stock
        DefaultTableCellRenderer right = new DefaultTableCellRenderer();
        right.setHorizontalAlignment(SwingConstants.RIGHT);
        table.getColumnModel().getColumn(4).setCellRenderer(right);
        table.getColumnModel().getColumn(5).setCellRenderer(right);

        // Column widths
        int[] w = {40, 100, 230, 110, 120, 70, 90};
        for (int i = 0; i < w.length; i++)
            table.getColumnModel().getColumn(i).setPreferredWidth(w[i]);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(UITheme.CARD_BG);

        // Status bar
        JPanel statusBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 6));
        statusBar.setOpaque(false);
        statusBar.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, UITheme.DIVIDER));

        JLabel hint = new JLabel("Doble clic para editar  ·  Supr para eliminar");
        hint.setFont(UITheme.small());
        hint.setForeground(UITheme.TXT_MUTED);

        JLabel selLabel = new JLabel();
        selLabel.setFont(UITheme.small());
        selLabel.setForeground(UITheme.PRIMARY);
        table.getSelectionModel().addListSelectionListener(e -> {
            int n = table.getSelectedRowCount();
            selLabel.setText(n > 0 ? n + " seleccionado(s)" : "");
        });

        // Double-click to edit
        table.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) onEdit();
            }
        });

        // Delete key
        table.getInputMap(JComponent.WHEN_FOCUSED)
             .put(KeyStroke.getKeyStroke("DELETE"), "delete");
        table.getActionMap().put("delete", new AbstractAction() {
            @Override public void actionPerformed(java.awt.event.ActionEvent e) { onDelete(); }
        });

        statusBar.add(hint);
        statusBar.add(Box.createHorizontalStrut(12));
        statusBar.add(selLabel);

        // Grid view de imágenes
        gridPanel = new JPanel(new WrapLayout(FlowLayout.LEFT, 12, 12));
        gridPanel.setBackground(UITheme.CARD_BG);
        JScrollPane gridScroll = new JScrollPane(gridPanel);
        gridScroll.setBorder(BorderFactory.createEmptyBorder());
        gridScroll.getViewport().setBackground(UITheme.CARD_BG);
        gridScroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

        tableView = new JPanel(new BorderLayout());
        tableView.setOpaque(false);
        tableView.add(scroll, BorderLayout.CENTER);

        gridView = new JPanel(new BorderLayout());
        gridView.setOpaque(false);
        gridView.add(gridScroll, BorderLayout.CENTER);
        gridView.setVisible(false);

        JPanel content = new JPanel(new BorderLayout());
        content.setOpaque(false);
        content.add(tableView, BorderLayout.CENTER);
        content.add(gridView,  BorderLayout.NORTH);

        // Hack: use a CardLayout to swap views
        JPanel views = new JPanel(new CardLayout());
        views.setOpaque(false);
        views.add(tableView, "list");
        views.add(gridView,  "grid");

        card.add(cardHeader, BorderLayout.NORTH);
        card.add(views,      BorderLayout.CENTER);
        card.add(statusBar,  BorderLayout.SOUTH);

        loadData("");
        return card;
    }

    // ── Cargar datos ──────────────────────────────────────────────────────────

    private void loadData(String query) {
        List<Product> list = ctrl.search(query);

        // Lista
        model.setRowCount(0);
        for (Product p : list) {
            String status = p.getStock() == 0 ? "Sin stock"
                    : p.getStock() <= 5 ? "Stock bajo" : "Disponible";
            model.addRow(new Object[]{
                p.getId(), p.getBarcode(), p.getName(),
                p.getCategory().getName(), COP.format(p.getPrice()),
                p.getStock(), status
            });
        }
        lblCount.setText(list.size() + " producto(s)");

        // Grid
        if (gridPanel != null) {
            gridPanel.removeAll();
            for (Product p : list) gridPanel.add(buildProductCard(p));
            gridPanel.revalidate();
            gridPanel.repaint();
        }
    }

    private JPanel buildProductCard(Product p) {
        JPanel card = new JPanel(new BorderLayout(0, 4)) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(UITheme.CARD_BG);
                g2.fillRoundRect(0, 0, getWidth()-4, getHeight()-4, 10, 10);
                g2.setColor(UITheme.BORDER);
                g2.drawRoundRect(0, 0, getWidth()-5, getHeight()-5, 10, 10);
                g2.dispose();
                super.paintComponent(g);
            }
            @Override public boolean isOpaque() { return false; }
        };
        card.setPreferredSize(new Dimension(140, 170));
        card.setBorder(new EmptyBorder(10, 10, 8, 10));
        card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        // Imagen
        ImageIcon img = p.hasImage()
                ? pos.system.java.util.ImageUtil.loadProductImage(p.getImagePath(), 90, 70)
                : null;
        if (img == null) img = pos.system.java.util.ImageUtil.productPlaceholder(90, 70);
        JLabel imgLbl = new JLabel(img);
        imgLbl.setHorizontalAlignment(SwingConstants.CENTER);
        card.add(imgLbl, BorderLayout.CENTER);

        // Info
        JPanel info = new JPanel();
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        info.setOpaque(false);

        JLabel nameL = new JLabel("<html><center>" + truncate(p.getName(), 16) + "</center></html>");
        nameL.setFont(UITheme.small());
        nameL.setForeground(UITheme.TXT_BODY);
        nameL.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel priceL = new JLabel(COP.format(p.getPrice()));
        priceL.setFont(new Font("Segoe UI", Font.BOLD, 12));
        priceL.setForeground(UITheme.PRIMARY);
        priceL.setAlignmentX(Component.CENTER_ALIGNMENT);

        Color stockColor = p.getStock() == 0 ? UITheme.DANGER
                : p.getStock() <= 5 ? UITheme.WARNING : UITheme.TXT_MUTED;
        JLabel stockL = new JLabel("Stock: " + p.getStock());
        stockL.setFont(UITheme.small());
        stockL.setForeground(stockColor);
        stockL.setAlignmentX(Component.CENTER_ALIGNMENT);

        info.add(nameL);
        info.add(priceL);
        info.add(stockL);
        card.add(info, BorderLayout.SOUTH);

        card.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) {
                    // Seleccionar y abrir edición
                    for (int r = 0; r < model.getRowCount(); r++) {
                        if (model.getValueAt(r, 0).equals(p.getId())) {
                            table.setRowSelectionInterval(r, r);
                            break;
                        }
                    }
                    onEdit();
                }
            }
        });
        return card;
    }

    private String truncate(String s, int max) {
        return s.length() > max ? s.substring(0, max - 1) + "…" : s;
    }

    // WrapLayout
    static class WrapLayout extends FlowLayout {
        WrapLayout(int align, int hg, int vg) { super(align, hg, vg); }
        @Override public Dimension preferredLayoutSize(Container t) { return calc(t, true); }
        @Override public Dimension minimumLayoutSize(Container t)   { return calc(t, false); }
        private Dimension calc(Container t, boolean pref) {
            synchronized (t.getTreeLock()) {
                int w = t.getWidth(); if (w == 0) w = Integer.MAX_VALUE;
                int hg = getHgap(), vg = getVgap();
                Insets ins = t.getInsets();
                int mw = w - ins.left - ins.right - hg*2, rw = 0, rh = 0, h = vg;
                for (Component c : t.getComponents()) {
                    if (!c.isVisible()) continue;
                    Dimension d = pref ? c.getPreferredSize() : c.getMinimumSize();
                    if (rw + d.width > mw) { h += rh + vg; rw = 0; rh = 0; }
                    rw += d.width + hg; rh = Math.max(rh, d.height);
                }
                return new Dimension(w, h + rh + vg + ins.top + ins.bottom);
            }
        }
    }

    // ── CRUD handlers ─────────────────────────────────────────────────────────

    private void onAdd() {
        ProductDialog dlg = new ProductDialog(
                (Frame) SwingUtilities.getWindowAncestor(this), "Agregar Producto", null);
        dlg.setVisible(true);
        if (dlg.getResult() != null) {
            ctrl.create(dlg.getResult());
            refresh();
            toast("Producto agregado exitosamente.");
        }
    }

    private void onEdit() {
        int row = table.getSelectedRow();
        if (row < 0) { warn("Seleccione un producto para editar."); return; }
        int id = (Integer) model.getValueAt(row, 0);
        ctrl.getById(id).ifPresent(p -> {
            ProductDialog dlg = new ProductDialog(
                    (Frame) SwingUtilities.getWindowAncestor(this), "Editar Producto", p);
            dlg.setVisible(true);
            if (dlg.getResult() != null) {
                ctrl.update(dlg.getResult());
                refresh();
                toast("Producto actualizado correctamente.");
            }
        });
    }

    private void onDelete() {
        int row = table.getSelectedRow();
        if (row < 0) { warn("Seleccione un producto para eliminar."); return; }
        String name = (String) model.getValueAt(row, 2);
        int ok = JOptionPane.showConfirmDialog(this,
                "¿Eliminar el producto \"" + name + "\"?\nEsta acción no se puede deshacer.",
                "Confirmar eliminación", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (ok == JOptionPane.YES_OPTION) {
            ctrl.delete((Integer) model.getValueAt(row, 0));
            refresh();
            toast("Producto eliminado.");
        }
    }

    public void refresh() { loadData(txtSearch != null ? txtSearch.getText() : ""); }

    private void toast(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Éxito", JOptionPane.INFORMATION_MESSAGE);
    }
    private void warn(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Atención", JOptionPane.WARNING_MESSAGE);
    }

    // ── Status chip renderer ──────────────────────────────────────────────────

    static class StatusChipRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object v,
                boolean sel, boolean focus, int row, int col) {
            JLabel lbl = new JLabel(v != null ? v.toString() : "") {
                @Override protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(getBackground());
                    g2.fillRoundRect(2, 4, getWidth() - 4, getHeight() - 8, 10, 10);
                    g2.dispose();
                    super.paintComponent(g);
                }
                @Override public boolean isOpaque() { return false; }
            };
            lbl.setHorizontalAlignment(SwingConstants.CENTER);
            lbl.setFont(new Font("Segoe UI", Font.BOLD, 11));
            lbl.setBorder(new EmptyBorder(0, 4, 0, 4));

            String status = v != null ? v.toString() : "";
            if (!sel) {
                switch (status) {
                    case "Disponible":
                        lbl.setBackground(UITheme.SUCCESS_BG); lbl.setForeground(UITheme.SUCCESS_FG); break;
                    case "Stock bajo":
                        lbl.setBackground(UITheme.WARNING_BG); lbl.setForeground(UITheme.WARNING_FG); break;
                    default:
                        lbl.setBackground(UITheme.DANGER_BG);  lbl.setForeground(UITheme.DANGER_FG);
                }
            } else {
                lbl.setBackground(new Color(219, 234, 254));
                lbl.setForeground(new Color(30, 58, 138));
            }

            // Alternating row bg
            JPanel wrapper = new JPanel(new GridBagLayout());
            wrapper.setBackground(row % 2 == 0 ? UITheme.CARD_BG : UITheme.ROW_ALT);
            if (sel) wrapper.setBackground(new Color(219, 234, 254));
            wrapper.add(lbl);
            return wrapper;
        }
    }
}
