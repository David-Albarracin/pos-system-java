package pos.system.java.view.panels;

import pos.system.java.controller.SaleController;
import pos.system.java.dao.SaleDAO;
import pos.system.java.model.Sale;
import pos.system.java.model.SaleItem;
import pos.system.java.util.ImageUtil;
import pos.system.java.util.UITheme;
import pos.system.java.view.MainFrame;
import pos.system.java.view.dialogs.SaleDetailDialog;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.*;
import java.awt.*;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

public class HistoryPanel extends JPanel {

    private static final Color  TABLE_HDR = new Color(76, 29, 149);
    private static final NumberFormat COP = NumberFormat.getCurrencyInstance(new Locale("es", "CO"));
    private static final DateTimeFormatter DT   = DateTimeFormatter.ofPattern("dd/MM/yyyy  HH:mm");
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final MainFrame       mainFrame;
    private final SaleController  ctrl = new SaleController();

    private JTable             table;
    private DefaultTableModel  model;
    private JLabel             lblTotal, lblCount, lblToday, lblTodayRev;

    // Filtros
    private JComboBox<String>  cmbFilter;
    private JSpinner           spnFromDate, spnToDate;
    private JPanel             rangePanel;

    private static final String[] COLS = {"#","Fecha y Hora","Cliente","Pago","Artículos","Total"};

    public HistoryPanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        setBackground(UITheme.PAGE_BG);
        setLayout(new BorderLayout());
        initComponents();
    }

    private void initComponents() {
        add(UITheme.pageTitleBar("Historial de Ventas", "Consulta todas las transacciones registradas"),
                BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(0, 16));
        body.setOpaque(false);
        body.setBorder(new EmptyBorder(20, 20, 20, 20));
        body.add(buildStatsRow(),  BorderLayout.NORTH);
        body.add(buildTableCard(), BorderLayout.CENTER);
        add(body, BorderLayout.CENTER);
    }

    // ── Estadísticas ──────────────────────────────────────────────────────────

    private JPanel buildStatsRow() {
        JPanel row = new JPanel(new GridLayout(1, 4, 12, 0));
        row.setOpaque(false);
        row.setPreferredSize(new Dimension(0, 88));

        lblCount    = new JLabel("0");
        lblTotal    = new JLabel("$0");
        lblToday    = new JLabel("0");
        lblTodayRev = new JLabel("$0");

        row.add(miniCard("Ventas Totales",   lblCount,    UITheme.PURPLE,  "ic_history.png"));
        row.add(miniCard("Ingresos Totales", lblTotal,    UITheme.SUCCESS, "ic_save.png"));
        row.add(miniCard("Ventas Hoy",       lblToday,    UITheme.PRIMARY, "ic_compose.png"));
        row.add(miniCard("Ingresos Hoy",     lblTodayRev, UITheme.WARNING, "ic_products.png"));
        return row;
    }

    private JPanel miniCard(String title, JLabel valLabel, Color accent, String iconFile) {
        JPanel card = new JPanel(new BorderLayout(8, 0)) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                for (int i = 3; i >= 1; i--) {
                    g2.setColor(new Color(0, 0, 0, 4 * i));
                    g2.fillRoundRect(i, i+1, getWidth()-i*2, getHeight()-i*2, 10, 10);
                }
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
        card.setBorder(new EmptyBorder(12, 16, 12, 12));

        JPanel left = new JPanel();
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.setOpaque(false);

        JLabel lblT = new JLabel(title);
        lblT.setFont(UITheme.small());
        lblT.setForeground(UITheme.TXT_MUTED);

        valLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        valLabel.setForeground(accent);

        left.add(lblT);
        left.add(Box.createVerticalStrut(4));
        left.add(valLabel);

        ImageIcon ic = ImageUtil.getIcon(iconFile, 20, 20);
        JLabel icLbl = ic != null ? new JLabel(ic) : new JLabel();

        card.add(left,  BorderLayout.CENTER);
        card.add(icLbl, BorderLayout.EAST);
        return card;
    }

    // ── Tabla ─────────────────────────────────────────────────────────────────

    private JPanel buildTableCard() {
        JPanel card = UITheme.card();
        card.setLayout(new BorderLayout());

        // Header con filtros
        JPanel hdr = new JPanel(new BorderLayout(12, 0));
        hdr.setOpaque(false);
        hdr.setBorder(new EmptyBorder(14, 16, 10, 16));

        JLabel title = new JLabel("Transacciones");
        title.setFont(UITheme.h3());
        title.setForeground(UITheme.TXT_H);

        // Panel de filtros
        JPanel filterRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        filterRow.setOpaque(false);

        cmbFilter = new JComboBox<>(new String[]{
                "Todas", "Hoy", "Ayer", "Esta semana", "Este mes", "Por fecha"});
        cmbFilter.setFont(UITheme.body());
        cmbFilter.setPreferredSize(new Dimension(130, 30));
        cmbFilter.addActionListener(e -> onFilterChange());

        // Rango personalizado (visible solo cuando "Por fecha")
        rangePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        rangePanel.setOpaque(false);
        rangePanel.setVisible(false);

        SpinnerDateModel fromModel = new SpinnerDateModel();
        SpinnerDateModel toModel   = new SpinnerDateModel();
        spnFromDate = new JSpinner(fromModel);
        spnToDate   = new JSpinner(toModel);
        spnFromDate.setEditor(new JSpinner.DateEditor(spnFromDate, "dd/MM/yyyy"));
        spnToDate.setEditor(  new JSpinner.DateEditor(spnToDate,   "dd/MM/yyyy"));
        spnFromDate.setPreferredSize(new Dimension(110, 28));
        spnToDate.setPreferredSize(  new Dimension(110, 28));

        JLabel sep = new JLabel("→");
        sep.setFont(UITheme.body());

        JButton btnApply = UITheme.btnPrimary("Filtrar", null);
        btnApply.setPreferredSize(new Dimension(80, 28));
        btnApply.addActionListener(e -> refresh());

        rangePanel.add(spnFromDate);
        rangePanel.add(sep);
        rangePanel.add(spnToDate);
        rangePanel.add(btnApply);

        JButton btnRefresh = UITheme.btnPrimary("", ImageUtil.getIcon("ic_refresh.png", 14, 14));
        btnRefresh.setPreferredSize(new Dimension(34, 30));
        btnRefresh.setToolTipText("Actualizar");
        btnRefresh.addActionListener(e -> refresh());

        JButton btnDetail = UITheme.btnPurple("Ver Detalle", ImageUtil.getIcon("ic_info.png", 14, 14));
        btnDetail.setPreferredSize(new Dimension(118, 30));
        btnDetail.addActionListener(e -> showDetail());

        filterRow.add(new JLabel("Mostrar:"));
        filterRow.add(cmbFilter);
        filterRow.add(rangePanel);
        filterRow.add(btnRefresh);
        filterRow.add(btnDetail);

        hdr.add(title,     BorderLayout.WEST);
        hdr.add(filterRow, BorderLayout.EAST);

        // Tabla
        model = new DefaultTableModel(COLS, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(model);
        UITheme.styleTable(table, TABLE_HDR);

        int[] w = {50, 160, 170, 140, 80, 140};
        for (int i = 0; i < w.length; i++)
            table.getColumnModel().getColumn(i).setPreferredWidth(w[i]);

        DefaultTableCellRenderer right = new DefaultTableCellRenderer();
        right.setHorizontalAlignment(SwingConstants.RIGHT);
        table.getColumnModel().getColumn(5).setCellRenderer(right);

        DefaultTableCellRenderer center = new DefaultTableCellRenderer();
        center.setHorizontalAlignment(SwingConstants.CENTER);
        table.getColumnModel().getColumn(4).setCellRenderer(center);

        table.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) showDetail();
            }
        });

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(UITheme.CARD_BG);

        // Status bar
        JPanel statusBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 6));
        statusBar.setOpaque(false);
        statusBar.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, UITheme.DIVIDER));
        JLabel hint = new JLabel("Doble clic para ver el detalle completo de la venta");
        hint.setFont(UITheme.small());
        hint.setForeground(UITheme.TXT_MUTED);
        statusBar.add(hint);

        card.add(hdr,       BorderLayout.NORTH);
        card.add(scroll,    BorderLayout.CENTER);
        card.add(statusBar, BorderLayout.SOUTH);
        return card;
    }

    private void onFilterChange() {
        boolean range = "Por fecha".equals(cmbFilter.getSelectedItem());
        rangePanel.setVisible(range);
        rangePanel.getParent().revalidate();
        if (!range) refresh();
    }

    // ── Mostrar detalle ───────────────────────────────────────────────────────

    private void showDetail() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Seleccione una venta para ver el detalle.",
                    "Atención", JOptionPane.WARNING_MESSAGE);
            return;
        }
        List<Sale> sales = getFilteredSales();
        if (row < sales.size()) {
            new SaleDetailDialog((Frame) SwingUtilities.getWindowAncestor(this), sales.get(row))
                    .setVisible(true);
        }
    }

    // ── Refresh ───────────────────────────────────────────────────────────────

    public void refresh() {
        List<Sale> all      = ctrl.getAll();
        List<Sale> filtered = getFilteredSales();

        model.setRowCount(0);
        for (Sale s : filtered) {
            int qty = s.getItems().stream().mapToInt(SaleItem::getQuantity).sum();
            model.addRow(new Object[]{
                "#" + s.getId(),
                s.getDate().format(DT),
                s.getCustomerName(),
                s.getPaymentMethod(),
                qty + " ítem(s)",
                COP.format(s.getTotal())
            });
        }

        double grandTotal = all.stream().mapToDouble(s -> s.getTotal().doubleValue()).sum();
        lblCount.setText(String.valueOf(all.size()));
        lblTotal.setText(COP.format(grandTotal));
        lblToday.setText(String.valueOf(SaleDAO.getTodaySalesCount()));
        lblTodayRev.setText(COP.format(SaleDAO.getTodayRevenue()));
    }

    private List<Sale> getFilteredSales() {
        String filter = cmbFilter != null ? (String) cmbFilter.getSelectedItem() : "Todas";
        List<Sale> all = ctrl.getAll();

        switch (filter) {
            case "Hoy" -> {
                LocalDate today = LocalDate.now();
                all.removeIf(s -> !s.getDate().toLocalDate().equals(today));
            }
            case "Ayer" -> {
                LocalDate yesterday = LocalDate.now().minusDays(1);
                all.removeIf(s -> !s.getDate().toLocalDate().equals(yesterday));
            }
            case "Esta semana" -> {
                LocalDate weekAgo = LocalDate.now().minusDays(7);
                all.removeIf(s -> s.getDate().toLocalDate().isBefore(weekAgo));
            }
            case "Este mes" -> {
                LocalDate monthAgo = LocalDate.now().minusDays(30);
                all.removeIf(s -> s.getDate().toLocalDate().isBefore(monthAgo));
            }
            case "Por fecha" -> {
                if (spnFromDate != null && spnToDate != null) {
                    java.util.Date fromDate = (java.util.Date) spnFromDate.getValue();
                    java.util.Date toDate   = (java.util.Date) spnToDate.getValue();
                    LocalDate from = fromDate.toInstant()
                            .atZone(java.time.ZoneId.systemDefault()).toLocalDate();
                    LocalDate to   = toDate.toInstant()
                            .atZone(java.time.ZoneId.systemDefault()).toLocalDate();
                    all.removeIf(s -> {
                        LocalDate d = s.getDate().toLocalDate();
                        return d.isBefore(from) || d.isAfter(to);
                    });
                }
            }
        }
        return all;
    }
}
