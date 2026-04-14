package pos.system.java.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Sale {

    private int id;
    private LocalDateTime date;
    private List<SaleItem> items;
    private String customerName;
    private String paymentMethod;

    public Sale() {
        this.items = new ArrayList<>();
        this.date = LocalDateTime.now();
        this.customerName = "Cliente General";
        this.paymentMethod = "Efectivo";
    }

    public Sale(int id, LocalDateTime date, List<SaleItem> items,
                String customerName, String paymentMethod) {
        this.id = id;
        this.date = date;
        this.items = items;
        this.customerName = customerName;
        this.paymentMethod = paymentMethod;
    }

    public BigDecimal getTotal() {
        return items.stream()
                .map(SaleItem::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public void addItem(Product product, int quantity) {
        for (SaleItem existing : items) {
            if (existing.getProduct().getId() == product.getId()) {
                existing.setQuantity(existing.getQuantity() + quantity);
                return;
            }
        }
        items.add(new SaleItem(product, quantity));
    }

    public void removeItem(SaleItem item) {
        items.remove(item);
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public LocalDateTime getDate() { return date; }
    public void setDate(LocalDateTime date) { this.date = date; }

    public List<SaleItem> getItems() { return items; }

    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }

    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }
}
