package pos.system.java.view;

import pos.system.java.util.ImageUtil;
import pos.system.java.util.Session;
import pos.system.java.util.UITheme;
import pos.system.java.view.panels.*;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class MainFrame extends JFrame {

    private CardLayout cardLayout;
    private JPanel     contentPanel;

    private DashboardPanel dashboardPanel;
    private MesasPanel     mesasPanel;
    private ProductPanel   productPanel;
    private SalePanel      salePanel;
    private HistoryPanel   historyPanel;
    private CajaPanel      cajaPanel;

    private final Map<String, NavItem> navItems = new LinkedHashMap<>();
    /** key → nombre visible en breadcrumb. Construido una vez. */
    private final Map<String, String> panelNames = new HashMap<>();
    private JLabel lblCurrentPanel;
    private javax.swing.Timer clockTimer;

    public MainFrame() {
        setTitle("Bar POS — UTS Grupo E194  ·  " + Session.displayName());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1380, 820);
        setMinimumSize(new Dimension(1100, 680));
        setLocationRelativeTo(null);
        panelNames.put("dashboard", "Dashboard");
        panelNames.put("mesas",     "Mesas");
        panelNames.put("products",  "Productos");
        panelNames.put("sales",     "Mostrador");
        panelNames.put("history",   "Historial");
        panelNames.put("caja",      "Caja");
        initComponents();
        addWindowListener(new WindowAdapter() {
            @Override public void windowClosed(WindowEvent e) {
                if (clockTimer != null) clockTimer.stop();
            }
        });
    }

    private void initComponents() {
        setLayout(new BorderLayout());
        add(buildHeader(),  BorderLayout.NORTH);
        add(buildSidebar(), BorderLayout.WEST);
        add(buildContent(), BorderLayout.CENTER);
        showPanel("dashboard");
    }

    // ── Header ────────────────────────────────────────────────────────────────

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(UITheme.SIDEBAR_BG);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(UITheme.WARNING);
                g2.fillRect(0, getHeight() - 3, getWidth(), 3);
                g2.dispose();
            }
        };
        header.setOpaque(false);
        header.setPreferredSize(new Dimension(0, 64));
        header.setBorder(new EmptyBorder(0, 16, 3, 20));

        // Izquierda: nombre app
        JPanel left = new JPanel(new BorderLayout());
        left.setOpaque(false);
        left.setPreferredSize(new Dimension(240, 0));
        JLabel appName = new JLabel("  🍺  Bar POS Manager");
        appName.setForeground(Color.WHITE);
        appName.setFont(new Font("Segoe UI", Font.BOLD, 16));
        left.add(appName, BorderLayout.CENTER);

        // Centro: breadcrumb
        lblCurrentPanel = new JLabel("Dashboard");
        lblCurrentPanel.setForeground(new Color(148, 163, 184));
        lblCurrentPanel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        JPanel center = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        center.setOpaque(false);
        JLabel sep = new JLabel("›");
        sep.setForeground(new Color(71, 85, 105));
        sep.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        JLabel homeLink = new JLabel("Bar POS");
        homeLink.setForeground(new Color(100, 116, 139));
        homeLink.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        center.add(homeLink);
        center.add(sep);
        center.add(lblCurrentPanel);

        // Derecha: reloj + usuario + logout
        JLabel clock = new JLabel();
        clock.setForeground(new Color(148, 163, 184));
        clock.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        updateClock(clock);
        clockTimer = new javax.swing.Timer(1000, e -> updateClock(clock));
        clockTimer.start();

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 0));
        right.setOpaque(false);
        right.add(clock);
        right.add(buildSeparator());
        right.add(buildUserPill());
        right.add(buildLogoutButton());

        header.add(left,   BorderLayout.WEST);
        header.add(center, BorderLayout.CENTER);
        header.add(right,  BorderLayout.EAST);
        return header;
    }

    private JComponent buildSeparator() {
        JPanel sep = new JPanel();
        sep.setOpaque(false);
        sep.setPreferredSize(new Dimension(1, 28));
        sep.setBackground(new Color(51, 65, 85));
        sep.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, new Color(51, 65, 85)));
        return sep;
    }

    private JComponent buildUserPill() {
        String initial = Session.displayName().substring(0, 1).toUpperCase();
        JPanel pill = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        pill.setOpaque(false);

        JLabel avatar = new JLabel(initial, SwingConstants.CENTER) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(UITheme.PRIMARY);
                g2.fillOval(0, 0, getWidth() - 1, getHeight() - 1);
                g2.dispose();
                super.paintComponent(g);
            }
            @Override public boolean isOpaque() { return false; }
        };
        avatar.setPreferredSize(new Dimension(30, 30));
        avatar.setForeground(Color.WHITE);
        avatar.setFont(new Font("Segoe UI", Font.BOLD, 13));

        JPanel txt = new JPanel();
        txt.setOpaque(false);
        txt.setLayout(new BoxLayout(txt, BoxLayout.Y_AXIS));
        JLabel name = new JLabel(Session.displayName());
        name.setForeground(Color.WHITE);
        name.setFont(new Font("Segoe UI", Font.BOLD, 12));
        JLabel role = new JLabel(Session.roleLabel());
        role.setForeground(new Color(148, 163, 184));
        role.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        txt.add(name);
        txt.add(role);

        pill.add(avatar);
        pill.add(txt);
        return pill;
    }

    private JComponent buildLogoutButton() {
        JButton btn = new JButton("Salir", ImageUtil.getIcon("ic_exit.png", 14, 14)) {
            boolean ov = false;
            { addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { ov = true;  repaint(); }
                @Override public void mouseExited (MouseEvent e) { ov = false; repaint(); }
            }); }
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(ov ? UITheme.DANGER : new Color(51, 65, 85));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.dispose();
                super.paintComponent(g);
            }
            @Override public boolean isOpaque() { return false; }
        };
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(6, 12, 6, 12));
        btn.setIconTextGap(6);
        btn.addActionListener(e -> doLogout());
        return btn;
    }

    private void doLogout() {
        int r = JOptionPane.showConfirmDialog(this,
                "¿Cerrar sesión de " + Session.displayName() + "?",
                "Cerrar sesión", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (r != JOptionPane.YES_OPTION) return;
        Session.clear();
        if (clockTimer != null) clockTimer.stop();
        // No salir de la app: volver al login
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        dispose();
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }

    private void updateClock(JLabel lbl) {
        lbl.setText(LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("dd/MM/yyyy  |  HH:mm:ss")));
    }

    // ── Sidebar ───────────────────────────────────────────────────────────────

    private JPanel buildSidebar() {
        JPanel sb = new JPanel();
        sb.setLayout(new BoxLayout(sb, BoxLayout.Y_AXIS));
        sb.setBackground(UITheme.SIDEBAR_BG);
        sb.setPreferredSize(new Dimension(240, 0));

        sb.add(Box.createVerticalStrut(8));

        sb.add(sectionLabel("BAR"));
        addNavItem(sb, "mesas",     "Mesas",       "ic_dashboard.png");
        addNavItem(sb, "caja",      "Caja",        "ic_save.png");
        addNavItem(sb, "sales",     "Mostrador",   "ic_compose.png");

        sb.add(Box.createVerticalStrut(8));

        sb.add(sectionLabel("INVENTARIO"));
        addNavItem(sb, "products",  "Productos",   "ic_products.png");
        addNavItem(sb, "dashboard", "Dashboard",   "ic_inventory.png");
        addNavItem(sb, "history",   "Historial",   "ic_history.png");

        sb.add(Box.createVerticalStrut(12));

        sb.add(sectionLabel("INFO"));
        addInfoItem(sb, "Bar POS v1.0",      "ic_info.png");
        addInfoItem(sb, "Grupo E194 — UTS",  "ic_help.png");

        sb.add(Box.createVerticalGlue());

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 10));
        footer.setOpaque(false);
        footer.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        JLabel ver = new JLabel("POO 2026  •  v2.0.0");
        ver.setFont(UITheme.small());
        ver.setForeground(new Color(71, 85, 105));
        footer.add(ver);
        sb.add(footer);
        return sb;
    }

    private JLabel sectionLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", Font.BOLD, 10));
        l.setForeground(new Color(71, 85, 105));
        l.setBorder(new EmptyBorder(10, 20, 4, 0));
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        l.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        return l;
    }

    private void addNavItem(JPanel sb, String key, String label, String iconFile) {
        NavItem item = new NavItem(label, ImageUtil.getIcon(iconFile, 18, 18), key);
        MouseAdapter click = new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) { showPanel(key); }
        };
        UITheme.addRecursiveMouseListener(item, click);
        navItems.put(key, item);
        sb.add(item);
    }

    private void addInfoItem(JPanel sb, String text, String iconFile) {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 4));
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        ImageIcon ic = ImageUtil.getIcon(iconFile, 14, 14);
        if (ic != null) row.add(new JLabel(ic));
        JLabel lbl = new JLabel(text);
        lbl.setFont(UITheme.small());
        lbl.setForeground(new Color(71, 85, 105));
        row.add(lbl);
        sb.add(row);
    }

    // ── Content ───────────────────────────────────────────────────────────────

    private JPanel buildContent() {
        cardLayout   = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setBackground(UITheme.PAGE_BG);

        dashboardPanel = new DashboardPanel(this);
        mesasPanel     = new MesasPanel(this);
        productPanel   = new ProductPanel(this);
        salePanel      = new SalePanel(this);
        historyPanel   = new HistoryPanel(this);
        cajaPanel      = new CajaPanel(this);

        contentPanel.add(dashboardPanel, "dashboard");
        contentPanel.add(mesasPanel,     "mesas");
        contentPanel.add(productPanel,   "products");
        contentPanel.add(salePanel,      "sales");
        contentPanel.add(historyPanel,   "history");
        contentPanel.add(cajaPanel,      "caja");
        return contentPanel;
    }

    // ── Navegación ────────────────────────────────────────────────────────────

    public void showPanel(String key) {
        navItems.values().forEach(n -> n.setActive(false));
        NavItem item = navItems.get(key);
        if (item != null) item.setActive(true);
        cardLayout.show(contentPanel, key);

        String name = panelNames.get(key);
        if (name != null) lblCurrentPanel.setText(name);

        switch (key) {
            case "dashboard" -> dashboardPanel.refresh();
            case "mesas"     -> mesasPanel.refresh();
            case "products"  -> productPanel.refresh();
            case "sales"     -> salePanel.refresh();  // resetea a modo MOSTRADOR
            case "history"   -> historyPanel.refresh();
            case "caja"      -> cajaPanel.refresh();
        }
    }

    /**
     * Abre el panel Mostrador en modo MESA para gestionar el pedido de la mesa dada.
     * No llama salePanel.refresh() para no resetear el modo mesa que se va a configurar.
     */
    public void openSaleForMesa(pos.system.java.model.Mesa mesa) {
        navItems.values().forEach(n -> n.setActive(false));
        if (navItems.containsKey("sales")) navItems.get("sales").setActive(true);
        cardLayout.show(contentPanel, "sales");
        lblCurrentPanel.setText("Mostrador  ›  Mesa " + mesa.getNumber());
        salePanel.openForMesa(mesa);
    }

    // ── NavItem ───────────────────────────────────────────────────────────────

    class NavItem extends JPanel {
        private boolean active  = false;
        private final JLabel iconLbl;
        private final JLabel textLbl;
        private final JPanel accentBar;

        NavItem(String text, ImageIcon icon, String key) {
            setLayout(new BorderLayout(0, 0));
            setOpaque(false);
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
            setPreferredSize(new Dimension(240, 48));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

            accentBar = new JPanel();
            accentBar.setPreferredSize(new Dimension(4, 0));
            accentBar.setBackground(UITheme.SIDEBAR_BG);
            add(accentBar, BorderLayout.WEST);

            JPanel inner = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
            inner.setOpaque(false);
            inner.setBorder(new EmptyBorder(0, 10, 0, 0));

            iconLbl = new JLabel(icon);
            iconLbl.setPreferredSize(new Dimension(20, 20));

            textLbl = new JLabel(text);
            textLbl.setForeground(UITheme.SIDEBAR_TXT);
            textLbl.setFont(UITheme.body());

            inner.add(iconLbl);
            inner.add(textLbl);
            add(inner, BorderLayout.CENTER);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setColor(active ? UITheme.SIDEBAR_ACTIVE : UITheme.SIDEBAR_BG);
            g2.fillRect(0, 0, getWidth(), getHeight());
            g2.dispose();
            super.paintComponent(g);
        }

        public void setActive(boolean a) {
            this.active = a;
            textLbl.setForeground(a ? Color.WHITE : UITheme.SIDEBAR_TXT);
            textLbl.setFont(a ? UITheme.bold() : UITheme.body());
            accentBar.setBackground(a ? UITheme.WARNING : UITheme.SIDEBAR_BG);
            repaint();
        }
    }
}
