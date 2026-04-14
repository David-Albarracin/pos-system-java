package pos.system.java.view.dialogs;

import pos.system.java.model.Category;
import pos.system.java.model.Product;
import pos.system.java.util.ImageUtil;
import pos.system.java.util.UITheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.io.File;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

public class ProductDialog extends JDialog {

    private static final List<Category> CATEGORIES = Arrays.asList(
            new Category(1, "Cervezas"),
            new Category(2, "Licores"),
            new Category(3, "Cocteles"),
            new Category(4, "Bebidas No Alcohólicas"),
            new Category(5, "Snacks / Picada"),
            new Category(6, "Comida"),
            new Category(7, "Otros")
    );

    private JTextField txtName, txtBarcode, txtDescription, txtPrice;
    private JSpinner   spnStock;
    private JComboBox<Category> cmbCategory;
    private JLabel     imgPreview;
    private String     selectedImagePath = "";   // Nombre de archivo en IMAGES_DIR

    private Product result;

    public ProductDialog(Frame parent, String title, Product existing) {
        super(parent, title, true);
        setSize(520, 560);
        setLocationRelativeTo(parent);
        setResizable(false);
        initComponents(existing);
    }

    private void initComponents(Product existing) {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UITheme.CARD_BG);

        // ── Header ──
        JPanel header = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(existing == null ? UITheme.SUCCESS : UITheme.WARNING);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        header.setPreferredSize(new Dimension(0, 56));
        header.setBorder(new EmptyBorder(0, 20, 0, 20));

        JLabel lblTitle = new JLabel(getTitle());
        lblTitle.setForeground(Color.WHITE);
        lblTitle.setFont(UITheme.h2());

        String sub = existing == null
                ? "Complete los datos del nuevo producto"
                : "Modifique los campos necesarios";
        JLabel lblSub = new JLabel(sub);
        lblSub.setForeground(new Color(255, 255, 255, 200));
        lblSub.setFont(UITheme.small());

        JPanel titleStack = new JPanel();
        titleStack.setLayout(new BoxLayout(titleStack, BoxLayout.Y_AXIS));
        titleStack.setOpaque(false);
        titleStack.add(Box.createVerticalGlue());
        titleStack.add(lblTitle);
        titleStack.add(lblSub);
        titleStack.add(Box.createVerticalGlue());
        header.add(titleStack, BorderLayout.CENTER);

        ImageIcon hdrIc = ImageUtil.getIcon(existing == null ? "ic_add.png" : "ic_edit.png", 24, 24);
        if (hdrIc != null) header.add(new JLabel(hdrIc), BorderLayout.EAST);
        root.add(header, BorderLayout.NORTH);

        // ── Form ──
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(UITheme.CARD_BG);
        form.setBorder(new EmptyBorder(16, 28, 8, 28));

        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(4, 4, 4, 4);

        txtName        = UITheme.textField();
        txtBarcode     = UITheme.textField();
        txtDescription = UITheme.textField();
        txtPrice       = UITheme.textField();
        spnStock       = new JSpinner(new SpinnerNumberModel(0, 0, 999999, 1));
        spnStock.setFont(UITheme.body());
        ((JSpinner.DefaultEditor) spnStock.getEditor()).getTextField()
                .setBorder(new EmptyBorder(6, 10, 6, 10));
        cmbCategory = new JComboBox<>(CATEGORIES.toArray(new Category[0]));
        cmbCategory.setFont(UITheme.body());

        if (existing != null) {
            txtName.setText(existing.getName());
            txtBarcode.setText(existing.getBarcode());
            txtDescription.setText(existing.getDescription());
            txtPrice.setText(existing.getPrice().toPlainString());
            spnStock.setValue(existing.getStock());
            CATEGORIES.stream()
                    .filter(c -> c.getId() == existing.getCategory().getId())
                    .findFirst().ifPresent(cmbCategory::setSelectedItem);
            selectedImagePath = existing.getImagePath();
        }

        int row = 0;
        addRow(form, g, row++, "Nombre del Producto *",  txtName);
        addRow(form, g, row++, "Código *",               txtBarcode);
        addRow(form, g, row++, "Descripción",            txtDescription);
        addRow(form, g, row++, "Precio (COP) *",         txtPrice);
        addRow(form, g, row++, "Stock *",                spnStock);
        addRow(form, g, row++, "Categoría",              cmbCategory);
        addRow(form, g, row,   "Imagen",                 buildImagePicker());

        root.add(form, BorderLayout.CENTER);

        // ── Footer ──
        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(UITheme.DIVIDER);
        footer.setBorder(new EmptyBorder(10, 20, 10, 20));

        JLabel req = new JLabel("* Campos obligatorios");
        req.setFont(UITheme.small());
        req.setForeground(UITheme.TXT_MUTED);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        btnRow.setOpaque(false);

        JButton btnCancel = UITheme.btnGray("Cancelar", ImageUtil.getIcon("ic_cancel.png", 14, 14));
        JButton btnSave   = UITheme.btn("Guardar", ImageUtil.getIcon("ic_save.png", 14, 14),
                existing == null ? UITheme.SUCCESS : UITheme.WARNING,
                existing == null ? UITheme.SUCCESS_H : UITheme.WARNING_H);

        btnCancel.setPreferredSize(new Dimension(110, 34));
        btnSave.setPreferredSize(new Dimension(140, 34));

        btnCancel.addActionListener(e -> dispose());
        btnSave.addActionListener(  e -> onSave(existing));

        btnRow.add(btnCancel);
        btnRow.add(btnSave);
        footer.add(req,    BorderLayout.WEST);
        footer.add(btnRow, BorderLayout.EAST);
        root.add(footer, BorderLayout.SOUTH);

        setContentPane(root);
        getRootPane().setDefaultButton(btnSave);
    }

    // ── Image picker ──────────────────────────────────────────────────────────

    private JPanel buildImagePicker() {
        JPanel row = new JPanel(new BorderLayout(8, 0));
        row.setOpaque(false);

        imgPreview = new JLabel();
        imgPreview.setPreferredSize(new Dimension(48, 48));
        imgPreview.setBorder(BorderFactory.createLineBorder(UITheme.BORDER));
        imgPreview.setHorizontalAlignment(SwingConstants.CENTER);
        updatePreview();

        JButton btnChoose = UITheme.btnGray("Elegir imagen", ImageUtil.getIcon("ic_products.png", 14, 14));
        btnChoose.setPreferredSize(new Dimension(140, 34));
        btnChoose.addActionListener(e -> chooseImage());

        JButton btnClear = UITheme.btnDanger("✕", null);
        btnClear.setPreferredSize(new Dimension(34, 34));
        btnClear.setToolTipText("Quitar imagen");
        btnClear.addActionListener(e -> { selectedImagePath = ""; updatePreview(); });

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        btns.setOpaque(false);
        btns.add(btnChoose);
        btns.add(btnClear);

        row.add(imgPreview, BorderLayout.WEST);
        row.add(btns,       BorderLayout.CENTER);
        return row;
    }

    private void chooseImage() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Seleccionar imagen del producto");
        chooser.setFileFilter(new FileNameExtensionFilter("Imágenes (JPG, PNG, GIF)", "jpg","jpeg","png","gif"));
        chooser.setAcceptAllFileFilterUsed(false);
        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return;
        File selected = chooser.getSelectedFile();
        try {
            selectedImagePath = ImageUtil.copyProductImage(selected);
            updatePreview();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error al copiar imagen: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updatePreview() {
        if (selectedImagePath != null && !selectedImagePath.isEmpty()) {
            ImageIcon ic = ImageUtil.loadProductImage(selectedImagePath, 44, 44);
            imgPreview.setIcon(ic != null ? ic : ImageUtil.productPlaceholder(44, 44));
        } else {
            imgPreview.setIcon(ImageUtil.productPlaceholder(44, 44));
        }
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private void addRow(JPanel form, GridBagConstraints g,
                        int row, String label, JComponent field) {
        g.gridx = 0; g.gridy = row; g.weightx = 0.35;
        JLabel l = new JLabel(label);
        l.setFont(UITheme.bold());
        l.setForeground(UITheme.TXT_BODY);
        form.add(l, g);
        g.gridx = 1; g.weightx = 0.65;
        form.add(field, g);
    }

    private void onSave(Product existing) {
        try {
            String name    = txtName.getText().trim();
            String barcode = txtBarcode.getText().trim();
            String desc    = txtDescription.getText().trim();
            String priceS  = txtPrice.getText().trim().replace(",", ".");
            int    stock   = (Integer) spnStock.getValue();
            Category cat   = (Category) cmbCategory.getSelectedItem();

            if (name.isEmpty())    throw new IllegalArgumentException("El nombre es obligatorio.");
            if (barcode.isEmpty()) throw new IllegalArgumentException("El código es obligatorio.");
            if (priceS.isEmpty())  throw new IllegalArgumentException("El precio es obligatorio.");

            BigDecimal price = new BigDecimal(priceS);
            if (price.doubleValue() <= 0)
                throw new IllegalArgumentException("El precio debe ser mayor a cero.");

            int id = (existing != null) ? existing.getId() : 0;
            result = new Product(id, name, desc, price, stock, cat, barcode, selectedImagePath);
            dispose();

        } catch (NumberFormatException e) {
            error("El precio debe ser un número válido. Ej: 15000.50");
        } catch (IllegalArgumentException e) {
            error(e.getMessage());
        }
    }

    private void error(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error de validación", JOptionPane.ERROR_MESSAGE);
    }

    public Product getResult() { return result; }
}
