package pos.system.java.view.panels;

import pos.system.java.dao.ProductDAO;
import pos.system.java.dao.SaleDAO;
import pos.system.java.view.MainFrame;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.text.NumberFormat;
import java.util.Locale;

public class DashboardPanel extends JPanel {

    private static final NumberFormat COP = NumberFormat.getCurrencyInstance(new Locale("es", "CO"));

    private final MainFrame mainFrame;
    private JLabel lblTotalProducts;
    private JLabel lblLowStock;
    private JLabel lblTodaySales;
    private JLabel lblTodayRevenue;

    public DashboardPanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        setBackground(new Color(245, 247, 250));
        setLayout(new BorderLayout());
        initComponents();
    }

    private void initComponents() {
        // Page title
        JPanel titleBar = createTitleBar();
        add(titleBar, BorderLayout.NORTH);

        // Main content
        JPanel content = new JPanel(new BorderLayout());
        content.setOpaque(false);
        content.setBorder(new EmptyBorder(24, 24, 24, 24));

        // Stats cards row
        JPanel cardsPanel = new JPanel(new GridLayout(1, 4, 16, 0));
        cardsPanel.setOpaque(false);

        lblTotalProducts = new JLabel("0");
        lblLowStock      = new JLabel("0");
        lblTodaySales    = new JLabel("0");
        lblTodayRevenue  = new JLabel("$0");

        cardsPanel.add(createStatCard("Total Productos",  lblTotalProducts,
                new Color(21, 101, 192), new Color(227, 242, 253), "list.png"));
        cardsPanel.add(createStatCard("Stock Bajo (≤5)",  lblLowStock,
                new Color(183, 28, 28),  new Color(255, 235, 238), "info.png"));
        cardsPanel.add(createStatCard("Ventas de Hoy",    lblTodaySales,
                new Color(27, 94, 32),   new Color(232, 245, 233), "nuevo.png"));
        cardsPanel.add(createStatCard("Ingresos de Hoy",  lblTodayRevenue,
                new Color(74, 20, 140),  new Color(243, 229, 245), "update.png"));

        content.add(cardsPanel, BorderLayout.NORTH);

        // Quick actions
        JPanel actionsPanel = new JPanel(new BorderLayout());
        actionsPanel.setOpaque(false);
        actionsPanel.setBorder(new EmptyBorder(24, 0, 0, 0));

        JLabel lblActions = new JLabel("Acciones Rápidas");
        lblActions.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblActions.setForeground(new Color(55, 71, 79));
        lblActions.setBorder(new EmptyBorder(0, 0, 12, 0));
        actionsPanel.add(lblActions, BorderLayout.NORTH);

        JPanel actionButtons = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        actionButtons.setOpaque(false);

        JButton btnNewSale    = createActionButton("Nueva Venta",     new Color(46, 125, 50),  "nuevo.png");
        JButton btnProducts   = createActionButton("Gestionar Prod.", new Color(21, 101, 192), "list.png");
        JButton btnHistory    = createActionButton("Ver Historial",   new Color(81, 45, 168),  "search.png");

        btnNewSale.addActionListener(e  -> mainFrame.showPanel("sales"));
        btnProducts.addActionListener(e -> mainFrame.showPanel("products"));
        btnHistory.addActionListener(e  -> mainFrame.showPanel("history"));

        actionButtons.add(btnNewSale);
        actionButtons.add(btnProducts);
        actionButtons.add(btnHistory);
        actionsPanel.add(actionButtons, BorderLayout.CENTER);

        content.add(actionsPanel, BorderLayout.CENTER);

        // Info footer
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.LEFT));
        footer.setOpaque(false);
        JLabel lblFooter = new JLabel(
                "Sistema POS  —  Programación Orientada a Objetos  —  UTS  —  Grupo E194");
        lblFooter.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        lblFooter.setForeground(new Color(158, 158, 158));
        footer.add(lblFooter);
        content.add(footer, BorderLayout.SOUTH);

        add(content, BorderLayout.CENTER);
        refresh();
    }

    private JPanel createTitleBar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 14));
        bar.setBackground(Color.WHITE);
        bar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(224, 224, 224)));
        JLabel lbl = new JLabel("Dashboard");
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lbl.setForeground(new Color(33, 33, 33));
        bar.add(lbl);
        return bar;
    }

    private JPanel createStatCard(String title, JLabel valueLabel,
                                  Color iconColor, Color bgColor, String iconFile) {
        JPanel card = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
                g2.setColor(new Color(0, 0, 0, 18));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
                g2.dispose();
            }
        };
        card.setLayout(new BorderLayout());
        card.setOpaque(false);
        card.setBorder(new EmptyBorder(20, 20, 20, 20));
        card.setPreferredSize(new Dimension(0, 140));

        // Color accent strip on left
        JPanel strip = new JPanel();
        strip.setBackground(iconColor);
        strip.setPreferredSize(new Dimension(5, 0));
        card.add(strip, BorderLayout.WEST);

        JPanel inner = new JPanel(new BorderLayout(0, 8));
        inner.setOpaque(false);
        inner.setBorder(new EmptyBorder(0, 12, 0, 0));

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblTitle.setForeground(new Color(120, 144, 156));

        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 32));
        valueLabel.setForeground(iconColor);

        inner.add(lblTitle, BorderLayout.NORTH);
        inner.add(valueLabel, BorderLayout.CENTER);
        card.add(inner, BorderLayout.CENTER);

        return card;
    }

    private JButton createActionButton(String text, Color color, String iconFile) {
        JButton btn = new JButton(text, ImageUtil.getIcon(iconFile, 18, 18));
        btn.setBackground(color);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(175, 42));
        btn.setIconTextGap(8);
        return btn;
    }

    private ImageIcon getIcon(String file, int w, int h) {
        return pos.system.java.util.ImageUtil.getIcon(file, w, h);
    }

    public void refresh() {
        lblTotalProducts.setText(String.valueOf(ProductDAO.countTotal()));
        lblLowStock.setText(String.valueOf(ProductDAO.countLowStock(5)));
        lblTodaySales.setText(String.valueOf(SaleDAO.getTodaySalesCount()));
        lblTodayRevenue.setText(COP.format(SaleDAO.getTodayRevenue()));
    }

    // Inner helper to avoid full qualification
    private static class ImageUtil {
        static ImageIcon getIcon(String file, int w, int h) {
            return pos.system.java.util.ImageUtil.getIcon(file, w, h);
        }
    }
}
