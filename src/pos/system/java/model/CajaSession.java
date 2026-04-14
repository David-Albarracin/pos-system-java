package pos.system.java.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Sesión de apertura/cierre de caja. */
public class CajaSession {

    public enum Status { ABIERTA, CERRADA }

    private int           id;
    private LocalDateTime openTime;
    private LocalDateTime closeTime;       // null si ABIERTA
    private BigDecimal    openingAmount;
    private BigDecimal    closingAmount;   // null si ABIERTA
    private BigDecimal    totalSales;
    private int           salesCount;
    private Status        status;

    public CajaSession(int id, LocalDateTime openTime, LocalDateTime closeTime,
                       BigDecimal openingAmount, BigDecimal closingAmount,
                       BigDecimal totalSales, int salesCount, Status status) {
        this.id            = id;
        this.openTime      = openTime;
        this.closeTime     = closeTime;
        this.openingAmount = openingAmount;
        this.closingAmount = closingAmount;
        this.totalSales    = totalSales;
        this.salesCount    = salesCount;
        this.status        = status;
    }

    public int           getId()            { return id; }
    public void          setId(int id)      { this.id = id; }

    public LocalDateTime getOpenTime()           { return openTime; }
    public void          setOpenTime(LocalDateTime t) { this.openTime = t; }

    public LocalDateTime getCloseTime()           { return closeTime; }
    public void          setCloseTime(LocalDateTime t) { this.closeTime = t; }

    public BigDecimal    getOpeningAmount()                  { return openingAmount; }
    public void          setOpeningAmount(BigDecimal a)      { this.openingAmount = a; }

    public BigDecimal    getClosingAmount()                  { return closingAmount; }
    public void          setClosingAmount(BigDecimal a)      { this.closingAmount = a; }

    public BigDecimal    getTotalSales()                     { return totalSales; }
    public void          setTotalSales(BigDecimal t)         { this.totalSales = t; }

    public int           getSalesCount()                     { return salesCount; }
    public void          setSalesCount(int c)                { this.salesCount = c; }

    public Status        getStatus()                         { return status; }
    public void          setStatus(Status s)                 { this.status = s; }

    /** Dinero esperado en caja al cerrar = apertura + ventas. */
    public BigDecimal    getExpectedAmount() {
        return openingAmount.add(totalSales);
    }
}
