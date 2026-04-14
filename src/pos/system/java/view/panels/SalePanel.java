package pos.system.java.view.panels;

import pos.system.java.controller.ProductController;
import pos.system.java.controller.SaleController;
import pos.system.java.model.Product;
import pos.system.java.model.Sale;
import pos.system.java.model.SaleItem;
import pos.system.java.util.ImageUtil;
import pos.system.java.view.MainFrame;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.*;
import java.awt.*;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class SalePanel extends JPanel {

    private static final Color PRIMARY  = new Color(21, 101, 192);
    private static final Color SUCCESS  = new Color(46, 125, 50);
    private static final Color DANGER   = new Color(183, 28, 28);
    private static final NumberFormat COP = NumberFormat.getCurrencyInstance(new Locale("es", "CO"));

    private final MainFrame mainFrame;
    private final ProductController productCtrl = new ProductController();
    private final SaleController saleCtrl = new SaleController();

    private Sale currentSale = new Sale();

    // Product search panel
    private JTextField txtSearchProduct;
    private JTable productTable;
    private DefaultTableModel productModel;

    // Cart panel
    private JTable cartTable;
    private DefaultTableModel cartModel;
    private JLabel lblTotal;
    private JTextField txtCustomer;
    private JComboBox<String> cmbPayment;

    private static final String[] PROD_COLS = {"ID", "Nombre", "Precio", "Stock"};
    private static final String[] CART_COLS = {"Producto", "Cant.", "Precio Unit.", "Subtotal", ""};

    public SalePanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        setBackground(new Color(245, 247, 250));
        setLayout(new BorderLayout());
        initComponents();
    }

    private void initComponents() {
        add(createTitleBar(), BorderLayout.NORTH);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,
                createProductSearchPanel(), createCartPanel());
        split.setDividerLocation(440);
        split.setDividerSize(6);
        split.setBorder(null);
        split.setResizeWeight(0.4);

        JPanel center = new JPanel(new BorderLayout());
        center.setOpaque(false);
        center.setBorder(new EmptyBorder(16, 16, 16, 16));
        center.add(split, BorderLayout.CENTER);

        add(center, BorderLayout.CENTER);
        loadAllProducts();
    }

    private JPanel createTitleBar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 14));
        bar.setBackground(Color.WHITE);
        bar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(224, 224, 224)));
        JLabel lbl = new JLabel("Nueva Venta");
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lbl.setForeground(new Color(33, 33, 33));
        bar.add(lbl);
        return bar;
    }

    private JPanel createProductSearchPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(224, 224, 224)),
                new EmptyBorder(12, 12, 12, 12)));

        JLabel lbl = new JLabel("Catálogo de Productos");
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lbl.setForeground(PRIMARY);

        // Search bar
        JPanel searchRow = new JPanel(new BorderLayout(6, 0));
        searchRow.setOpaque(false);
        txtSearchProduct = new JTextField();
        txtSearchProduct.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtSearchProduct.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(189, 189, 189)),
                BorderFactory.createEmptyBorder(5, 8, 5, 8)));
        txtSearchProduct.setToolTipText("Buscar producto...");
        txtSearchProduct.addActionListener(e -> filterProducts());

        JButton btnFilter = new JButton(ImageUtil.getIcon("search.png", 16, 16));
        btnFilter.setBackground(PRIMARY);
        btnFilter.setBorderPainted(false);
        btnFilter.setFocusPainted(false);
        btnFilter.setPreferredSize(new Dimension(36, 34));
        btnFilter.addActionListener(e -> filterProducts());

        searchRow.add(txtSearchProduct, BorderLayout.CENTER);
        searchRow.add(btnFilter, BorderLayout.EAST);

        // Products table
        productModel = new DefaultTableModel(PROD_COLS, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        productTable = new JTable(productModel);
        styleProductTable();

        JScrollPane scroll = new JScrollPane(productTable);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(224, 224, 224)));

        // Add to cart button
        JButton btnAdd = new JButton("Agregar al Carrito", ImageUtil.getIcon("add.png", 16, 16));
        btnAdd.setBackground(SUCCESS);
        btnAdd.setForeground(Color.WHITE);
        btnAdd.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnAdd.setBorderPainted(false);
        btnAdd.setFocusPainted(false);
        btnAdd.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnAdd.setPreferredSize(new Dimension(0, 38));
        btnAdd.addActionListener(e -> addToCart());

        // Double click to add
        productTable.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) addToCart();
            }
        });

        JPanel top = new JPanel(new BorderLayout(0, 8));
        top.setOpaque(false);
        top.add(lbl, BorderLayout.NORTH);
        top.add(searchRow, BorderLayout.CENTER);

        panel.add(top, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);
        panel.add(btnAdd, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel createCartPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(224, 224, 224)),
                new EmptyBorder(12, 12, 12, 12)));

        JLabel lbl = new JLabel("Carrito de Venta");
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lbl.setForeground(PRIMARY);

        // Cart table
        cartModel = new DefaultTableModel(CART_COLS, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        cartTable = new JTable(cartModel);
        styleCartTable();

        JScrollPane scroll = new JScrollPane(cartTable);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(224, 224, 224)));

        // Customer and payment info
        JPanel infoPanel = new JPanel(new GridLayout(4, 2, 8, 6));
        infoPanel.setOpaque(false);
        infoPanel.setBorder(new EmptyBorder(10, 0, 10, 0));

        txtCustomer = new JTextField("Cliente General");
        txtCustomer.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtCustomer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(189, 189, 189)),
                BorderFactory.createEmptyBorder(4, 8, 4, 8)));

        cmbPayment = new JComboBox<>(new String[]{"Efectivo", "Tarjeta Débito", "Tarjeta Crédito", "Transferencia", "Nequi"});
        cmbPayment.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        addInfoRow(infoPanel, "Cliente:", txtCustomer);
        addInfoRow(infoPanel, "Método de Pago:", cmbPayment);

        // Total
        lblTotal = new JLabel("$0");
        lblTotal.setFont(new Font("Segoe UI", Font.BOLD, 28));
        lblTotal.setForeground(new Color(27, 94, 32));

        JPanel totalPanel = new JPanel(new BorderLayout());
        totalPanel.setBackground(new Color(232, 245, 233));
        totalPanel.setBorder(new EmptyBorder(10, 12, 10, 12));
        JLabel lblTotalLbl = new JLabel("TOTAL A PAGAR:");
        lblTotalLbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblTotalLbl.setForeground(new Color(75, 160, 75));
        totalPanel.add(lblTotalLbl, BorderLayout.WEST);
        totalPanel.add(lblTotal, BorderLayout.EAST);

        // Action buttons
        JPanel btnRow = new JPanel(new GridLayout(1, 2, 8, 0));
        btnRow.setOpaque(false);

        JButton btnRemove = new JButton("Quitar ítem", ImageUtil.getIcon("delete.png", 16, 16));
        styleActionBtn(btnRemove, DANGER);
        btnRemove.addActionListener(e -> removeFromCart());

        JButton btnConfirm = new JButton("Confirmar Venta", ImageUtil.getIcon("save.png", 16, 16));
        styleActionBtn(btnConfirm, SUCCESS);
        btnConfirm.addActionListener(e -> confirmSale());

        JButton btnClear = new JButton("Limpiar Carrito", ImageUtil.getIcon("cancel.png", 16, 16));
        styleActionBtn(btnClear, new Color(117, 117, 117));
        btnClear.addActionListener(e -> clearCart());

        JPanel allBtns = new JPanel(new GridLayout(2, 1, 0, 6));
        allBtns.setOpaque(false);
        allBtns.add(btnRow);
        btnRow.add(btnRemove);
        btnRow.add(btnConfirm);
        allBtns.add(btnClear);

        JPanel south = new JPanel(new BorderLayout(0, 8));
        south.setOpaque(false);
        south.add(infoPanel, BorderLayout.NORTH);
        south.add(totalPanel, BorderLayout.CENTER);
        south.add(allBtns, BorderLayout.SOUTH);

        panel.add(lbl, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);
        panel.add(south, BorderLayout.SOUTH);
        return panel;
    }

    private void addInfoRow(JPanel panel, String label, JComponent field) {
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lbl.setForeground(new Color(96, 125, 139));
        panel.add(lbl);
        panel.add(field);
    }

    private void styleActionBtn(JButton btn, Color color) {
        btn.setBackground(color);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(0, 38));
        btn.setIconTextGap(6);
    }

    private void styleProductTable() {
        productTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        productTable.setRowHeight(28);
        productTable.setShowHorizontalLines(true);
        productTable.setShowVerticalLines(false);
        productTable.setGridColor(new Color(238, 238, 238));
        productTable.setSelectionBackground(new Color(187, 222, 251));

        JTableHeader h = productTable.getTableHeader();
        h.setFont(new Font("Segoe UI", Font.BOLD, 12));
        h.setBackground(PRIMARY);
        h.setForeground(Color.WHITE);
        h.setReorderingAllowed(false);

        int[] w = {40, 180, 100, 60};
        for (int i = 0; i < w.length; i++)
            productTable.getColumnModel().getColumn(i).setPreferredWidth(w[i]);
    }

    private void styleCartTable() {
        cartTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        cartTable.setRowHeight(30);
        cartTable.setShowHorizontalLines(true);
        cartTable.setShowVerticalLines(false);
        cartTable.setGridColor(new Color(238, 238, 238));
        cartTable.setSelectionBackground(new Color(187, 222, 251));

        JTableHeader h = cartTable.getTableHeader();
        h.setFont(new Font("Segoe UI", Font.BOLD, 12));
        h.setBackground(new Color(46, 125, 50));
        h.setForeground(Color.WHITE);
        h.setReorderingAllowed(false);

        int[] w = {160, 50, 100, 100, 60};
        for (int i = 0; i < w.length; i++)
            cartTable.getColumnModel().getColumn(i).setPreferredWidth(w[i]);
    }

    private void loadAllProducts() {
        productModel.setRowCount(0);
        for (Product p : productCtrl.getAll()) {
            if (p.getStock() > 0) {
                productModel.addRow(new Object[]{p.getId(), p.getName(),
                        COP.format(p.getPrice()), p.getStock()});
            }
        }
    }

    private void filterProducts() {
        String q = txtSearchProduct.getText().trim();
        productModel.setRowCount(0);
        List<Product> results = productCtrl.search(q);
        for (Product p : results) {
            if (p.getStock() > 0) {
                productModel.addRow(new Object[]{p.getId(), p.getName(),
                        COP.format(p.getPrice()), p.getStock()});
            }
        }
    }

    private void addToCart() {
        int row = productTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Seleccione un producto del catálogo.",
                    "Atención", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int id = (Integer) productModel.getValueAt(row, 0);
        productCtrl.getById(id).ifPresent(product -> {
            String input = JOptionPane.showInputDialog(this,
                    "Cantidad a agregar para:\n" + product.getName()
                    + "\n(Stock disponible: " + product.getStock() + ")",
                    "Cantidad", JOptionPane.QUESTION_MESSAGE);
            if (input == null) return;
            try {
                int qty = Integer.parseInt(input.trim());
                if (qty <= 0) throw new NumberFormatException();
                if (qty > product.getStock()) {
                    JOptionPane.showMessageDialog(this,
                            "Stock insuficiente. Disponible: " + product.getStock(),
                            "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                currentSale.addItem(product, qty);
                refreshCart();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Ingrese una cantidad válida mayor a 0.",
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
    }

    private void removeFromCart() {
        int row = cartTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Seleccione un ítem del carrito.",
                    "Atención", JOptionPane.WARNING_MESSAGE);
            return;
        }
        SaleItem item = currentSale.getItems().get(row);
        currentSale.removeItem(item);
        refreshCart();
    }

    private void confirmSale() {
        if (currentSale.getItems().isEmpty()) {
            JOptionPane.showMessageDialog(this, "El carrito está vacío.",
                    "Atención", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String customer = txtCustomer.getText().trim();
        if (customer.isEmpty()) customer = "Cliente General";
        currentSale.setCustomerName(customer);
        currentSale.setPaymentMethod((String) cmbPayment.getSelectedItem());

        BigDecimal total = currentSale.getTotal();
        int confirm = JOptionPane.showConfirmDialog(this,
                "¿Confirmar venta por " + COP.format(total) + "?\n"
                + "Cliente: " + customer + "\n"
                + "Pago: " + currentSale.getPaymentMethod(),
                "Confirmar Venta", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                saleCtrl.complete(currentSale);
                JOptionPane.showMessageDialog(this,
                        "Venta registrada exitosamente.\nTotal: " + COP.format(total),
                        "Venta Completada", JOptionPane.INFORMATION_MESSAGE);
                clearCart();
                loadAllProducts();
            } catch (IllegalStateException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void clearCart() {
        currentSale = new Sale();
        refreshCart();
    }

    private void refreshCart() {
        cartModel.setRowCount(0);
        for (SaleItem item : currentSale.getItems()) {
            cartModel.addRow(new Object[]{
                item.getProduct().getName(),
                item.getQuantity(),
                COP.format(item.getUnitPrice()),
                COP.format(item.getSubtotal()),
                "✕"
            });
        }
        lblTotal.setText(COP.format(currentSale.getTotal()));
    }
}
