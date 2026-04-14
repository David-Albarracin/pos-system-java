package pos.system.java.view.dialogs;

import pos.system.java.controller.MesaController;
import pos.system.java.controller.ProductController;
import pos.system.java.model.*;
import pos.system.java.util.ImageUtil;
import pos.system.java.util.UITheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

/**
 * Diálogo de gestión de pedido de una mesa del bar.
 * Permite agregar productos, ver el total, enviar la cuenta y cobrar.
 */
public class MesaPedidoDialog extends JDialog {

    private static final NumberFormat COP = NumberFormat.getCurrencyInstance(new Locale("es", "CO"));

    private final MesaController    mesaCtrl;
    private final ProductController prodCtrl = new ProductController();
    private Mesa   mesa;
    private Pedido pedido;

    // Catálogo
    private JPanel    gridPanel;
    private JTextField txtSearch;
    private List<Product> allProducts;

    // Pedido
    private DefaultTableModel pedidoModel;
    private JTable pedidoTable;
    private JLabel lblTotal;
    private JLabel lblStatus;

    private static final String[] P_COLS = {"Producto","Cant.","Precio","Subtotal","Quitar"};

    public MesaPedidoDialog(Frame parent, Mesa mesa, MesaController ctrl) {
        super(parent, "", true);
        this.mesa     = mesa;
        this.mesaCtrl = ctrl;
        setTitle("Mesa " + mesa.getNumber() + "  —  Pedido");
        setSize(1100, 680);
        setLocationRelativeTo(parent);
        setResizable(true);

        // Cargar o crear pedido
        if (mesa.getStatus() == Mesa.Status.LIBRE) {
            this.pedido = mesaCtrl.openPedido(mesa);
            // Recargar mesa para tener el pedido ID actualizado
            this.mesa = pos.system.java.dao.MesaDAO.findById(mesa.getId()).orElse(mesa);
        } else {
            this.pedido = mesaCtrl.loadActivePedido(mesa); // fallback por mesa_id si activePedidoId es null
        }
        if (this.pedido == null) {
            throw new IllegalStateException("No se pudo cargar el pedido de la mesa.");
        }

        initComponents();
        loadProducts("");
        refreshPedido();
    }

    private void initComponents() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UITheme.PAGE_BG);

        // ── Header ──
        root.add(buildHeader(), BorderLayout.NORTH);

        // ── Cuerpo: catálogo izquierda | pedido derecha ──
        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,
                buildCatalogPanel(), buildPedidoPanel());
        split.setDividerLocation(560);
        split.setDividerSize(6);
        split.setBorder(null);
        split.setBackground(UITheme.PAGE_BG);

        JPanel body = new JPanel(new BorderLayout());
        body.setOpaque(false);
        body.setBorder(new EmptyBorder(12, 12, 12, 12));
        body.add(split, BorderLayout.CENTER);
        root.add(body, BorderLayout.CENTER);

        setContentPane(root);
    }

    // ── Header ────────────────────────────────────────────────────────────────

    private JPanel buildHeader() {
        JPanel hdr = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(UITheme.SIDEBAR_BG);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(UITheme.WARNING);
                g2.fillRect(0, getHeight() - 3, getWidth(), 3);
                g2.dispose();
            }
        };
        hdr.setOpaque(false);
        hdr.setPreferredSize(new Dimension(0, 58));
        hdr.setBorder(new EmptyBorder(0, 20, 3, 20));

        JLabel title = new JLabel("Mesa " + mesa.getNumber());
        title.setForeground(Color.WHITE);
        title.setFont(UITheme.h2());

        lblStatus = new JLabel(statusText());
        lblStatus.setForeground(statusColor());
        lblStatus.setFont(UITheme.bold());

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        left.setOpaque(false);
        left.add(title);
        left.add(lblStatus);
        hdr.add(left, BorderLayout.WEST);

        lblTotal = new JLabel(COP.format(pedido.getTotal()));
        lblTotal.setForeground(new Color(134, 239, 172));
        lblTotal.setFont(new Font("Segoe UI", Font.BOLD, 20));
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        right.setOpaque(false);
        JLabel lbl = new JLabel("Total: ");
        lbl.setForeground(new Color(148, 163, 184));
        lbl.setFont(UITheme.bold());
        right.add(lbl);
        right.add(lblTotal);
        hdr.add(right, BorderLayout.EAST);
        return hdr;
    }

    // ── Catálogo ──────────────────────────────────────────────────────────────

    private JPanel buildCatalogPanel() {
        JPanel panel = UITheme.card();
        panel.setLayout(new BorderLayout(0, 8));

        // Búsqueda
        JPanel top = new JPanel(new BorderLayout(8, 0));
        top.setOpaque(false);
        top.setBorder(new EmptyBorder(12, 12, 6, 12));

        JLabel title = new JLabel("Catálogo del Bar");
        title.setFont(UITheme.h3());
        title.setForeground(UITheme.TXT_H);

        txtSearch = UITheme.textField();
        txtSearch.setToolTipText("Buscar producto…");
        txtSearch.addActionListener(e -> loadProducts(txtSearch.getText()));

        JButton btnS = UITheme.btnPrimary("", ImageUtil.getIcon("ic_search.png", 14, 14));
        btnS.setPreferredSize(new Dimension(34, 30));
        btnS.addActionListener(e -> loadProducts(txtSearch.getText()));

        JPanel searchRow = new JPanel(new BorderLayout(4, 0));
        searchRow.setOpaque(false);
        searchRow.add(txtSearch, BorderLayout.CENTER);
        searchRow.add(btnS,      BorderLayout.EAST);

        top.add(title,     BorderLayout.NORTH);
        top.add(searchRow, BorderLayout.SOUTH);
        panel.add(top, BorderLayout.NORTH);

        // Grid de productos
        gridPanel = new JPanel(new WrapLayout(FlowLayout.LEFT, 8, 8));
        gridPanel.setBackground(UITheme.CARD_BG);
        JScrollPane scroll = new JScrollPane(gridPanel);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(UITheme.CARD_BG);
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        panel.add(scroll, BorderLayout.CENTER);

        JLabel hint = new JLabel("  Clic en un producto para agregar al pedido");
        hint.setFont(UITheme.small());
        hint.setForeground(UITheme.TXT_MUTED);
        hint.setBorder(new EmptyBorder(6, 8, 8, 8));
        panel.add(hint, BorderLayout.SOUTH);
        return panel;
    }

    private void loadProducts(String q) {
        allProducts = q == null || q.trim().isEmpty()
                ? prodCtrl.getAll() : prodCtrl.search(q);
        gridPanel.removeAll();
        for (Product p : allProducts) {
            if (p.getStock() > 0) gridPanel.add(productCard(p));
        }
        gridPanel.revalidate();
        gridPanel.repaint();
    }

    private JPanel productCard(Product p) {
        JPanel card = new JPanel(new BorderLayout(0, 4)) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(UITheme.CARD_BG);
                g2.fillRoundRect(0, 0, getWidth()-1, getHeight()-1, 10, 10);
                g2.setColor(UITheme.BORDER);
                g2.drawRoundRect(0, 0, getWidth()-2, getHeight()-2, 10, 10);
                g2.dispose();
                super.paintComponent(g);
            }
            @Override public boolean isOpaque() { return false; }
        };
        card.setPreferredSize(new Dimension(120, 140));
        card.setBorder(new EmptyBorder(8, 8, 8, 8));
        card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        // Imagen
        ImageIcon img = p.hasImage()
                ? ImageUtil.loadProductImage(p.getImagePath(), 80, 60)
                : null;
        if (img == null) img = ImageUtil.productPlaceholder(80, 60);
        JLabel imgLbl = new JLabel(img);
        imgLbl.setHorizontalAlignment(SwingConstants.CENTER);
        card.add(imgLbl, BorderLayout.CENTER);

        // Info
        JPanel info = new JPanel();
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        info.setOpaque(false);
        JLabel nameL = new JLabel("<html><center>" + truncate(p.getName(), 14) + "</center></html>");
        nameL.setFont(UITheme.small());
        nameL.setForeground(UITheme.TXT_BODY);
        nameL.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel priceL = new JLabel(COP.format(p.getPrice()));
        priceL.setFont(new Font("Segoe UI", Font.BOLD, 11));
        priceL.setForeground(UITheme.PRIMARY);
        priceL.setAlignmentX(Component.CENTER_ALIGNMENT);
        info.add(nameL);
        info.add(priceL);
        card.add(info, BorderLayout.SOUTH);

        // Hover effect
        card.addMouseListener(new MouseAdapter() {
            Color normal = UITheme.CARD_BG;
            Color hover  = new Color(239, 246, 255);
            @Override public void mouseEntered(MouseEvent e) { setCardBg(hover, card); }
            @Override public void mouseExited (MouseEvent e) { setCardBg(normal, card); }
            @Override public void mouseClicked(MouseEvent e) { promptAddItem(p); }
        });
        return card;
    }

    private void setCardBg(Color c, JPanel card) {
        // Repinta con el color correcto — el paintComponent lo maneja
        card.repaint();
    }

    private void promptAddItem(Product p) {
        if (pedido.getStatus() == Pedido.Status.CERRADO) {
            JOptionPane.showMessageDialog(this, "El pedido ya está cerrado.", "Atención",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (pedido.getStatus() == Pedido.Status.CUENTA_ENVIADA) {
            int ok = JOptionPane.showConfirmDialog(this,
                    "<html>La cuenta ya fue enviada.<br>¿Desea agregar más ítems y reenviarla?</html>",
                    "Cuenta enviada", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
            if (ok != JOptionPane.YES_OPTION) return;
        }
        String input = JOptionPane.showInputDialog(this,
                "<html><b>" + p.getName() + "</b><br>Precio: " + COP.format(p.getPrice())
                + "<br>Stock disponible: " + p.getStock() + "<br><br>Cantidad:</html>",
                "1");
        if (input == null) return;
        try {
            int qty = Integer.parseInt(input.trim());
            if (qty <= 0) throw new NumberFormatException();
            mesaCtrl.addItem(pedido.getId(), p, qty);
            // Actualizar pedido en memoria
            pedido = mesaCtrl.loadActivePedido(mesa);
            refreshPedido();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Ingrese un número válido.",
                    "Error", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ── Panel de pedido ───────────────────────────────────────────────────────

    private JPanel buildPedidoPanel() {
        JPanel panel = UITheme.card();
        panel.setLayout(new BorderLayout(0, 0));

        JLabel title = new JLabel("Comanda");
        title.setFont(UITheme.h3());
        title.setForeground(UITheme.TXT_H);
        JPanel hdr = new JPanel(new BorderLayout());
        hdr.setOpaque(false);
        hdr.setBorder(new EmptyBorder(12, 16, 8, 16));
        hdr.add(title, BorderLayout.WEST);
        panel.add(hdr, BorderLayout.NORTH);

        // Tabla de ítems
        pedidoModel = new DefaultTableModel(P_COLS, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        pedidoTable = new JTable(pedidoModel);
        UITheme.styleTable(pedidoTable, new Color(180, 83, 9));
        pedidoTable.setRowHeight(32);

        int[] w = {170, 50, 95, 95, 55};
        for (int i = 0; i < w.length; i++)
            pedidoTable.getColumnModel().getColumn(i).setPreferredWidth(w[i]);

        DefaultTableCellRenderer right = new DefaultTableCellRenderer();
        right.setHorizontalAlignment(SwingConstants.RIGHT);
        for (int col : new int[]{1, 2, 3})
            pedidoTable.getColumnModel().getColumn(col).setCellRenderer(right);

        pedidoTable.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) removeSelectedItem();
            }
        });

        JScrollPane scroll = new JScrollPane(pedidoTable);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(UITheme.CARD_BG);
        panel.add(scroll, BorderLayout.CENTER);

        // Footer de acciones
        panel.add(buildActionsFooter(), BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildActionsFooter() {
        JPanel footer = new JPanel(new BorderLayout(0, 8));
        footer.setOpaque(false);
        footer.setBorder(new EmptyBorder(10, 12, 12, 12));

        // Total bar
        JPanel totalBar = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(UITheme.SUCCESS_BG);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
            @Override public boolean isOpaque() { return false; }
        };
        totalBar.setBorder(new EmptyBorder(10, 14, 10, 14));
        JLabel lbl = new JLabel("TOTAL MESA:");
        lbl.setFont(UITheme.bold());
        lbl.setForeground(UITheme.SUCCESS_FG);
        lblTotal = new JLabel(COP.format(pedido.getTotal()));
        lblTotal.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTotal.setForeground(UITheme.SUCCESS);
        totalBar.add(lbl,     BorderLayout.WEST);
        totalBar.add(lblTotal, BorderLayout.EAST);

        // Botones
        JPanel btns = new JPanel(new GridLayout(1, 3, 8, 0));
        btns.setOpaque(false);

        JButton btnCancel = UITheme.btnDanger("Cancelar pedido", ImageUtil.getIcon("ic_delete.png", 14, 14));
        JButton btnBill   = UITheme.btnWarning("Enviar cuenta",  ImageUtil.getIcon("ic_info.png",  14, 14));
        JButton btnPay    = UITheme.btnSuccess("Cobrar y cerrar",ImageUtil.getIcon("ic_save.png",  14, 14));

        btnCancel.addActionListener(e -> cancelPedido());
        btnBill.addActionListener(  e -> sendBill());
        btnPay.addActionListener(   e -> payAndClose());

        btns.add(btnCancel);
        btns.add(btnBill);
        btns.add(btnPay);

        footer.add(totalBar, BorderLayout.NORTH);
        footer.add(btns,     BorderLayout.SOUTH);
        return footer;
    }

    // ── Refresh ───────────────────────────────────────────────────────────────

    private void refreshPedido() {
        pedidoModel.setRowCount(0);
        for (SaleItem item : pedido.getItems()) {
            pedidoModel.addRow(new Object[]{
                item.getProduct().getName(),
                item.getQuantity(),
                COP.format(item.getUnitPrice()),
                COP.format(item.getSubtotal()),
                "✕"
            });
        }
        lblTotal.setText(COP.format(pedido.getTotal()));
        // También actualizar el total del header
        lblStatus.setText(statusText());
        lblStatus.setForeground(statusColor());
    }

    private void removeSelectedItem() {
        int row = pedidoTable.getSelectedRow();
        if (row < 0) return;
        List<SaleItem> items = pedido.getItems();
        if (row < items.size()) {
            SaleItem item = items.get(row);
            int confirm = JOptionPane.showConfirmDialog(this,
                    "¿Quitar " + item.getProduct().getName() + " del pedido?",
                    "Confirmar", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                mesaCtrl.deleteItem(item.getItemId());
                pedido = mesaCtrl.loadActivePedido(mesa);
                refreshPedido();
            }
        }
    }

    // ── Acciones ──────────────────────────────────────────────────────────────

    private void cancelPedido() {
        if (pedido.getItems().isEmpty()) {
            mesaCtrl.cancelPedido(pedido.getId(), mesa.getId());
            dispose();
            return;
        }
        int ok = JOptionPane.showConfirmDialog(this,
                "¿Cancelar el pedido de la Mesa " + mesa.getNumber() + "?\nSe perderán todos los ítems.",
                "Cancelar pedido", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (ok == JOptionPane.YES_OPTION) {
            mesaCtrl.cancelPedido(pedido.getId(), mesa.getId());
            dispose();
        }
    }

    private void sendBill() {
        if (pedido.getItems().isEmpty()) {
            JOptionPane.showMessageDialog(this, "El pedido está vacío.", "Atención",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        mesaCtrl.sendBill(pedido.getId(), mesa.getId());
        pedido.setStatus(Pedido.Status.CUENTA_ENVIADA);
        refreshPedido();
        JOptionPane.showMessageDialog(this,
                "<html><b>Cuenta enviada a la Mesa " + mesa.getNumber() + "</b><br>"
                + "Total: " + COP.format(pedido.getTotal()) + "</html>",
                "Cuenta enviada", JOptionPane.INFORMATION_MESSAGE);
    }

    private void payAndClose() {
        if (pedido.getItems().isEmpty()) {
            JOptionPane.showMessageDialog(this, "El pedido está vacío.", "Atención",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        String[] methods = {"Efectivo", "Tarjeta Débito", "Tarjeta Crédito", "Transferencia", "Nequi"};
        String payment = (String) JOptionPane.showInputDialog(this,
                "<html><b>Cobro de Mesa " + mesa.getNumber() + "</b><br>"
                + "Total: <b>" + COP.format(pedido.getTotal()) + "</b><br><br>Método de pago:</html>",
                "Cobrar pedido", JOptionPane.QUESTION_MESSAGE, null, methods, methods[0]);
        if (payment == null) return;
        try {
            mesaCtrl.closePedido(pedido.getId(), mesa.getId(), payment);
            JOptionPane.showMessageDialog(this,
                    "<html>✅ <b>Mesa " + mesa.getNumber() + " cobrada y liberada</b><br>"
                    + "Total: " + COP.format(pedido.getTotal()) + " — " + payment + "</html>",
                    "Pago registrado", JOptionPane.INFORMATION_MESSAGE);
            dispose();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private String statusText() {
        return switch (pedido.getStatus()) {
            case ABIERTO         -> "● Pedido abierto";
            case CUENTA_ENVIADA  -> "● Cuenta enviada";
            case CERRADO         -> "● Cerrado";
        };
    }

    private Color statusColor() {
        return switch (pedido.getStatus()) {
            case ABIERTO         -> new Color(134, 239, 172);
            case CUENTA_ENVIADA  -> UITheme.WARNING;
            case CERRADO         -> UITheme.TXT_MUTED;
        };
    }

    private String truncate(String s, int max) {
        return s.length() > max ? s.substring(0, max - 1) + "…" : s;
    }

    // ── WrapLayout helper ─────────────────────────────────────────────────────

    static class WrapLayout extends FlowLayout {
        WrapLayout(int align, int hgap, int vgap) { super(align, hgap, vgap); }
        @Override
        public Dimension preferredLayoutSize(Container target) {
            return layoutSize(target, true);
        }
        @Override
        public Dimension minimumLayoutSize(Container target) {
            return layoutSize(target, false);
        }
        private Dimension layoutSize(Container target, boolean preferred) {
            synchronized (target.getTreeLock()) {
                int targetWidth = target.getWidth();
                if (targetWidth == 0) targetWidth = Integer.MAX_VALUE;
                int hgap = getHgap(), vgap = getVgap();
                Insets insets = target.getInsets();
                int maxWidth = targetWidth - (insets.left + insets.right + hgap * 2);
                int rowWidth = 0, rowHeight = 0, height = vgap;
                for (Component c : target.getComponents()) {
                    if (!c.isVisible()) continue;
                    Dimension d = preferred ? c.getPreferredSize() : c.getMinimumSize();
                    if (rowWidth + d.width > maxWidth) {
                        height += rowHeight + vgap;
                        rowWidth = 0; rowHeight = 0;
                    }
                    rowWidth += d.width + hgap;
                    rowHeight = Math.max(rowHeight, d.height);
                }
                height += rowHeight + vgap + insets.top + insets.bottom;
                return new Dimension(targetWidth, height);
            }
        }
    }
}
