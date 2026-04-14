package pos.system.java.view;

import pos.system.java.util.ImageUtil;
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
    private JLabel lblCurrentPanel;

    public MainFrame() {
        setTitle("Bar POS — UTS Grupo E194");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1380, 820);
        setMinimumSize(new Dimension(1100, 680));
        setLocationRelativeTo(null);
        initComponents();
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

        // Derecha: reloj
        JLabel clock = new JLabel();
        clock.setForeground(new Color(148, 163, 184));
        clock.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        updateClock(clock);
        new javax.swing.Timer(1000, e -> updateClock(clock)).start();
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        right.setOpaque(false);
        right.add(clock);

        header.add(left,   BorderLayout.WEST);
        header.add(center, BorderLayout.CENTER);
        header.add(right,  BorderLayout.EAST);
        return header;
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
        item.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) { showPanel(key); }
        });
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
        if (navItems.containsKey(key)) navItems.get(key).setActive(true);
        cardLayout.show(contentPanel, key);

        String[] keys  = {"dashboard","mesas","products","sales","history","caja"};
        String[] names = {"Dashboard","Mesas","Productos","Mostrador","Historial","Caja"};
        for (int i = 0; i < keys.length; i++) {
            if (keys[i].equals(key)) { lblCurrentPanel.setText(names[i]); break; }
        }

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
        private boolean hovered = false;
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

            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { hovered = true;  repaint(); }
                @Override public void mouseExited (MouseEvent e) { hovered = false; repaint(); }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            if (active) {
                g2.setColor(UITheme.SIDEBAR_ACTIVE);
            } else if (hovered) {
                g2.setColor(UITheme.SIDEBAR_HOVER);
            } else {
                g2.setColor(UITheme.SIDEBAR_BG);
            }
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
