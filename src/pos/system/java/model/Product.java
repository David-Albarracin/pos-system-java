package pos.system.java.model;

import java.math.BigDecimal;

public class Product {

    private int        id;
    private String     name;
    private String     description;
    private BigDecimal price;
    private int        stock;
    private Category   category;
    private String     barcode;
    private String     imagePath;   // nombre de archivo en ~/Documents/PosSystem/images/

    // ── Constructores ─────────────────────────────────────────────────────────

    /** Constructor completo (con imagen). */
    public Product(int id, String name, String description,
                   BigDecimal price, int stock, Category category,
                   String barcode, String imagePath) {
        this.id          = id;
        this.name        = name;
        this.description = description;
        this.price       = price;
        this.stock       = stock;
        this.category    = category;
        this.barcode     = barcode;
        this.imagePath   = imagePath != null ? imagePath : "";
    }

    /** Constructor retrocompatible (sin imagen). */
    public Product(int id, String name, String description,
                   BigDecimal price, int stock, Category category, String barcode) {
        this(id, name, description, price, stock, category, barcode, "");
    }

    // ── Getters / Setters ─────────────────────────────────────────────────────

    public int        getId()           { return id; }
    public void       setId(int id)     { this.id = id; }

    public String     getName()          { return name; }
    public void       setName(String n)  { this.name = n; }

    public String     getDescription()         { return description; }
    public void       setDescription(String d) { this.description = d; }

    public BigDecimal getPrice()            { return price; }
    public void       setPrice(BigDecimal p){ this.price = p; }

    public int        getStock()           { return stock; }
    public void       setStock(int s)      { this.stock = s; }

    public Category   getCategory()             { return category; }
    public void       setCategory(Category cat) { this.category = cat; }

    public String     getBarcode()          { return barcode; }
    public void       setBarcode(String b)  { this.barcode = b; }

    public String     getImagePath()           { return imagePath != null ? imagePath : ""; }
    public void       setImagePath(String img) { this.imagePath = img != null ? img : ""; }

    public boolean    hasImage() { return imagePath != null && !imagePath.trim().isEmpty(); }

    @Override
    public String toString() { return name; }
}
