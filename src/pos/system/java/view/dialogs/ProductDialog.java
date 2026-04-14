package pos.system.java.view.dialogs;

import pos.system.java.model.Category;
import pos.system.java.model.Product;
import pos.system.java.util.ImageUtil;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

public class ProductDialog extends JDialog {

    private static final Color PRIMARY   = new Color(21, 101, 192);
    private static final Color SUCCESS   = new Color(46, 125, 50);
    private static final Color DANGER    = new Color(183, 28, 28);
    private static final Color FIELD_BG  = new Color(250, 250, 250);
    private static final Color LABEL_FG  = new Color(55, 71, 79);

    private final List<Category> categories = Arrays.asList(
            new Category(1, "Electrónica"),
            new Category(2, "Alimentos"),
            new Category(3, "Bebidas"),
            new Category(4, "Ropa"),
            new Category(5, "Hogar"),
            new Category(6, "Papelería"),
            new Category(7, "Otros")
    );

    private JTextField txtName;
    private JTextField txtBarcode;
    private JTextField txtDescription;
    private JTextField txtPrice;
    private JSpinner spnStock;
    private JComboBox<Category> cmbCategory;

    private Product result;

    public ProductDialog(Frame parent, String title, Product existing) {
        super(parent, title, true);
        setSize(480, 440);
        setLocationRelativeTo(parent);
        setResizable(false);
        initComponents(existing);
    }

    private void initComponents(Product existing) {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Color.WHITE);

        // Header
        JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 12));
        header.setBackground(PRIMARY);
        JLabel lblTitle = new JLabel(getTitle());
        lblTitle.setForeground(Color.WHITE);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        header.add(lblTitle);
        root.add(header, BorderLayout.NORTH);

        // Form
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setBorder(new EmptyBorder(20, 25, 10, 25));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(6, 4, 6, 4);

        txtName        = styledField();
        txtBarcode     = styledField();
        txtDescription = styledField();
        txtPrice       = styledField();
        spnStock       = new JSpinner(new SpinnerNumberModel(0, 0, 999999, 1));
        spnStock.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        cmbCategory    = new JComboBox<>(categories.toArray(new Category[0]));
        cmbCategory.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        if (existing != null) {
            txtName.setText(existing.getName());
            txtBarcode.setText(existing.getBarcode());
            txtDescription.setText(existing.getDescription());
            txtPrice.setText(existing.getPrice().toPlainString());
            spnStock.setValue(existing.getStock());
            categories.stream()
                    .filter(c -> c.getId() == existing.getCategory().getId())
                    .findFirst().ifPresent(cmbCategory::setSelectedItem);
        }

        int row = 0;
        addFormRow(form, gbc, row++, "Nombre *",       txtName);
        addFormRow(form, gbc, row++, "Código de barras *", txtBarcode);
        addFormRow(form, gbc, row++, "Descripción",    txtDescription);
        addFormRow(form, gbc, row++, "Precio (COP) *", txtPrice);
        addFormRow(form, gbc, row++, "Stock *",        spnStock);
        addFormRow(form, gbc, row,   "Categoría",      cmbCategory);

        root.add(form, BorderLayout.CENTER);

        // Buttons
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 12));
        btnPanel.setBackground(new Color(245, 245, 245));
        btnPanel.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(224, 224, 224)));

        JButton btnCancel = new JButton("Cancelar", ImageUtil.getIcon("cancel.png", 16, 16));
        styleButton(btnCancel, DANGER);
        btnCancel.addActionListener(e -> dispose());

        JButton btnSave = new JButton("Guardar", ImageUtil.getIcon("save.png", 16, 16));
        styleButton(btnSave, SUCCESS);
        btnSave.addActionListener(e -> onSave(existing));

        btnPanel.add(btnCancel);
        btnPanel.add(btnSave);
        root.add(btnPanel, BorderLayout.SOUTH);

        setContentPane(root);
        getRootPane().setDefaultButton(btnSave);
    }

    private void addFormRow(JPanel form, GridBagConstraints gbc, int row,
                            String label, JComponent field) {
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0.3;
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lbl.setForeground(LABEL_FG);
        form.add(lbl, gbc);
        gbc.gridx = 1; gbc.weightx = 0.7;
        form.add(field, gbc);
    }

    private JTextField styledField() {
        JTextField f = new JTextField();
        f.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        f.setBackground(FIELD_BG);
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(189, 189, 189)),
                BorderFactory.createEmptyBorder(5, 8, 5, 8)));
        return f;
    }

    private void styleButton(JButton btn, Color color) {
        btn.setBackground(color);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(130, 34));
    }

    private void onSave(Product existing) {
        try {
            String name = txtName.getText().trim();
            String barcode = txtBarcode.getText().trim();
            String desc = txtDescription.getText().trim();
            String priceText = txtPrice.getText().trim().replace(",", ".");
            int stock = (Integer) spnStock.getValue();
            Category cat = (Category) cmbCategory.getSelectedItem();

            if (name.isEmpty()) throw new IllegalArgumentException("El nombre es obligatorio.");
            if (barcode.isEmpty()) throw new IllegalArgumentException("El código de barras es obligatorio.");
            if (priceText.isEmpty()) throw new IllegalArgumentException("El precio es obligatorio.");

            BigDecimal price = new BigDecimal(priceText);
            if (price.doubleValue() <= 0) throw new IllegalArgumentException("El precio debe ser mayor a 0.");

            int id = (existing != null) ? existing.getId() : 0;
            result = new Product(id, name, desc, price, stock, cat, barcode);
            dispose();

        } catch (NumberFormatException ex) {
            showError("El precio debe ser un número válido. Ej: 15000.50");
        } catch (IllegalArgumentException ex) {
            showError(ex.getMessage());
        }
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error de validación",
                JOptionPane.ERROR_MESSAGE);
    }

    public Product getResult() { return result; }
}
