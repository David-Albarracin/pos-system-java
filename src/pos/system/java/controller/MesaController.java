package pos.system.java.controller;

import pos.system.java.dao.MesaDAO;
import pos.system.java.dao.PedidoDAO;
import pos.system.java.model.Mesa;
import pos.system.java.model.Pedido;
import pos.system.java.model.Product;
import pos.system.java.model.Sale;

import java.sql.SQLException;
import java.util.List;

public class MesaController {

    public List<Mesa> getAll() {
        return MesaDAO.findAll();
    }

    public Mesa save(Mesa mesa) {
        return MesaDAO.save(mesa);
    }

    public void delete(int mesaId) {
        Mesa.Status status = MesaDAO.findById(mesaId)
                .map(Mesa::getStatus).orElse(Mesa.Status.LIBRE);
        if (status != Mesa.Status.LIBRE) {
            throw new IllegalStateException("Solo se pueden eliminar mesas que estén libres.");
        }
        MesaDAO.delete(mesaId);
    }

    /** Abre un pedido nuevo en la mesa. La mesa debe estar LIBRE. */
    public Pedido openPedido(Mesa mesa) {
        if (mesa.getStatus() != Mesa.Status.LIBRE) {
            throw new IllegalStateException("La mesa ya tiene un pedido activo.");
        }
        return PedidoDAO.create(mesa);
    }

    /** Carga el pedido activo de una mesa. Usa fallback por mesa_id si no hay activePedidoId. */
    public Pedido loadActivePedido(Mesa mesa) {
        // Primero intentar con el ID directo (ruta normal)
        if (mesa.getActivePedidoId() != null) {
            return PedidoDAO.findById(mesa.getActivePedidoId())
                    .orElseGet(() ->
                        PedidoDAO.findActiveByMesaId(mesa.getId())
                                .orElseThrow(() -> new IllegalStateException("Pedido no encontrado."))
                    );
        }
        // Fallback: buscar por mesa_id (recuperación de estado inconsistente)
        return PedidoDAO.findActiveByMesaId(mesa.getId())
                .orElseThrow(() -> new IllegalStateException(
                        "La mesa no tiene un pedido activo. Estado inconsistente — use 'Actualizar'."));
    }

    /** Agrega un producto al pedido de la mesa. */
    public void addItem(int pedidoId, Product product, int quantity) {
        if (quantity <= 0) throw new IllegalArgumentException("La cantidad debe ser mayor a cero.");
        PedidoDAO.addItem(pedidoId, product, quantity);
    }

    /** Actualiza la cantidad de un ítem (0 = eliminar). */
    public void updateItemQty(int itemId, int quantity) {
        PedidoDAO.updateItemQty(itemId, quantity);
    }

    /** Elimina un ítem del pedido. */
    public void deleteItem(int itemId) {
        PedidoDAO.deleteItem(itemId);
    }

    /** Envía la cuenta a la mesa (visual: mesa pasa a CUENTA_PENDIENTE). */
    public void sendBill(int pedidoId, int mesaId) {
        PedidoDAO.sendBill(pedidoId, mesaId);
    }

    /** Cierra el pedido, crea la venta y libera la mesa. */
    public Sale closePedido(int pedidoId, int mesaId, String paymentMethod) {
        try {
            return PedidoDAO.closeAndCreateSale(pedidoId, mesaId, paymentMethod);
        } catch (SQLException e) {
            throw new RuntimeException("Error al cerrar pedido: " + e.getMessage(), e);
        }
    }

    /** Cancela el pedido sin crear venta y libera la mesa. */
    public void cancelPedido(int pedidoId, int mesaId) {
        PedidoDAO.cancelPedido(pedidoId, mesaId);
    }
}
