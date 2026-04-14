package pos.system.java.controller;

import pos.system.java.dao.ProductDAO;
import pos.system.java.model.Product;

import java.util.List;
import java.util.Optional;

public class ProductController {

    public Product create(Product product) {
        validate(product);
        return ProductDAO.save(product);
    }

    public List<Product> getAll() {
        return ProductDAO.findAll();
    }

    public List<Product> search(String query) {
        return ProductDAO.search(query);
    }

    public Optional<Product> getById(int id) {
        return ProductDAO.findById(id);
    }

    public void update(Product product) {
        validate(product);
        ProductDAO.update(product);
    }

    public void delete(int id) {
        ProductDAO.delete(id);
    }

    private void validate(Product product) {
        if (product.getName() == null || product.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del producto es obligatorio.");
        }
        if (product.getPrice() == null || product.getPrice().doubleValue() <= 0) {
            throw new IllegalArgumentException("El precio debe ser mayor a cero.");
        }
        if (product.getStock() < 0) {
            throw new IllegalArgumentException("El stock no puede ser negativo.");
        }
        if (product.getBarcode() == null || product.getBarcode().trim().isEmpty()) {
            throw new IllegalArgumentException("El código de barras es obligatorio.");
        }
    }
}
