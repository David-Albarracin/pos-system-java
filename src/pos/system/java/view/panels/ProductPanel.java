package pos.system.java.view.panels;

import pos.system.java.controller.ProductController;
import pos.system.java.model.Product;
import pos.system.java.util.ImageUtil;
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

    private static final Color PRIMARY  = new Color(21, 101, 192);
    private static final Color SUCCESS  = new Color(46, 125, 50);
    private static final Color DANGER   = new Color(183, 28, 28);
    private static final NumberFormat COP = NumberFormat.getCurrencyInstance(new Locale("es", "CO"));

    private final MainFrame mainFrame;
    private final ProductController controller = new ProductController();

    private JTable table;
    private DefaultTableModel tableModel;
    private JTextField txtSearch;

    private static final String[] COLUMNS = {"ID", "Código", "Nombre", "Categoría", "Precio", "Stock", "Estado"};

    public ProductPanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        setBackground(new Color(245, 247, 250));
        setLayout(new BorderLayout());
        initComponents();
    }

    private void initComponents() {
        add(createTitleBar(), BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout());
        center.setOpaque(false);
        center.setBorder(new EmptyBorder(16, 16, 16, 16));
        center.add(createToolbar(), BorderLayout.NORTH);
        center.add(createTablePanel(), BorderLayout.CENTER);

        add(center, BorderLayout.CENTER);
    }

    private JPanel createTitleBar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 14));
        bar.setBackground(Color.WHITE);
        bar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(224, 224, 224)));
        JLabel lbl = new JLabel("Gestión de Productos");
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lbl.setForeground(new Color(33, 33, 33));
        bar.add(lbl);
        return bar;
    }

    private JPanel createToolbar() {
        JPanel bar = new JPanel(new BorderLayout(12, 0));
        bar.setOpaque(false);
        bar.setBorder(new EmptyBorder(0, 0, 12, 0));

        // Search
        JPanel searchPanel = new JPanel(new BorderLayout(6, 0));
        searchPanel.setOpaque(false);
        txtSearch = new JTextField();
        txtSearch.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtSearch.setPreferredSize(new Dimension(260, 34));
        txtSearch.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(189, 189, 189)),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)));
        txtSearch.setToolTipText("Buscar por nombre, código o categoría");

        JButton btnSearch = toolButton("Buscar", "search.png", PRIMARY);
        btnSearch.addActionListener(e -> loadData(txtSearch.getText()));
        txtSearch.addActionListener(e -> loadData(txtSearch.getText()));

        searchPanel.add(new JLabel(ImageUtil.getIcon("search.png", 16, 16)), BorderLayout.WEST);
        searchPanel.add(txtSearch, BorderLayout.CENTER);
        searchPanel.add(btnSearch, BorderLayout.EAST);

        // Action buttons
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btnPanel.setOpaque(false);

        JButton btnAdd    = toolButton("Agregar",    "add.png",    SUCCESS);
        JButton btnEdit   = toolButton("Editar",     "edit.png",   new Color(245, 124, 0));
        JButton btnDelete = toolButton("Eliminar",   "delete.png", DANGER);
        JButton btnRefresh= toolButton("Actualizar", "update.png", PRIMARY);

        btnAdd.addActionListener(e    -> onAdd());
        btnEdit.addActionListener(e   -> onEdit());
        btnDelete.addActionListener(e -> onDelete());
        btnRefresh.addActionListener(e -> refresh());

        btnPanel.add(btnAdd);
        btnPanel.add(btnEdit);
        btnPanel.add(btnDelete);
        btnPanel.add(btnRefresh);

        bar.add(searchPanel, BorderLayout.WEST);
        bar.add(btnPanel, BorderLayout.EAST);
        return bar;
    }

    private JButton toolButton(String text, String icon, Color color) {
        JButton btn = new JButton(text, ImageUtil.getIcon(icon, 16, 16));
        btn.setBackground(color);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(110, 34));
        btn.setIconTextGap(6);
        return btn;
    }

    private JPanel createTablePanel() {
        tableModel = new DefaultTableModel(COLUMNS, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
            @Override public Class<?> getColumnClass(int c) {
                if (c == 0) return Integer.class;
                if (c == 5) return Integer.class;
                return String.class;
            }
        };

        table = new JTable(tableModel);
        styleTable();

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(224, 224, 224)));
        scroll.getViewport().setBackground(Color.WHITE);

        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        panel.add(scroll, BorderLayout.CENTER);

        // Status bar
        JPanel statusBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        statusBar.setBackground(new Color(250, 250, 250));
        statusBar.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(224, 224, 224)));

        JLabel lblStatus = new JLabel();
        lblStatus.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblStatus.setForeground(new Color(117, 117, 117));
        statusBar.add(lblStatus);

        table.getSelectionModel().addListSelectionListener(e -> {
            int sel = table.getSelectedRowCount();
            lblStatus.setText(sel > 0 ? sel + " producto(s) seleccionado(s)" : "");
        });

        panel.add(statusBar, BorderLayout.SOUTH);

        loadData("");
        return panel;
    }

    private void styleTable() {
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setRowHeight(32);
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);
        table.setGridColor(new Color(238, 238, 238));
        table.setSelectionBackground(new Color(187, 222, 251));
        table.setSelectionForeground(Color.BLACK);
        table.setIntercellSpacing(new Dimension(0, 0));

        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 12));
        header.setBackground(new Color(33, 150, 243));
        header.setForeground(Color.WHITE);
        header.setReorderingAllowed(false);

        // Column widths
        int[] widths = {45, 100, 220, 110, 110, 70, 80};
        for (int i = 0; i < widths.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }

        // Right-align price and stock
        DefaultTableCellRenderer rightRenderer = new DefaultTableCellRenderer();
        rightRenderer.setHorizontalAlignment(SwingConstants.RIGHT);
        table.getColumnModel().getColumn(4).setCellRenderer(rightRenderer);
        table.getColumnModel().getColumn(5).setCellRenderer(rightRenderer);

        // Status cell renderer
        table.getColumnModel().getColumn(6).setCellRenderer(new StatusRenderer());

        // Alternating rows
        table.setDefaultRenderer(Object.class, new StripedRenderer());
        table.setDefaultRenderer(Integer.class, new StripedRenderer());
    }

    private void loadData(String query) {
        tableModel.setRowCount(0);
        List<Product> products = controller.search(query);
        for (Product p : products) {
            String status = p.getStock() == 0 ? "Sin stock"
                    : p.getStock() <= 5 ? "Stock bajo" : "Disponible";
            tableModel.addRow(new Object[]{
                p.getId(),
                p.getBarcode(),
                p.getName(),
                p.getCategory().getName(),
                COP.format(p.getPrice()),
                p.getStock(),
                status
            });
        }
    }

    private void onAdd() {
        ProductDialog dlg = new ProductDialog(
                (Frame) SwingUtilities.getWindowAncestor(this), "Agregar Producto", null);
        dlg.setVisible(true);
        if (dlg.getResult() != null) {
            controller.create(dlg.getResult());
            refresh();
            showSuccess("Producto agregado exitosamente.");
        }
    }

    private void onEdit() {
        int row = table.getSelectedRow();
        if (row < 0) { showWarning("Seleccione un producto para editar."); return; }
        int id = (Integer) tableModel.getValueAt(row, 0);
        controller.getById(id).ifPresent(product -> {
            ProductDialog dlg = new ProductDialog(
                    (Frame) SwingUtilities.getWindowAncestor(this), "Editar Producto", product);
            dlg.setVisible(true);
            if (dlg.getResult() != null) {
                controller.update(dlg.getResult());
                refresh();
                showSuccess("Producto actualizado exitosamente.");
            }
        });
    }

    private void onDelete() {
        int row = table.getSelectedRow();
        if (row < 0) { showWarning("Seleccione un producto para eliminar."); return; }
        String name = (String) tableModel.getValueAt(row, 2);
        int confirm = JOptionPane.showConfirmDialog(this,
                "¿Eliminar el producto \"" + name + "\"?\nEsta acción no se puede deshacer.",
                "Confirmar eliminación", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm == JOptionPane.YES_OPTION) {
            int id = (Integer) tableModel.getValueAt(row, 0);
            controller.delete(id);
            refresh();
            showSuccess("Producto eliminado exitosamente.");
        }
    }

    public void refresh() {
        loadData(txtSearch != null ? txtSearch.getText() : "");
    }

    private void showSuccess(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Éxito", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showWarning(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Atención", JOptionPane.WARNING_MESSAGE);
    }

    // ---- Custom renderers ----

    static class StripedRenderer extends DefaultTableCellRenderer {
        private static final Color ROW_EVEN = Color.WHITE;
        private static final Color ROW_ODD  = new Color(248, 250, 252);

        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel,
                                                       boolean focus, int row, int col) {
            super.getTableCellRendererComponent(t, v, sel, focus, row, col);
            if (!sel) setBackground(row % 2 == 0 ? ROW_EVEN : ROW_ODD);
            setBorder(new EmptyBorder(0, 8, 0, 8));
            return this;
        }
    }

    static class StatusRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel,
                                                       boolean focus, int row, int col) {
            super.getTableCellRendererComponent(t, v, sel, focus, row, col);
            String status = v != null ? v.toString() : "";
            setHorizontalAlignment(SwingConstants.CENTER);
            setFont(new Font("Segoe UI", Font.BOLD, 11));
            if (!sel) {
                switch (status) {
                    case "Disponible":
                        setBackground(new Color(232, 245, 233)); setForeground(new Color(27, 94, 32)); break;
                    case "Stock bajo":
                        setBackground(new Color(255, 243, 224)); setForeground(new Color(230, 81, 0)); break;
                    default:
                        setBackground(new Color(255, 235, 238)); setForeground(new Color(183, 28, 28));
                }
            }
            return this;
        }
    }
}
