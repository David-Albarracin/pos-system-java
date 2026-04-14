package pos.system.java.view.dialogs;

import pos.system.java.model.Sale;
import pos.system.java.model.SaleItem;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class SaleDetailDialog extends JDialog {

    private static final Color PRIMARY = new Color(21, 101, 192);
    private static final Color BG      = new Color(248, 249, 250);
    private static final NumberFormat COP = NumberFormat.getCurrencyInstance(new Locale("es", "CO"));

    public SaleDetailDialog(Frame parent, Sale sale) {
        super(parent, "Detalle de Venta #" + sale.getId(), true);
        setSize(560, 480);
        setLocationRelativeTo(parent);
        setResizable(false);
        initComponents(sale);
    }

    private void initComponents(Sale sale) {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Color.WHITE);

        // Header
        JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 12));
        header.setBackground(PRIMARY);
        JLabel lblTitle = new JLabel("Detalle de Venta #" + sale.getId());
        lblTitle.setForeground(Color.WHITE);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        header.add(lblTitle);
        root.add(header, BorderLayout.NORTH);

        // Info section
        JPanel infoPanel = new JPanel(new GridLayout(2, 2, 10, 5));
        infoPanel.setBackground(BG);
        infoPanel.setBorder(new EmptyBorder(12, 20, 12, 20));

        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        addInfo(infoPanel, "Fecha:", sale.getDate().format(fmt));
        addInfo(infoPanel, "Cliente:", sale.getCustomerName());
        addInfo(infoPanel, "Pago:", sale.getPaymentMethod());
        addInfo(infoPanel, "Total:", COP.format(sale.getTotal()));
        root.add(infoPanel, BorderLayout.NORTH);

        // Table
        String[] cols = {"Producto", "Cant.", "Precio Unit.", "Subtotal"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        for (SaleItem item : sale.getItems()) {
            model.addRow(new Object[]{
                item.getProduct().getName(),
                item.getQuantity(),
                COP.format(item.getUnitPrice()),
                COP.format(item.getSubtotal())
            });
        }

        JTable table = new JTable(model);
        styleTable(table);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(224, 224, 224)));
        root.add(scroll, BorderLayout.CENTER);

        // Footer total
        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(new Color(232, 245, 233));
        footer.setBorder(new EmptyBorder(12, 20, 12, 20));
        JLabel lblTotal = new JLabel("TOTAL:  " + COP.format(sale.getTotal()));
        lblTotal.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblTotal.setForeground(new Color(27, 94, 32));
        footer.add(lblTotal, BorderLayout.EAST);

        JButton btnClose = new JButton("Cerrar");
        btnClose.setBackground(PRIMARY);
        btnClose.setForeground(Color.WHITE);
        btnClose.setBorderPainted(false);
        btnClose.setFocusPainted(false);
        btnClose.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnClose.addActionListener(e -> dispose());
        footer.add(btnClose, BorderLayout.WEST);
        root.add(footer, BorderLayout.SOUTH);

        setContentPane(root);
    }

    private void addInfo(JPanel panel, String label, String value) {
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lbl.setForeground(new Color(96, 125, 139));
        panel.add(lbl);
        JLabel val = new JLabel(value);
        val.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        panel.add(val);
    }

    private void styleTable(JTable table) {
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setRowHeight(30);
        table.setShowHorizontalLines(true);
        table.setGridColor(new Color(224, 224, 224));
        table.setSelectionBackground(new Color(187, 222, 251));
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        table.getTableHeader().setBackground(new Color(33, 150, 243));
        table.getTableHeader().setForeground(Color.WHITE);
        table.getTableHeader().setReorderingAllowed(false);

        DefaultTableCellRenderer rightRenderer = new DefaultTableCellRenderer();
        rightRenderer.setHorizontalAlignment(SwingConstants.RIGHT);
        table.getColumnModel().getColumn(1).setCellRenderer(rightRenderer);
        table.getColumnModel().getColumn(2).setCellRenderer(rightRenderer);
        table.getColumnModel().getColumn(3).setCellRenderer(rightRenderer);
    }
}
