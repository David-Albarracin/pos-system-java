package pos.system.java.view.dialogs;

import pos.system.java.model.Sale;
import pos.system.java.model.SaleItem;
import pos.system.java.util.ImageUtil;
import pos.system.java.util.UITheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class SaleDetailDialog extends JDialog {

    private static final NumberFormat COP = NumberFormat.getCurrencyInstance(new Locale("es", "CO"));
    private static final DateTimeFormatter DT = DateTimeFormatter.ofPattern("dd/MM/yyyy  HH:mm:ss");

    public SaleDetailDialog(Frame parent, Sale sale) {
        super(parent, "Detalle de Venta  #" + sale.getId(), true);
        setSize(580, 520);
        setLocationRelativeTo(parent);
        setResizable(false);
        initComponents(sale);
    }

    private void initComponents(Sale sale) {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UITheme.CARD_BG);

        // ── Header tipo recibo ──
        JPanel header = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(UITheme.PURPLE);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        header.setPreferredSize(new Dimension(0, 56));
        header.setBorder(new EmptyBorder(0, 20, 0, 20));

        JLabel lblTitle = new JLabel("Venta  #" + sale.getId());
        lblTitle.setForeground(Color.WHITE);
        lblTitle.setFont(UITheme.h2());

        JLabel lblDate = new JLabel(sale.getDate().format(DT));
        lblDate.setForeground(new Color(216, 180, 254));
        lblDate.setFont(UITheme.small());

        JPanel titleBox = new JPanel();
        titleBox.setLayout(new BoxLayout(titleBox, BoxLayout.Y_AXIS));
        titleBox.setOpaque(false);
        titleBox.add(Box.createVerticalGlue());
        titleBox.add(lblTitle);
        titleBox.add(lblDate);
        titleBox.add(Box.createVerticalGlue());
        header.add(titleBox, BorderLayout.CENTER);

        ImageIcon ic = ImageUtil.getIcon("ic_history.png", 24, 24);
        if (ic != null) header.add(new JLabel(ic), BorderLayout.EAST);

        root.add(header, BorderLayout.NORTH);

        // ── Info de la venta ──
        JPanel infoBar = new JPanel(new GridLayout(1, 3, 1, 0));
        infoBar.setBackground(UITheme.DIVIDER);
        infoBar.setBorder(new EmptyBorder(0, 0, 0, 0));

        infoBar.add(infoChip("Cliente", sale.getCustomerName(),
                ImageUtil.getIcon("ic_person.png", 14, 14), UITheme.PRIMARY_BG, UITheme.PRIMARY_FG));
        infoBar.add(infoChip("Método de Pago", sale.getPaymentMethod(),
                ImageUtil.getIcon("ic_save.png", 14, 14), UITheme.SUCCESS_BG, UITheme.SUCCESS_FG));
        infoBar.add(infoChip("Total", COP.format(sale.getTotal()),
                ImageUtil.getIcon("ic_info.png", 14, 14), UITheme.PURPLE_BG, UITheme.PURPLE_FG));

        root.add(infoBar, BorderLayout.AFTER_LAST_LINE);

        // ── Tabla de ítems ──
        String[] cols = {"Producto","Cantidad","Precio Unitario","Subtotal"};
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
        UITheme.styleTable(table, new Color(76, 29, 149));
        table.setRowHeight(32);

        int[] w = {220, 70, 130, 130};
        for (int i = 0; i < w.length; i++)
            table.getColumnModel().getColumn(i).setPreferredWidth(w[i]);

        DefaultTableCellRenderer right = new DefaultTableCellRenderer();
        right.setHorizontalAlignment(SwingConstants.RIGHT);
        DefaultTableCellRenderer center = new DefaultTableCellRenderer();
        center.setHorizontalAlignment(SwingConstants.CENTER);
        table.getColumnModel().getColumn(1).setCellRenderer(center);
        table.getColumnModel().getColumn(2).setCellRenderer(right);
        table.getColumnModel().getColumn(3).setCellRenderer(right);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createEmptyBorder());

        JPanel tableWrap = new JPanel(new BorderLayout());
        tableWrap.setBorder(new EmptyBorder(0, 16, 0, 16));
        tableWrap.setBackground(UITheme.CARD_BG);
        tableWrap.add(scroll, BorderLayout.CENTER);
        root.add(tableWrap, BorderLayout.CENTER);

        // ── Footer con total ──
        JPanel footer = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(UITheme.PURPLE_BG);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        footer.setBorder(new EmptyBorder(14, 20, 14, 20));

        JPanel totalBox = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        totalBox.setOpaque(false);
        JLabel lblTotalLbl = new JLabel("TOTAL:");
        lblTotalLbl.setFont(UITheme.bold());
        lblTotalLbl.setForeground(UITheme.PURPLE_FG);
        JLabel lblTotalVal = new JLabel(COP.format(sale.getTotal()));
        lblTotalVal.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTotalVal.setForeground(UITheme.PURPLE);
        totalBox.add(lblTotalLbl);
        totalBox.add(lblTotalVal);

        JButton btnClose = UITheme.btnPurple("Cerrar", ImageUtil.getIcon("ic_cancel.png", 14, 14));
        btnClose.setPreferredSize(new Dimension(110, 36));
        btnClose.addActionListener(e -> dispose());

        footer.add(totalBox, BorderLayout.WEST);
        footer.add(btnClose, BorderLayout.EAST);
        root.add(footer, BorderLayout.SOUTH);

        // Compose layout
        JPanel mainCenter = new JPanel(new BorderLayout(0, 8));
        mainCenter.setBackground(UITheme.CARD_BG);
        mainCenter.add(infoBar,   BorderLayout.NORTH);
        mainCenter.add(tableWrap, BorderLayout.CENTER);
        root.add(mainCenter, BorderLayout.CENTER);

        setContentPane(root);
    }

    private JPanel infoChip(String label, String value, ImageIcon icon,
                             Color bg, Color fg) {
        JPanel chip = new JPanel(new BorderLayout(6, 0)) {
            @Override protected void paintComponent(Graphics g) {
                g.setColor(bg);
                g.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        chip.setBorder(new EmptyBorder(12, 16, 12, 16));

        JPanel left = new JPanel();
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.setOpaque(false);

        JLabel lbl = new JLabel(label);
        lbl.setFont(UITheme.small());
        lbl.setForeground(fg);

        JLabel val = new JLabel(value);
        val.setFont(UITheme.bold());
        val.setForeground(fg.darker());

        left.add(lbl);
        left.add(Box.createVerticalStrut(2));
        left.add(val);

        chip.add(left, BorderLayout.CENTER);
        if (icon != null) chip.add(new JLabel(icon), BorderLayout.WEST);
        return chip;
    }
}
