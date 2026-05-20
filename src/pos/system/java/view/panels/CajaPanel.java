package pos.system.java.view.panels;

import pos.system.java.controller.CajaController;
import pos.system.java.dao.MesaDAO;
import pos.system.java.model.CajaSession;
import pos.system.java.model.Mesa;
import pos.system.java.util.ImageUtil;
import pos.system.java.util.UITheme;
import pos.system.java.view.MainFrame;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.*;
import java.awt.*;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/** Panel de apertura y cierre de caja del bar. */
public class CajaPanel extends JPanel {

    private static final NumberFormat COP = NumberFormat.getCurrencyInstance(new Locale("es", "CO"));
    private static final DateTimeFormatter DT = DateTimeFormatter.ofPattern("dd/MM/yyyy  HH:mm:ss");

    private final MainFrame      mainFrame;
    private final CajaController ctrl = new CajaController();

    // Panel de estado de caja activa
    private JPanel statusCard;
    private JLabel lblEstado, lblHora, lblApertura, lblVentas, lblEsperado;
    private JButton btnCaja;

    // Tabla de sesiones
    private DefaultTableModel histModel;
    private JTable histTable;

    private static final String[] COLS = {
        "#", "Apertura", "Cierre", "Monto Inicial", "Ventas", "Conteo", "Estado"
    };

    public CajaPanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        setBackground(UITheme.PAGE_BG);
        setLayout(new BorderLayout());
        initComponents();
    }

    private void initComponents() {
        add(UITheme.pageTitleBar("Caja", "Apertura y cierre de caja del bar"), BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(0, 20));
        body.setOpaque(false);
        body.setBorder(new EmptyBorder(20, 20, 20, 20));
        body.add(buildStatusCard(),  BorderLayout.NORTH);
        body.add(buildHistoryCard(), BorderLayout.CENTER);
        add(body, BorderLayout.CENTER);
    }

    // ── Tarjeta de estado ─────────────────────────────────────────────────────

    private JPanel buildStatusCard() {
        statusCard = UITheme.card();
        statusCard.setLayout(new BorderLayout(20, 0));
        statusCard.setPreferredSize(new Dimension(0, 130));
        statusCard.setBorder(new EmptyBorder(20, 24, 20, 24));

        // Izquierda: icono + estado
        JPanel left = new JPanel();
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.setOpaque(false);
        left.setPreferredSize(new Dimension(220, 0));

        lblEstado = new JLabel("● CAJA CERRADA");
        lblEstado.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblEstado.setForeground(UITheme.DANGER);

        lblHora = new JLabel("—");
        lblHora.setFont(UITheme.small());
        lblHora.setForeground(UITheme.TXT_MUTED);

        left.add(lblEstado);
        left.add(Box.createVerticalStrut(4));
        left.add(lblHora);

        // Centro: datos de la sesión
        JPanel center = new JPanel(new GridLayout(2, 2, 16, 6));
        center.setOpaque(false);

        lblApertura = new JLabel("—");
        lblVentas   = new JLabel("—");
        lblEsperado = new JLabel("—");

        center.add(dataField("Monto apertura:", lblApertura));
        center.add(dataField("Total en ventas:", lblVentas));
        center.add(dataField("Esperado en caja:", lblEsperado));
        center.add(new JPanel()); // placeholder

        // Derecha: botón
        btnCaja = UITheme.btnSuccess("Abrir Caja", ImageUtil.getIcon("ic_compose.png", 16, 16));
        btnCaja.setPreferredSize(new Dimension(160, 44));
        btnCaja.addActionListener(e -> toggleCaja());

        statusCard.add(left,   BorderLayout.WEST);
        statusCard.add(center, BorderLayout.CENTER);
        statusCard.add(btnCaja, BorderLayout.EAST);
        return statusCard;
    }

    private JPanel dataField(String label, JLabel valueLabel) {
        JPanel p = new JPanel(new BorderLayout(6, 0));
        p.setOpaque(false);
        JLabel lbl = new JLabel(label);
        lbl.setFont(UITheme.small());
        lbl.setForeground(UITheme.TXT_MUTED);
        valueLabel.setFont(UITheme.bold());
        valueLabel.setForeground(UITheme.TXT_H);
        p.add(lbl,        BorderLayout.NORTH);
        p.add(valueLabel, BorderLayout.CENTER);
        return p;
    }

    // ── Historial de sesiones ─────────────────────────────────────────────────

    private JPanel buildHistoryCard() {
        JPanel card = UITheme.card();
        card.setLayout(new BorderLayout());

        JPanel hdr = new JPanel(new BorderLayout(12, 0));
        hdr.setOpaque(false);
        hdr.setBorder(new EmptyBorder(14, 16, 10, 16));

        JLabel title = new JLabel("Historial de sesiones");
        title.setFont(UITheme.h3());
        title.setForeground(UITheme.TXT_H);

        JButton btnRefresh = UITheme.btnPrimary("", ImageUtil.getIcon("ic_refresh.png", 14, 14));
        btnRefresh.setPreferredSize(new Dimension(34, 30));
        btnRefresh.setToolTipText("Actualizar");
        btnRefresh.addActionListener(e -> refresh());

        hdr.add(title,      BorderLayout.WEST);
        hdr.add(btnRefresh, BorderLayout.EAST);
        card.add(hdr, BorderLayout.NORTH);

        histModel = new DefaultTableModel(COLS, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        histTable = new JTable(histModel);
        UITheme.styleTable(histTable, new Color(30, 41, 59));
        histTable.setRowHeight(32);

        int[] w = {40, 160, 160, 120, 120, 70, 90};
        for (int i = 0; i < w.length; i++)
            histTable.getColumnModel().getColumn(i).setPreferredWidth(w[i]);

        // Renderer de estado con colores
        histTable.getColumnModel().getColumn(6).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v,
                    boolean sel, boolean f, int row, int col) {
                super.getTableCellRendererComponent(t, v, sel, f, row, col);
                String val = v != null ? v.toString() : "";
                setForeground("ABIERTA".equals(val) ? UITheme.SUCCESS : UITheme.TXT_MUTED);
                setFont(UITheme.bold());
                setBorder(new EmptyBorder(0, 12, 0, 12));
                if (!sel) setBackground(row % 2 == 0 ? UITheme.CARD_BG : UITheme.ROW_ALT);
                return this;
            }
        });

        DefaultTableCellRenderer right = new DefaultTableCellRenderer();
        right.setHorizontalAlignment(SwingConstants.RIGHT);
        histTable.getColumnModel().getColumn(3).setCellRenderer(right);
        histTable.getColumnModel().getColumn(4).setCellRenderer(right);

        JScrollPane scroll = new JScrollPane(histTable);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(UITheme.CARD_BG);
        card.add(scroll, BorderLayout.CENTER);
        return card;
    }

    // ── Abrir / cerrar caja ───────────────────────────────────────────────────

    private void toggleCaja() {
        Optional<CajaSession> active = ctrl.getActiveSession();
        if (active.isEmpty()) {
            openCaja();
        } else {
            closeCaja(active.get());
        }
    }

    private void openCaja() {
        String input = JOptionPane.showInputDialog(this,
                "<html><b>Apertura de Caja</b><br><br>Ingrese el monto inicial (COP):</html>",
                "0");
        if (input == null) return;
        try {
            BigDecimal amount = new BigDecimal(input.trim().replace(",", ".").replace(" ", ""));
            ctrl.openCaja(amount);
            JOptionPane.showMessageDialog(this,
                    "<html>✅ <b>Caja abierta</b><br>Monto inicial: " + COP.format(amount) + "</html>",
                    "Caja abierta", JOptionPane.INFORMATION_MESSAGE);
            refresh();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Ingrese un monto válido (Ej: 200000)",
                    "Error", JOptionPane.ERROR_MESSAGE);
        } catch (IllegalStateException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void closeCaja(CajaSession session) {
        // Bloquear cierre si hay mesas con pedido activo (OCUPADA o CUENTA_PENDIENTE)
        List<Mesa> abiertas = MesaDAO.findAll().stream()
                .filter(m -> m.getStatus() != Mesa.Status.LIBRE)
                .toList();
        if (!abiertas.isEmpty()) {
            StringBuilder list = new StringBuilder();
            for (Mesa m : abiertas) {
                list.append("• Mesa ").append(m.getNumber())
                    .append(" — ").append(m.getStatus().name().replace('_', ' '))
                    .append("<br>");
            }
            JOptionPane.showMessageDialog(this,
                    "<html><b>No se puede cerrar la caja</b><br><br>"
                    + "Hay " + abiertas.size() + " mesa(s) con pedidos activos:<br><br>"
                    + list
                    + "<br>Cierra todas las cuentas antes de cerrar la caja.</html>",
                    "Mesas abiertas", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String info = "<html><b>Cierre de Caja</b><br><br>"
                + "Apertura: " + COP.format(session.getOpeningAmount()) + "<br>"
                + "Ventas: " + COP.format(session.getTotalSales()) + "<br>"
                + "Esperado: <b>" + COP.format(session.getExpectedAmount()) + "</b><br><br>"
                + "Ingrese el monto contado en caja:</html>";
        String input = JOptionPane.showInputDialog(this, info,
                session.getExpectedAmount().toPlainString());
        if (input == null) return;
        try {
            BigDecimal amount = new BigDecimal(input.trim().replace(",", ".").replace(" ", ""));
            ctrl.closeCaja(amount);
            BigDecimal diff = amount.subtract(session.getExpectedAmount());
            String diffText = diff.compareTo(BigDecimal.ZERO) >= 0
                    ? "<font color='green'>+" + COP.format(diff) + "</font>"
                    : "<font color='red'>" + COP.format(diff) + "</font>";
            JOptionPane.showMessageDialog(this,
                    "<html>✅ <b>Caja cerrada</b><br>"
                    + "Ventas registradas: " + session.getSalesCount() + "<br>"
                    + "Total ventas: " + COP.format(session.getTotalSales()) + "<br>"
                    + "Diferencia: " + diffText + "</html>",
                    "Caja cerrada", JOptionPane.INFORMATION_MESSAGE);
            refresh();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Ingrese un monto válido.",
                    "Error", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ── Refresh ───────────────────────────────────────────────────────────────

    public void refresh() {
        Optional<CajaSession> active = ctrl.getActiveSession();
        if (active.isPresent()) {
            CajaSession s = active.get();
            lblEstado.setText("● CAJA ABIERTA");
            lblEstado.setForeground(UITheme.SUCCESS);
            lblHora.setText("Abierta desde: " + s.getOpenTime().format(DT));
            lblApertura.setText(COP.format(s.getOpeningAmount()));
            lblVentas.setText(COP.format(s.getTotalSales()) + "  (" + s.getSalesCount() + " ventas)");
            lblEsperado.setText(COP.format(s.getExpectedAmount()));
            btnCaja.setText("Cerrar Caja");
            // Re-crear con color peligro
            btnCaja.setBackground(UITheme.DANGER);
        } else {
            lblEstado.setText("● CAJA CERRADA");
            lblEstado.setForeground(UITheme.DANGER);
            lblHora.setText("—");
            lblApertura.setText("—");
            lblVentas.setText("—");
            lblEsperado.setText("—");
            btnCaja.setText("Abrir Caja");
        }
        // Historial
        loadHistory();
    }

    private void loadHistory() {
        histModel.setRowCount(0);
        List<CajaSession> sessions = ctrl.getAllSessions();
        for (CajaSession s : sessions) {
            histModel.addRow(new Object[]{
                "#" + s.getId(),
                s.getOpenTime().format(DT),
                s.getCloseTime() != null ? s.getCloseTime().format(DT) : "—",
                COP.format(s.getOpeningAmount()),
                COP.format(s.getTotalSales()),
                s.getSalesCount(),
                s.getStatus().name()
            });
        }
    }
}
