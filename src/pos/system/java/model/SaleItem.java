package pos.system.java.model;

import java.math.BigDecimal;

public class SaleItem {

    private int        itemId;   // ID de pedido_items (0 si no es de pedido)
    private Product    product;
    private int        quantity;
    private BigDecimal unitPrice;

    public SaleItem(Product product, int quantity) {
        this.product   = product;
        this.quantity  = quantity;
        this.unitPrice = product.getPrice();
    }

    public BigDecimal getSubtotal() {
        return unitPrice.multiply(BigDecimal.valueOf(quantity));
    }

    public int        getItemId()            { return itemId; }
    public void       setItemId(int id)      { this.itemId = id; }

    public Product    getProduct()           { return product; }
    public int        getQuantity()          { return quantity; }
    public void       setQuantity(int q)     { this.quantity = q; }
    public BigDecimal getUnitPrice()         { return unitPrice; }
    public void       setUnitPrice(BigDecimal p) { this.unitPrice = p; }
}
