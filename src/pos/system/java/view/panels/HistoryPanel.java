package pos.system.java.view.panels;

import pos.system.java.controller.SaleController;
import pos.system.java.model.Sale;
import pos.system.java.model.SaleItem;
import pos.system.java.util.ImageUtil;
import pos.system.java.view.MainFrame;
import pos.system.java.view.dialogs.SaleDetailDialog;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.*;
import java.awt.*;
import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

public class HistoryPanel extends JPanel {

    private static final Color PRIMARY  = new Color(21, 101, 192);
    private static final NumberFormat COP = NumberFormat.getCurrencyInstance(new Locale("es", "CO"));
    private static final DateTimeFormatter DT_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final MainFrame mainFrame;
    private final SaleController controller = new SaleController();

    private JTable table;
    private DefaultTableModel tableModel;
    private JLabel lblTotalSales;
    private JLabel lblTotalRevenue;

    private static final String[] COLUMNS = {"#", "Fecha y Hora", "Cliente", "Método Pago", "Productos", "Total"};

    public HistoryPanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        setBackground(new Color(245, 247, 250));
        setLayout(new BorderLayout());
        initComponents();
    }

    private void initComponents() {
        add(createTitleBar(), BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(0, 12));
        center.setOpaque(false);
        center.setBorder(new EmptyBorder(16, 16, 16, 16));

        center.add(createSummaryBar(), BorderLayout.NORTH);
        center.add(createTablePanel(), BorderLayout.CENTER);

        add(center, BorderLayout.CENTER);
        refresh();
    }

    private JPanel createTitleBar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 14));
        bar.setBackground(Color.WHITE);
        bar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(224, 224, 224)));
        JLabel lbl = new JLabel("Historial de Ventas");
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lbl.setForeground(new Color(33, 33, 33));
        bar.add(lbl);
        return bar;
    }

    private JPanel createSummaryBar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 8));
        bar.setBackground(Color.WHITE);
        bar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(224, 224, 224)),
                new EmptyBorder(8, 16, 8, 16)));

        lblTotalSales   = createSummaryLabel("0 ventas totales", new Color(33, 150, 243));
        lblTotalRevenue = createSummaryLabel("$0 ingresos totales", new Color(46, 125, 50));

        bar.add(new JLabel(ImageUtil.getIcon("list.png", 18, 18)));
        bar.add(lblTotalSales);
        bar.add(new JSeparator(SwingConstants.VERTICAL) {{ setPreferredSize(new Dimension(1, 24)); }});
        bar.add(new JLabel(ImageUtil.getIcon("nuevo.png", 18, 18)));
        bar.add(lblTotalRevenue);

        // Refresh button
        JButton btnRefresh = new JButton("Actualizar", ImageUtil.getIcon("update.png", 14, 14));
        btnRefresh.setBackground(PRIMARY);
        btnRefresh.setForeground(Color.WHITE);
        btnRefresh.setBorderPainted(false);
        btnRefresh.setFocusPainted(false);
        btnRefresh.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnRefresh.setPreferredSize(new Dimension(110, 30));
        btnRefresh.addActionListener(e -> refresh());

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        right.setOpaque(false);
        right.add(btnRefresh);

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);
        wrapper.add(bar, BorderLayout.CENTER);
        wrapper.add(right, BorderLayout.EAST);
        return wrapper;
    }

    private JLabel createSummaryLabel(String text, Color color) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lbl.setForeground(color);
        return lbl;
    }

    private JPanel createTablePanel() {
        tableModel = new DefaultTableModel(COLUMNS, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        table = new JTable(tableModel);
        styleTable();

        // Double-click to view detail
        table.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) showDetail();
            }
        });

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(224, 224, 224)));
        scroll.getViewport().setBackground(Color.WHITE);

        // Detail button
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 8));
        btnPanel.setOpaque(false);

        JButton btnDetail = new JButton("Ver Detalle", ImageUtil.getIcon("info.png", 16, 16));
        btnDetail.setBackground(PRIMARY);
        btnDetail.setForeground(Color.WHITE);
        btnDetail.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnDetail.setBorderPainted(false);
        btnDetail.setFocusPainted(false);
        btnDetail.setPreferredSize(new Dimension(130, 34));
        btnDetail.addActionListener(e -> showDetail());

        JLabel hint = new JLabel("Doble clic para ver detalle");
        hint.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        hint.setForeground(new Color(158, 158, 158));

        btnPanel.add(hint);
        btnPanel.add(Box.createHorizontalStrut(10));
        btnPanel.add(btnDetail);

        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        panel.add(scroll, BorderLayout.CENTER);
        panel.add(btnPanel, BorderLayout.SOUTH);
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

        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 12));
        header.setBackground(new Color(81, 45, 168));
        header.setForeground(Color.WHITE);
        header.setReorderingAllowed(false);

        int[] widths = {50, 150, 160, 140, 70, 130};
        for (int i = 0; i < widths.length; i++)
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);

        // Right-align total
        DefaultTableCellRenderer rightRenderer = new DefaultTableCellRenderer();
        rightRenderer.setHorizontalAlignment(SwingConstants.RIGHT);
        table.getColumnModel().getColumn(5).setCellRenderer(rightRenderer);

        // Center items count
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        table.getColumnModel().getColumn(4).setCellRenderer(centerRenderer);

        // Striped rows
        table.setDefaultRenderer(Object.class, new StripedRenderer());
    }

    private void showDetail() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Seleccione una venta para ver el detalle.",
                    "Atención", JOptionPane.WARNING_MESSAGE);
            return;
        }
        List<Sale> sales = controller.getAll();
        if (row < sales.size()) {
            Sale sale = sales.get(row);
            SaleDetailDialog dlg = new SaleDetailDialog(
                    (Frame) SwingUtilities.getWindowAncestor(this), sale);
            dlg.setVisible(true);
        }
    }

    public void refresh() {
        tableModel.setRowCount(0);
        List<Sale> sales = controller.getAll();
        double totalRevenue = 0;

        for (Sale sale : sales) {
            int itemCount = sale.getItems().stream().mapToInt(SaleItem::getQuantity).sum();
            tableModel.addRow(new Object[]{
                "#" + sale.getId(),
                sale.getDate().format(DT_FMT),
                sale.getCustomerName(),
                sale.getPaymentMethod(),
                itemCount + " ítem(s)",
                COP.format(sale.getTotal())
            });
            totalRevenue += sale.getTotal().doubleValue();
        }

        lblTotalSales.setText(sales.size() + " venta(s) registrada(s)");
        lblTotalRevenue.setText(COP.format(totalRevenue) + " ingresos totales");
    }

    static class StripedRenderer extends DefaultTableCellRenderer {
        private static final Color ROW_EVEN = Color.WHITE;
        private static final Color ROW_ODD  = new Color(248, 245, 255);

        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel,
                                                       boolean focus, int row, int col) {
            super.getTableCellRendererComponent(t, v, sel, focus, row, col);
            if (!sel) setBackground(row % 2 == 0 ? ROW_EVEN : ROW_ODD);
            setBorder(new EmptyBorder(0, 8, 0, 8));
            return this;
        }
    }
}
