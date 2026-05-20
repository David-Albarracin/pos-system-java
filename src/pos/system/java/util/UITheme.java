package pos.system.java.util;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;

/**
 * Tema visual centralizado del sistema POS.
 * Contiene paleta de colores, tipografía y fábricas de componentes.
 */
public final class UITheme {

    private UITheme() {}

    // ── Paleta — Sidebar ──────────────────────────────────────────────────────
    public static final Color SIDEBAR_BG     = new Color(15, 23, 42);
    public static final Color SIDEBAR_HOVER  = new Color(30, 41, 59);
    public static final Color SIDEBAR_ACTIVE = new Color(37, 99, 235);
    public static final Color SIDEBAR_TXT    = new Color(148, 163, 184);

    // ── Paleta — Página ───────────────────────────────────────────────────────
    public static final Color PAGE_BG   = new Color(248, 250, 252);
    public static final Color CARD_BG   = Color.WHITE;
    public static final Color BORDER    = new Color(226, 232, 240);
    public static final Color DIVIDER   = new Color(241, 245, 249);
    public static final Color ROW_ALT   = new Color(248, 250, 252);

    // ── Paleta — Texto ────────────────────────────────────────────────────────
    public static final Color TXT_H     = new Color(15, 23, 42);
    public static final Color TXT_BODY  = new Color(51, 65, 85);
    public static final Color TXT_MUTED = new Color(100, 116, 139);

    // ── Paleta — Semántica ────────────────────────────────────────────────────
    public static final Color PRIMARY    = new Color(37, 99, 235);
    public static final Color PRIMARY_H  = new Color(29, 78, 216);
    public static final Color PRIMARY_BG = new Color(239, 246, 255);
    public static final Color PRIMARY_FG = new Color(30, 64, 175);

    public static final Color SUCCESS    = new Color(16, 185, 129);
    public static final Color SUCCESS_H  = new Color(5, 150, 105);
    public static final Color SUCCESS_BG = new Color(236, 253, 245);
    public static final Color SUCCESS_FG = new Color(6, 95, 70);

    public static final Color DANGER     = new Color(239, 68, 68);
    public static final Color DANGER_H   = new Color(220, 38, 38);
    public static final Color DANGER_BG  = new Color(254, 242, 242);
    public static final Color DANGER_FG  = new Color(153, 27, 27);

    public static final Color WARNING    = new Color(245, 158, 11);
    public static final Color WARNING_H  = new Color(217, 119, 6);
    public static final Color WARNING_BG = new Color(255, 251, 235);
    public static final Color WARNING_FG = new Color(120, 53, 15);

    public static final Color PURPLE    = new Color(139, 92, 246);
    public static final Color PURPLE_H  = new Color(109, 40, 217);
    public static final Color PURPLE_BG = new Color(245, 243, 255);
    public static final Color PURPLE_FG = new Color(76, 29, 149);

    // ── Tipografía ────────────────────────────────────────────────────────────
    public static Font h1()    { return new Font("Segoe UI", Font.BOLD,  22); }
    public static Font h2()    { return new Font("Segoe UI", Font.BOLD,  16); }
    public static Font h3()    { return new Font("Segoe UI", Font.BOLD,  13); }
    public static Font body()  { return new Font("Segoe UI", Font.PLAIN, 13); }
    public static Font bold()  { return new Font("Segoe UI", Font.BOLD,  13); }
    public static Font small() { return new Font("Segoe UI", Font.PLAIN, 11); }
    public static Font num()   { return new Font("Segoe UI", Font.BOLD,  32); }

    // ── Fábricas de botones ───────────────────────────────────────────────────
    public static JButton btnPrimary(String t, ImageIcon ic) { return btn(t, ic, PRIMARY,  PRIMARY_H); }
    public static JButton btnSuccess(String t, ImageIcon ic) { return btn(t, ic, SUCCESS,  SUCCESS_H); }
    public static JButton btnDanger (String t, ImageIcon ic) { return btn(t, ic, DANGER,   DANGER_H); }
    public static JButton btnWarning(String t, ImageIcon ic) { return btn(t, ic, WARNING,  WARNING_H); }
    public static JButton btnPurple (String t, ImageIcon ic) { return btn(t, ic, PURPLE,   PURPLE_H); }
    public static JButton btnGray   (String t, ImageIcon ic) {
        return btn(t, ic, new Color(100, 116, 139), new Color(71, 85, 105));
    }

    public static JButton btn(String text, ImageIcon icon, Color normal, Color hover) {
        boolean[] ov = {false};
        JButton b = new JButton(text, icon) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color c = getModel().isPressed() ? hover.darker() : ov[0] ? hover : normal;
                g2.setColor(c);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.dispose();
                super.paintComponent(g);
            }
            @Override public boolean isOpaque() { return false; }
        };
        b.setForeground(Color.WHITE);
        b.setFont(bold());
        b.setContentAreaFilled(false);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setIconTextGap(6);
        b.setBorder(new EmptyBorder(8, 14, 8, 14));
        b.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { ov[0] = true;  b.repaint(); }
            @Override public void mouseExited (MouseEvent e) { ov[0] = false; b.repaint(); }
        });
        return b;
    }

    // ── Helper: propagar MouseListener a todos los descendientes ──────────────
    /**
     * Registra el mismo MouseListener en c y todos sus descendientes.
     * Útil para tarjetas con hijos (labels, iconos) que rompen el hover
     * porque AWT dispatcha enter/exit por componente, no por jerarquía.
     */
    public static void addRecursiveMouseListener(Component c, MouseListener ml) {
        c.addMouseListener(ml);
        if (c instanceof Container cc) {
            for (Component child : cc.getComponents()) {
                addRecursiveMouseListener(child, ml);
            }
        }
    }

    // ── Card con sombra ───────────────────────────────────────────────────────
    public static JPanel card() {
        JPanel p = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                // Capas de sombra
                for (int i = 4; i >= 1; i--) {
                    g2.setColor(new Color(0, 0, 0, 4 * i));
                    g2.fillRoundRect(i, i + 1, getWidth() - i * 2, getHeight() - i * 2, 12, 12);
                }
                g2.setColor(CARD_BG);
                g2.fillRoundRect(0, 0, getWidth() - 5, getHeight() - 5, 12, 12);
                g2.setColor(BORDER);
                g2.drawRoundRect(0, 0, getWidth() - 5, getHeight() - 5, 12, 12);
                g2.dispose();
            }
            @Override public boolean isOpaque() { return false; }
        };
        p.setOpaque(false);
        return p;
    }

    // ── TextField estilizado ─────────────────────────────────────────────────
    public static JTextField textField() {
        JTextField f = new JTextField();
        f.setFont(body());
        f.setForeground(TXT_BODY);
        f.setBackground(CARD_BG);
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER, 1),
                new EmptyBorder(7, 12, 7, 12)));
        return f;
    }

    // ── Estilo de tabla ───────────────────────────────────────────────────────
    public static void styleTable(JTable t, Color headerColor) {
        t.setFont(body());
        t.setRowHeight(34);
        t.setShowHorizontalLines(true);
        t.setShowVerticalLines(false);
        t.setGridColor(DIVIDER);
        t.setSelectionBackground(new Color(219, 234, 254));
        t.setSelectionForeground(new Color(30, 58, 138));
        t.setIntercellSpacing(new Dimension(0, 0));
        t.setFillsViewportHeight(true);

        // Header
        JTableHeader h = t.getTableHeader();
        h.setBackground(headerColor);
        h.setForeground(Color.WHITE);
        h.setFont(bold());
        h.setPreferredSize(new Dimension(0, 38));
        h.setReorderingAllowed(false);
        h.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object v,
                    boolean s, boolean f, int r, int c) {
                super.getTableCellRendererComponent(tbl, v, s, f, r, c);
                setBackground(headerColor);
                setForeground(Color.WHITE);
                setFont(bold());
                setBorder(new EmptyBorder(0, 12, 0, 12));
                return this;
            }
        });

        // Celdas con filas alternadas
        t.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object v,
                    boolean sel, boolean f, int row, int col) {
                super.getTableCellRendererComponent(tbl, v, sel, f, row, col);
                if (!sel) setBackground(row % 2 == 0 ? CARD_BG : ROW_ALT);
                setForeground(sel ? new Color(30, 58, 138) : TXT_BODY);
                setFont(body());
                setBorder(new EmptyBorder(0, 12, 0, 12));
                return this;
            }
        });
        t.setDefaultRenderer(Integer.class, t.getDefaultRenderer(Object.class));
    }

    // ── Barra de título de panel ──────────────────────────────────────────────
    public static JPanel pageTitleBar(String title, String subtitle) {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(CARD_BG);
        bar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER),
                new EmptyBorder(14, 24, 14, 24)));

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(h1());
        lblTitle.setForeground(TXT_H);

        if (subtitle != null && !subtitle.isEmpty()) {
            JLabel lblSub = new JLabel(subtitle);
            lblSub.setFont(small());
            lblSub.setForeground(TXT_MUTED);
            JPanel left = new JPanel();
            left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
            left.setOpaque(false);
            left.add(lblTitle);
            left.add(Box.createVerticalStrut(2));
            left.add(lblSub);
            bar.add(left, BorderLayout.WEST);
        } else {
            bar.add(lblTitle, BorderLayout.WEST);
        }
        return bar;
    }
}
