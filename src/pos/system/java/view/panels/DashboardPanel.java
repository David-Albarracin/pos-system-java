package pos.system.java.view.panels;

import pos.system.java.dao.ProductDAO;
import pos.system.java.dao.SaleDAO;
import pos.system.java.util.ImageUtil;
import pos.system.java.util.UITheme;
import pos.system.java.view.MainFrame;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.text.NumberFormat;
import java.util.Locale;

public class DashboardPanel extends JPanel {

    private static final NumberFormat COP = NumberFormat.getCurrencyInstance(new Locale("es", "CO"));

    private final MainFrame mainFrame;

    private JLabel lblProducts;
    private JLabel lblLowStock;
    private JLabel lblSalesToday;
    private JLabel lblRevenue;

    public DashboardPanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        setBackground(UITheme.PAGE_BG);
        setLayout(new BorderLayout());
        initComponents();
    }

    private void initComponents() {
        add(UITheme.pageTitleBar("Dashboard", "Resumen general del sistema"), BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(0, 24));
        body.setOpaque(false);
        body.setBorder(new EmptyBorder(24, 24, 24, 24));

        // Stat cards
        body.add(buildStatsRow(), BorderLayout.NORTH);

        // Lower: quick actions + footer info
        JPanel lower = new JPanel(new BorderLayout(0, 16));
        lower.setOpaque(false);
        lower.add(buildQuickActions(), BorderLayout.NORTH);
        lower.add(buildFooter(),       BorderLayout.SOUTH);
        body.add(lower, BorderLayout.CENTER);

        add(body, BorderLayout.CENTER);
        refresh();
    }

    // ── Stat cards ────────────────────────────────────────────────────────────

    private JPanel buildStatsRow() {
        JPanel row = new JPanel(new GridLayout(1, 4, 16, 0));
        row.setOpaque(false);
        row.setPreferredSize(new Dimension(0, 140));

        lblProducts  = new JLabel("0");
        lblLowStock  = new JLabel("0");
        lblSalesToday = new JLabel("0");
        lblRevenue   = new JLabel("$0");

        row.add(statCard("Total Productos",   lblProducts,
                UITheme.PRIMARY,    UITheme.PRIMARY_BG,  "ic_products.png",
                "productos en catálogo"));
        row.add(statCard("Stock Bajo (≤ 5)",  lblLowStock,
                UITheme.WARNING,    UITheme.WARNING_BG,  "ic_inventory.png",
                "productos con bajo stock"));
        row.add(statCard("Ventas de Hoy",     lblSalesToday,
                UITheme.SUCCESS,    UITheme.SUCCESS_BG,  "ic_compose.png",
                "ventas registradas hoy"));
        row.add(statCard("Ingresos de Hoy",   lblRevenue,
                UITheme.PURPLE,     UITheme.PURPLE_BG,   "ic_save.png",
                "ingresos generados hoy"));
        return row;
    }

    private JPanel statCard(String title, JLabel valueLabel,
                             Color accent, Color bg, String iconFile, String sub) {
        JPanel outer = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                // Shadow
                for (int i = 4; i >= 1; i--) {
                    g2.setColor(new Color(0, 0, 0, 4 * i));
                    g2.fillRoundRect(i, i + 1, getWidth() - i * 2, getHeight() - i * 2, 14, 14);
                }
                // Card body
                g2.setColor(UITheme.CARD_BG);
                g2.fillRoundRect(0, 0, getWidth() - 5, getHeight() - 5, 14, 14);
                // Left accent bar
                g2.setColor(accent);
                g2.fillRoundRect(0, 0, 6, getHeight() - 5, 6, 6);
                // Border
                g2.setColor(UITheme.BORDER);
                g2.drawRoundRect(0, 0, getWidth() - 5, getHeight() - 5, 14, 14);
                g2.dispose();
            }
            @Override public boolean isOpaque() { return false; }
        };
        outer.setOpaque(false);
        outer.setBorder(new EmptyBorder(16, 20, 16, 16));

        // Icon circle on the right
        JPanel iconCircle = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(bg);
                g2.fillOval(0, 0, getWidth() - 1, getHeight() - 1);
                g2.dispose();
                super.paintComponent(g);
            }
            @Override public boolean isOpaque() { return false; }
        };
        iconCircle.setPreferredSize(new Dimension(48, 48));
        iconCircle.setLayout(new GridBagLayout());
        iconCircle.setOpaque(false);
        ImageIcon ic = ImageUtil.getIcon(iconFile, 24, 24);
        if (ic != null) iconCircle.add(new JLabel(ic));

        // Text area
        JPanel textArea = new JPanel();
        textArea.setLayout(new BoxLayout(textArea, BoxLayout.Y_AXIS));
        textArea.setOpaque(false);

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(UITheme.small());
        lblTitle.setForeground(UITheme.TXT_MUTED);

        valueLabel.setFont(UITheme.num());
        valueLabel.setForeground(accent);

        JLabel lblSub = new JLabel(sub);
        lblSub.setFont(UITheme.small());
        lblSub.setForeground(UITheme.TXT_MUTED);

        textArea.add(lblTitle);
        textArea.add(Box.createVerticalStrut(4));
        textArea.add(valueLabel);
        textArea.add(Box.createVerticalStrut(2));
        textArea.add(lblSub);

        outer.add(textArea,   BorderLayout.CENTER);
        outer.add(iconCircle, BorderLayout.EAST);
        return outer;
    }

    // ── Acciones rápidas ──────────────────────────────────────────────────────

    private JPanel buildQuickActions() {
        JPanel card = UITheme.card();
        card.setLayout(new BorderLayout(0, 16));
        card.setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel("Acciones Rápidas");
        title.setFont(UITheme.h2());
        title.setForeground(UITheme.TXT_H);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        btns.setOpaque(false);

        JButton bSale = UITheme.btnSuccess("Nueva Venta",     ImageUtil.getIcon("ic_compose.png", 16, 16));
        JButton bProd = UITheme.btnPrimary("Ver Productos",   ImageUtil.getIcon("ic_products.png", 16, 16));
        JButton bHist = UITheme.btnPurple ("Ver Historial",   ImageUtil.getIcon("ic_history.png", 16, 16));

        bSale.setPreferredSize(new Dimension(160, 38));
        bProd.setPreferredSize(new Dimension(160, 38));
        bHist.setPreferredSize(new Dimension(160, 38));

        bSale.addActionListener(e -> mainFrame.showPanel("sales"));
        bProd.addActionListener(e -> mainFrame.showPanel("products"));
        bHist.addActionListener(e -> mainFrame.showPanel("history"));

        btns.add(bSale);
        btns.add(bProd);
        btns.add(bHist);

        card.add(title, BorderLayout.NORTH);
        card.add(btns,  BorderLayout.CENTER);
        return card;
    }

    // ── Footer informativo ────────────────────────────────────────────────────

    private JPanel buildFooter() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        panel.setOpaque(false);
        JLabel lbl = new JLabel(
                "Sistema POS  ·  Programación Orientada a Objetos  ·  UTS Bucaramanga  ·  Grupo E194  ·  2026");
        lbl.setFont(UITheme.small());
        lbl.setForeground(new Color(148, 163, 184));
        panel.add(lbl);
        return panel;
    }

    // ── Refresh ───────────────────────────────────────────────────────────────

    public void refresh() {
        lblProducts.setText(String.valueOf(ProductDAO.countTotal()));
        lblLowStock.setText(String.valueOf(ProductDAO.countLowStock(5)));
        lblSalesToday.setText(String.valueOf(SaleDAO.getTodaySalesCount()));
        lblRevenue.setText(COP.format(SaleDAO.getTodayRevenue()));
    }
}
