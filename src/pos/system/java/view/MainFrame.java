package pos.system.java.view;

import pos.system.java.util.ImageUtil;
import pos.system.java.view.panels.*;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

public class MainFrame extends JFrame {

    // Color palette
    private static final Color SIDEBAR_BG      = new Color(26, 35, 126);
    private static final Color SIDEBAR_HOVER    = new Color(40, 53, 147);
    private static final Color SIDEBAR_SELECTED = new Color(57, 73, 171);
    private static final Color SIDEBAR_ACCENT   = new Color(0, 188, 212);
    private static final Color HEADER_BG        = new Color(21, 101, 192);
    private static final Color HEADER_TEXT      = Color.WHITE;
    private static final Color HEADER_SUB       = new Color(187, 222, 251);

    private CardLayout cardLayout;
    private JPanel contentPanel;

    private DashboardPanel dashboardPanel;
    private ProductPanel productPanel;
    private SalePanel salePanel;
    private HistoryPanel historyPanel;

    private final Map<String, NavButton> navButtons = new HashMap<>();
    private String currentPanel = "dashboard";

    public MainFrame() {
        setTitle("Sistema POS — UTS Grupo E194");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1280, 780);
        setMinimumSize(new Dimension(960, 620));
        setLocationRelativeTo(null);
        initComponents();
    }

    private void initComponents() {
        setLayout(new BorderLayout());
        add(buildHeader(), BorderLayout.NORTH);
        add(buildSidebar(), BorderLayout.WEST);
        add(buildContent(), BorderLayout.CENTER);
        showPanel("dashboard");
    }

    // ── Header ────────────────────────────────────────────────────────────────

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(HEADER_BG);
        header.setPreferredSize(new Dimension(0, 62));
        header.setBorder(new EmptyBorder(0, 20, 0, 20));

        // Left: title + subtitle
        JLabel lblTitle = new JLabel("Sistema POS");
        lblTitle.setForeground(HEADER_TEXT);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));

        JLabel lblSub = new JLabel("Unidades Tecnológicas de Santander  •  Grupo E194");
        lblSub.setForeground(HEADER_SUB);
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        JPanel leftPanel = new JPanel();
        leftPanel.setLayout(new BoxLayout(leftPanel, BoxLayout.Y_AXIS));
        leftPanel.setOpaque(false);
        leftPanel.add(Box.createVerticalGlue());
        leftPanel.add(lblTitle);
        leftPanel.add(lblSub);
        leftPanel.add(Box.createVerticalGlue());

        // Right: clock
        JLabel lblClock = new JLabel();
        lblClock.setForeground(HEADER_TEXT);
        lblClock.setFont(new Font("Segoe UI Semibold", Font.PLAIN, 14));
        updateClock(lblClock);
        new Timer(1000, e -> updateClock(lblClock)).start();

        header.add(leftPanel, BorderLayout.WEST);
        header.add(lblClock, BorderLayout.EAST);
        return header;
    }

    private void updateClock(JLabel lbl) {
        lbl.setText(LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("dd/MM/yyyy   HH:mm:ss")));
    }

    // ── Sidebar ───────────────────────────────────────────────────────────────

    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(SIDEBAR_BG);
        sidebar.setPreferredSize(new Dimension(230, 0));

        // Logo area
        JPanel logoArea = new JPanel();
        logoArea.setOpaque(false);
        logoArea.setBorder(new EmptyBorder(20, 0, 16, 0));
        JLabel logoLabel = new JLabel("◉  POS Manager");
        logoLabel.setForeground(new Color(179, 229, 252));
        logoLabel.setFont(new Font("Segoe UI", Font.BOLD, 15));
        logoArea.add(logoLabel);
        sidebar.add(logoArea);

        // Separator
        JPanel sep = new JPanel();
        sep.setMaximumSize(new Dimension(210, 1));
        sep.setBackground(new Color(57, 73, 171));
        sidebar.add(sep);
        sidebar.add(Box.createVerticalStrut(12));

        // Section label
        sidebar.add(sectionLabel("MENÚ PRINCIPAL"));

        // Nav buttons
        addNavButton(sidebar, "dashboard", "Dashboard",      "dashboard.png");
        addNavButton(sidebar, "products",  "Productos",      "list.png");
        addNavButton(sidebar, "sales",     "Nueva Venta",    "nuevo.png");
        addNavButton(sidebar, "history",   "Historial",      "search.png");

        sidebar.add(Box.createVerticalGlue());

        // Bottom info
        sidebar.add(sectionLabel("INFORMACIÓN"));
        JLabel ver = new JLabel("  v1.0  —  POO 2026");
        ver.setForeground(new Color(121, 134, 203));
        ver.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        ver.setAlignmentX(Component.LEFT_ALIGNMENT);
        ver.setBorder(new EmptyBorder(4, 18, 20, 0));
        sidebar.add(ver);

        return sidebar;
    }

    private JLabel sectionLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setForeground(new Color(92, 107, 192));
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 10));
        lbl.setBorder(new EmptyBorder(8, 18, 4, 0));
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        return lbl;
    }

    private void addNavButton(JPanel sidebar, String key, String text, String iconFile) {
        NavButton btn = new NavButton(text, ImageUtil.getIcon(iconFile, 18, 18), key);
        btn.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) { showPanel(key); }
        });
        navButtons.put(key, btn);
        sidebar.add(btn);
        sidebar.add(Box.createVerticalStrut(2));
    }

    // ── Content ───────────────────────────────────────────────────────────────

    private JPanel buildContent() {
        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setBackground(new Color(245, 247, 250));

        dashboardPanel = new DashboardPanel(this);
        productPanel   = new ProductPanel(this);
        salePanel      = new SalePanel(this);
        historyPanel   = new HistoryPanel(this);

        contentPanel.add(dashboardPanel, "dashboard");
        contentPanel.add(productPanel,   "products");
        contentPanel.add(salePanel,      "sales");
        contentPanel.add(historyPanel,   "history");

        return contentPanel;
    }

    // ── Navigation ────────────────────────────────────────────────────────────

    public void showPanel(String key) {
        // Update nav button states
        navButtons.values().forEach(b -> b.setSelected(false));
        if (navButtons.containsKey(key)) navButtons.get(key).setSelected(true);

        currentPanel = key;
        cardLayout.show(contentPanel, key);

        // Refresh data for panel
        switch (key) {
            case "dashboard": dashboardPanel.refresh(); break;
            case "products":  productPanel.refresh();   break;
            case "history":   historyPanel.refresh();   break;
        }
    }

    // ── NavButton inner class ─────────────────────────────────────────────────

    class NavButton extends JPanel {
        private boolean selected = false;
        private final String key;
        private final JLabel iconLabel;
        private final JLabel textLabel;

        NavButton(String text, ImageIcon icon, String key) {
            this.key = key;
            setLayout(new BorderLayout(10, 0));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
            setPreferredSize(new Dimension(230, 46));
            setBackground(SIDEBAR_BG);
            setBorder(new EmptyBorder(0, 18, 0, 18));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setOpaque(true);

            // Accent strip (left edge)
            JPanel strip = new JPanel();
            strip.setPreferredSize(new Dimension(4, 0));
            strip.setBackground(SIDEBAR_BG);
            add(strip, BorderLayout.WEST);

            iconLabel = new JLabel(icon);
            iconLabel.setPreferredSize(new Dimension(22, 22));

            textLabel = new JLabel(text);
            textLabel.setForeground(new Color(187, 222, 251));
            textLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));

            JPanel inner = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
            inner.setOpaque(false);
            inner.add(iconLabel);
            inner.add(textLabel);
            add(inner, BorderLayout.CENTER);

            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) {
                    if (!selected) setBackground(SIDEBAR_HOVER);
                    repaint();
                }
                @Override public void mouseExited(MouseEvent e) {
                    if (!selected) setBackground(SIDEBAR_BG);
                    repaint();
                }
            });
        }

        public void setSelected(boolean sel) {
            this.selected = sel;
            setBackground(sel ? SIDEBAR_SELECTED : SIDEBAR_BG);
            textLabel.setForeground(sel ? Color.WHITE : new Color(187, 222, 251));
            textLabel.setFont(new Font("Segoe UI", sel ? Font.BOLD : Font.PLAIN, 14));
            // Color accent strip
            Component strip = getComponent(0);
            ((JPanel) strip).setBackground(sel ? SIDEBAR_ACCENT : SIDEBAR_SELECTED);
            repaint();
        }
    }
}
