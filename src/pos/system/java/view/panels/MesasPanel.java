package pos.system.java.view.panels;

import pos.system.java.controller.MesaController;
import pos.system.java.dao.MesaDAO;
import pos.system.java.model.Mesa;
import pos.system.java.util.ImageUtil;
import pos.system.java.util.UITheme;
import pos.system.java.view.MainFrame;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

/**
 * Panel visual del mapa de mesas del bar.
 * Muestra cada mesa como una tarjeta de color según su estado.
 */
public class MesasPanel extends JPanel {

    // Colores por estado
    private static final Color COLOR_LIBRE    = new Color(209, 250, 229); // verde claro
    private static final Color COLOR_OCUPADA  = new Color(254, 243, 199); // ámbar claro
    private static final Color COLOR_CUENTA   = new Color(254, 226, 226); // rojo claro
    private static final Color ACCENT_LIBRE   = new Color(16, 185, 129);
    private static final Color ACCENT_OCUPADA = new Color(245, 158, 11);
    private static final Color ACCENT_CUENTA  = new Color(239, 68, 68);

    private final MainFrame      mainFrame;
    private final MesaController ctrl = new MesaController();

    private JPanel   gridPanel;
    private JLabel   lblLibres, lblOcupadas, lblCuenta;

    public MesasPanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        setBackground(UITheme.PAGE_BG);
        setLayout(new BorderLayout());
        initComponents();
    }

    private void initComponents() {
        add(UITheme.pageTitleBar("Mesas del Bar", "Gestión de mesas y pedidos activos"),
                BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(0, 16));
        body.setOpaque(false);
        body.setBorder(new EmptyBorder(20, 20, 20, 20));
        body.add(buildStatsRow(), BorderLayout.NORTH);
        body.add(buildGrid(),     BorderLayout.CENTER);
        body.add(buildToolBar(),  BorderLayout.SOUTH);
        add(body, BorderLayout.CENTER);
    }

    // ── Barra de estadísticas ─────────────────────────────────────────────────

    private JPanel buildStatsRow() {
        JPanel row = new JPanel(new GridLayout(1, 3, 12, 0));
        row.setOpaque(false);
        row.setPreferredSize(new Dimension(0, 72));

        lblLibres   = new JLabel("0");
        lblOcupadas = new JLabel("0");
        lblCuenta   = new JLabel("0");

        row.add(miniStat("Mesas Libres",          lblLibres,   ACCENT_LIBRE,   "ic_compose.png"));
        row.add(miniStat("Mesas Ocupadas",         lblOcupadas, ACCENT_OCUPADA, "ic_history.png"));
        row.add(miniStat("Esperando cuenta",       lblCuenta,   ACCENT_CUENTA,  "ic_info.png"));
        return row;
    }

    private JPanel miniStat(String title, JLabel val, Color accent, String icon) {
        JPanel card = new JPanel(new BorderLayout(10, 0)) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(UITheme.CARD_BG);
                g2.fillRoundRect(0, 0, getWidth()-4, getHeight()-4, 10, 10);
                g2.setColor(accent);
                g2.fillRoundRect(0, 0, 5, getHeight()-4, 5, 5);
                g2.setColor(UITheme.BORDER);
                g2.drawRoundRect(0, 0, getWidth()-5, getHeight()-5, 10, 10);
                g2.dispose();
            }
            @Override public boolean isOpaque() { return false; }
        };
        card.setBorder(new EmptyBorder(10, 16, 10, 12));

        JPanel left = new JPanel();
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.setOpaque(false);
        JLabel t = new JLabel(title);
        t.setFont(UITheme.small());
        t.setForeground(UITheme.TXT_MUTED);
        val.setFont(new Font("Segoe UI", Font.BOLD, 22));
        val.setForeground(accent);
        left.add(t);
        left.add(Box.createVerticalStrut(2));
        left.add(val);
        card.add(left, BorderLayout.CENTER);

        ImageIcon ic = ImageUtil.getIcon(icon, 18, 18);
        if (ic != null) card.add(new JLabel(ic), BorderLayout.EAST);
        return card;
    }

    // ── Grid de mesas ─────────────────────────────────────────────────────────

    private JScrollPane buildGrid() {
        gridPanel = new JPanel(new WrapLayout(FlowLayout.LEFT, 16, 16));
        gridPanel.setBackground(UITheme.PAGE_BG);
        JScrollPane scroll = new JScrollPane(gridPanel);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(UITheme.PAGE_BG);
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        return scroll;
    }

    private JPanel buildMesaCard(Mesa mesa) {
        Color bg     = switch (mesa.getStatus()) {
            case LIBRE           -> COLOR_LIBRE;
            case OCUPADA         -> COLOR_OCUPADA;
            case CUENTA_PENDIENTE -> COLOR_CUENTA;
        };
        Color accent = switch (mesa.getStatus()) {
            case LIBRE           -> ACCENT_LIBRE;
            case OCUPADA         -> ACCENT_OCUPADA;
            case CUENTA_PENDIENTE -> ACCENT_CUENTA;
        };
        String badge = switch (mesa.getStatus()) {
            case LIBRE           -> "● LIBRE";
            case OCUPADA         -> "● OCUPADA";
            case CUENTA_PENDIENTE -> "● CUENTA";
        };

        boolean[] hovered = {false};

        JPanel card = new JPanel(new BorderLayout(0, 6)) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                // Sombra
                for (int i = 3; i >= 1; i--) {
                    g2.setColor(new Color(0, 0, 0, 5 * i));
                    g2.fillRoundRect(i, i + 1, getWidth() - i * 2, getHeight() - i * 2, 14, 14);
                }
                Color fill = hovered[0] ? bg.darker() : bg;
                g2.setColor(fill);
                g2.fillRoundRect(0, 0, getWidth()-4, getHeight()-4, 14, 14);
                g2.setColor(accent);
                g2.setStroke(new BasicStroke(2));
                g2.drawRoundRect(1, 1, getWidth()-6, getHeight()-6, 14, 14);
                g2.dispose();
                super.paintComponent(g);
            }
            @Override public boolean isOpaque() { return false; }
        };
        card.setPreferredSize(new Dimension(160, 160));
        card.setBorder(new EmptyBorder(16, 16, 12, 16));
        card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        // Número de mesa grande
        JLabel numLbl = new JLabel(String.valueOf(mesa.getNumber()));
        numLbl.setFont(new Font("Segoe UI", Font.BOLD, 42));
        numLbl.setForeground(accent);
        numLbl.setHorizontalAlignment(SwingConstants.CENTER);

        // Capacidad
        JLabel capLbl = new JLabel("⬡ " + mesa.getCapacity() + " personas");
        capLbl.setFont(UITheme.small());
        capLbl.setForeground(new Color(71, 85, 105));
        capLbl.setHorizontalAlignment(SwingConstants.CENTER);

        // Estado badge
        JLabel statusLbl = new JLabel(badge);
        statusLbl.setFont(new Font("Segoe UI", Font.BOLD, 11));
        statusLbl.setForeground(accent);
        statusLbl.setHorizontalAlignment(SwingConstants.CENTER);

        JPanel center = new JPanel();
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));
        center.setOpaque(false);
        numLbl.setAlignmentX(Component.CENTER_ALIGNMENT);
        capLbl.setAlignmentX(Component.CENTER_ALIGNMENT);
        statusLbl.setAlignmentX(Component.CENTER_ALIGNMENT);
        center.add(Box.createVerticalGlue());
        center.add(numLbl);
        center.add(Box.createVerticalStrut(4));
        center.add(capLbl);
        center.add(Box.createVerticalStrut(8));
        center.add(statusLbl);
        center.add(Box.createVerticalGlue());
        card.add(center, BorderLayout.CENTER);

        // Hover y clic
        card.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { hovered[0] = true;  card.repaint(); }
            @Override public void mouseExited (MouseEvent e) { hovered[0] = false; card.repaint(); }
            @Override public void mouseClicked(MouseEvent e) {
                openMesa(mesa);
            }
        });
        return card;
    }

    // ── Toolbar inferior ──────────────────────────────────────────────────────

    private JPanel buildToolBar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        bar.setOpaque(false);

        JButton btnAdd     = UITheme.btnSuccess("+ Nueva mesa", ImageUtil.getIcon("ic_add.png", 14, 14));
        JButton btnRemove  = UITheme.btnDanger ("Eliminar mesa", ImageUtil.getIcon("ic_delete.png", 14, 14));
        JButton btnRefresh = UITheme.btnPrimary("Actualizar",    ImageUtil.getIcon("ic_refresh.png", 14, 14));

        btnAdd.setPreferredSize(new Dimension(140, 34));
        btnRemove.setPreferredSize(new Dimension(140, 34));
        btnRefresh.setPreferredSize(new Dimension(34, 34));

        btnAdd.addActionListener(e     -> addMesa());
        btnRemove.addActionListener(e  -> removeMesa());
        btnRefresh.addActionListener(e -> refresh());

        bar.add(btnRefresh);
        bar.add(btnRemove);
        bar.add(btnAdd);

        JLabel hint = new JLabel("Clic en una mesa para gestionar el pedido");
        hint.setFont(UITheme.small());
        hint.setForeground(UITheme.TXT_MUTED);
        JPanel full = new JPanel(new BorderLayout());
        full.setOpaque(false);
        full.add(hint, BorderLayout.WEST);
        full.add(bar,  BorderLayout.EAST);
        return full;
    }

    // ── Acciones ──────────────────────────────────────────────────────────────

    private void openMesa(Mesa mesa) {
        // Recargar estado fresco y abrir en el Mostrador (SalePanel)
        Mesa fresh = MesaDAO.findById(mesa.getId()).orElse(mesa);
        mainFrame.openSaleForMesa(fresh);
    }

    private void addMesa() {
        List<Mesa> mesas = ctrl.getAll();
        int nextNum = mesas.stream().mapToInt(Mesa::getNumber).max().orElse(0) + 1;

        String capStr = JOptionPane.showInputDialog(this,
                "<html>Nueva Mesa #" + nextNum + "<br><br>Capacidad (personas):</html>",
                "4");
        if (capStr == null) return;
        try {
            int cap = Integer.parseInt(capStr.trim());
            if (cap <= 0 || cap > 20) throw new NumberFormatException();
            Mesa nueva = new Mesa(0, nextNum, cap, Mesa.Status.LIBRE, null);
            ctrl.save(nueva);
            refresh();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Ingrese un número entre 1 y 20.",
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void removeMesa() {
        List<Mesa> libres = ctrl.getAll().stream()
                .filter(m -> m.getStatus() == Mesa.Status.LIBRE)
                .toList();
        if (libres.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No hay mesas libres para eliminar.",
                    "Atención", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Mesa[] arr = libres.toArray(new Mesa[0]);
        Mesa sel = (Mesa) JOptionPane.showInputDialog(this,
                "Seleccione la mesa a eliminar:", "Eliminar mesa",
                JOptionPane.QUESTION_MESSAGE, null, arr, arr[0]);
        if (sel == null) return;
        int ok = JOptionPane.showConfirmDialog(this,
                "¿Eliminar " + sel.getLabel() + "?", "Confirmar",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (ok == JOptionPane.YES_OPTION) {
            ctrl.delete(sel.getId());
            refresh();
        }
    }

    // ── Refresh ───────────────────────────────────────────────────────────────

    public void refresh() {
        List<Mesa> mesas = ctrl.getAll();

        gridPanel.removeAll();
        for (Mesa m : mesas) gridPanel.add(buildMesaCard(m));

        // Forzar recálculo completo del layout para evitar artefactos visuales
        SwingUtilities.invokeLater(() -> {
            gridPanel.revalidate();
            gridPanel.repaint();
            Container parent = gridPanel.getParent();
            if (parent != null) { parent.revalidate(); parent.repaint(); }
        });

        lblLibres.setText(  String.valueOf(MesaDAO.countByStatus(Mesa.Status.LIBRE)));
        lblOcupadas.setText(String.valueOf(MesaDAO.countByStatus(Mesa.Status.OCUPADA)));
        lblCuenta.setText(  String.valueOf(MesaDAO.countByStatus(Mesa.Status.CUENTA_PENDIENTE)));
    }

    // ── WrapLayout ────────────────────────────────────────────────────────────

    static class WrapLayout extends FlowLayout {
        WrapLayout(int align, int hgap, int vgap) { super(align, hgap, vgap); }
        @Override public Dimension preferredLayoutSize(Container target) { return calcSize(target, true); }
        @Override public Dimension minimumLayoutSize(Container target)   { return calcSize(target, false); }
        private Dimension calcSize(Container t, boolean pref) {
            synchronized (t.getTreeLock()) {
                int tw = t.getWidth(); if (tw == 0) tw = Integer.MAX_VALUE;
                int hg = getHgap(), vg = getVgap();
                Insets ins = t.getInsets();
                int maxW = tw - ins.left - ins.right - hg * 2;
                int rw = 0, rh = 0, h = vg;
                for (Component c : t.getComponents()) {
                    if (!c.isVisible()) continue;
                    Dimension d = pref ? c.getPreferredSize() : c.getMinimumSize();
                    if (rw + d.width > maxW) { h += rh + vg; rw = 0; rh = 0; }
                    rw += d.width + hg;
                    rh = Math.max(rh, d.height);
                }
                return new Dimension(tw, h + rh + vg + ins.top + ins.bottom);
            }
        }
    }
}
