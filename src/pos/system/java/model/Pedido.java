package pos.system.java.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Comanda (pedido) asociada a una mesa del bar. */
public class Pedido {

    public enum Status { ABIERTO, CUENTA_ENVIADA, CERRADO }

    private int           id;
    private int           mesaId;
    private int           mesaNumber;
    private LocalDateTime openTime;
    private LocalDateTime closeTime;   // null si no está cerrado
    private List<SaleItem> items;
    private Status        status;
    private String        notes;

    // ── Constructor para pedidos nuevos ───────────────────────────────────────

    public Pedido(int id, int mesaId, int mesaNumber, LocalDateTime openTime) {
        this.id         = id;
        this.mesaId     = mesaId;
        this.mesaNumber = mesaNumber;
        this.openTime   = openTime;
        this.items      = new ArrayList<>();
        this.status     = Status.ABIERTO;
        this.notes      = "";
    }

    // ── Constructor completo (desde BD) ───────────────────────────────────────

    public Pedido(int id, int mesaId, int mesaNumber, LocalDateTime openTime,
                  LocalDateTime closeTime, List<SaleItem> items, Status status, String notes) {
        this.id         = id;
        this.mesaId     = mesaId;
        this.mesaNumber = mesaNumber;
        this.openTime   = openTime;
        this.closeTime  = closeTime;
        this.items      = items != null ? items : new ArrayList<>();
        this.status     = status;
        this.notes      = notes != null ? notes : "";
    }

    // ── Gestión de ítems ──────────────────────────────────────────────────────

    /** Agrega cantidad al producto; si ya existe, suma. */
    public void addItem(Product product, int quantity) {
        for (SaleItem item : items) {
            if (item.getProduct().getId() == product.getId()) {
                item.setQuantity(item.getQuantity() + quantity);
                return;
            }
        }
        items.add(new SaleItem(product, quantity));
    }

    public void removeItem(SaleItem item) { items.remove(item); }

    public BigDecimal getTotal() {
        return items.stream()
                .map(SaleItem::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    // ── Getters / Setters ─────────────────────────────────────────────────────

    public int           getId()           { return id; }
    public void          setId(int id)     { this.id = id; }

    public int           getMesaId()              { return mesaId; }
    public void          setMesaId(int mesaId)    { this.mesaId = mesaId; }

    public int           getMesaNumber()                   { return mesaNumber; }
    public void          setMesaNumber(int mesaNumber)     { this.mesaNumber = mesaNumber; }

    public LocalDateTime getOpenTime()               { return openTime; }
    public void          setOpenTime(LocalDateTime t){ this.openTime = t; }

    public LocalDateTime getCloseTime()                { return closeTime; }
    public void          setCloseTime(LocalDateTime t) { this.closeTime = t; }

    public List<SaleItem> getItems()  { return items; }
    public void setItems(List<SaleItem> items) { this.items = items; }

    public Status        getStatus()           { return status; }
    public void          setStatus(Status s)   { this.status = s; }

    public String        getNotes()             { return notes; }
    public void          setNotes(String notes) { this.notes = notes; }

    @Override
    public String toString() { return "Pedido #" + id + " — Mesa " + mesaNumber; }
}
