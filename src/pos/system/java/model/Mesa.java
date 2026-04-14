package pos.system.java.model;

public class Mesa {

    public enum Status { LIBRE, OCUPADA, CUENTA_PENDIENTE }

    private int     id;
    private int     number;
    private int     capacity;
    private Status  status;
    private Integer activePedidoId;   // null cuando LIBRE

    public Mesa(int id, int number, int capacity, Status status, Integer activePedidoId) {
        this.id             = id;
        this.number         = number;
        this.capacity       = capacity;
        this.status         = status;
        this.activePedidoId = activePedidoId;
    }

    public int     getId()             { return id; }
    public void    setId(int id)       { this.id = id; }

    public int     getNumber()            { return number; }
    public void    setNumber(int number)  { this.number = number; }

    public int     getCapacity()             { return capacity; }
    public void    setCapacity(int capacity) { this.capacity = capacity; }

    public Status  getStatus()             { return status; }
    public void    setStatus(Status s)     { this.status = s; }

    public Integer getActivePedidoId()               { return activePedidoId; }
    public void    setActivePedidoId(Integer pid)    { this.activePedidoId = pid; }

    /** Etiqueta corta para mostrar en UI. */
    public String  getLabel()  { return "Mesa " + number; }

    @Override
    public String toString() { return getLabel(); }
}
