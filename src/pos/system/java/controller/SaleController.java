package pos.system.java.controller;

import pos.system.java.dao.ProductDAO;
import pos.system.java.dao.SaleDAO;
import pos.system.java.model.Sale;
import pos.system.java.model.SaleItem;

import java.util.List;

public class SaleController {

    public Sale complete(Sale sale) {
        if (sale.getItems().isEmpty()) {
            throw new IllegalStateException("La venta no tiene productos agregados.");
        }

        for (SaleItem item : sale.getItems()) {
            ProductDAO.findById(item.getProduct().getId()).ifPresent(p -> {
                if (p.getStock() < item.getQuantity()) {
                    throw new IllegalStateException(
                            "Stock insuficiente para: " + p.getName()
                            + " (disponible: " + p.getStock() + ")");
                }
                p.setStock(p.getStock() - item.getQuantity());
                ProductDAO.update(p);
            });
        }

        return SaleDAO.save(sale);
    }

    public List<Sale> getAll() {
        return SaleDAO.findAll();
    }
}
