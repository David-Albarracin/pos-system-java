package pos.system.java.dao;

import pos.system.java.model.Product;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

public class ProductDAO {

    private static final List<Product> products = new ArrayList<>();
    private static final AtomicInteger idGen = new AtomicInteger(1);

    public static Product save(Product product) {
        if (product.getId() == 0) {
            product.setId(idGen.getAndIncrement());
            products.add(product);
        } else {
            update(product);
        }
        return product;
    }

    public static List<Product> findAll() {
        return new ArrayList<>(products);
    }

    public static Optional<Product> findById(int id) {
        return products.stream().filter(p -> p.getId() == id).findFirst();
    }

    public static List<Product> search(String query) {
        if (query == null || query.trim().isEmpty()) return findAll();
        String lower = query.toLowerCase().trim();
        return products.stream()
                .filter(p -> p.getName().toLowerCase().contains(lower)
                        || p.getBarcode().toLowerCase().contains(lower)
                        || p.getCategory().getName().toLowerCase().contains(lower))
                .collect(Collectors.toList());
    }

    public static void update(Product product) {
        for (int i = 0; i < products.size(); i++) {
            if (products.get(i).getId() == product.getId()) {
                products.set(i, product);
                return;
            }
        }
    }

    public static void delete(int id) {
        products.removeIf(p -> p.getId() == id);
    }

    public static int countTotal() {
        return products.size();
    }

    public static long countLowStock(int threshold) {
        return products.stream().filter(p -> p.getStock() <= threshold).count();
    }
}
