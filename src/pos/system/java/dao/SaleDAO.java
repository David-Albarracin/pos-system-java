package pos.system.java.dao;

import pos.system.java.model.Sale;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

public class SaleDAO {

    private static final List<Sale> sales = new ArrayList<>();
    private static final AtomicInteger idGen = new AtomicInteger(1);

    public static Sale save(Sale sale) {
        sale.setId(idGen.getAndIncrement());
        sales.add(sale);
        return sale;
    }

    public static List<Sale> findAll() {
        List<Sale> result = new ArrayList<>(sales);
        Collections.sort(result, (a, b) -> b.getDate().compareTo(a.getDate()));
        return result;
    }

    public static Optional<Sale> findById(int id) {
        return sales.stream().filter(s -> s.getId() == id).findFirst();
    }

    public static List<Sale> findByDate(LocalDate date) {
        return sales.stream()
                .filter(s -> s.getDate().toLocalDate().equals(date))
                .collect(Collectors.toList());
    }

    public static BigDecimal getTodayRevenue() {
        return findByDate(LocalDate.now()).stream()
                .map(Sale::getTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public static int getTodaySalesCount() {
        return findByDate(LocalDate.now()).size();
    }

    public static int countTotal() {
        return sales.size();
    }
}
