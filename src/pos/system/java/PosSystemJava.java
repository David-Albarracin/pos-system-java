package pos.system.java;

import pos.system.java.dao.DatabaseManager;
import pos.system.java.dao.MesaDAO;
import pos.system.java.dao.ProductDAO;
import pos.system.java.model.Category;
import pos.system.java.model.Mesa;
import pos.system.java.model.Product;
import pos.system.java.view.MainFrame;

import javax.swing.*;
import java.math.BigDecimal;

/**
 * Bar POS — Sistema de Punto de Venta para Bar
 * Unidades Tecnológicas de Santander (UTS) — Grupo E194
 * Programación Orientada a Objetos — 2026
 *
 * Integrantes:
 *   Edgar Benjamin David Albarracin Sanabria
 *   Jonatan David Herrera Angarita
 *
 * Instructor: Carlos Adolfo Beltran Castro
 */
public class PosSystemJava {

    public static void main(String[] args) {
        configureLookAndFeel();

        // Inicializar BD (crea archivo y tablas si no existen)
        DatabaseManager.getInstance();

        // Cargar datos de muestra la primera vez
        if (ProductDAO.countTotal() == 0) {
            loadBarProducts();
        }

        // Crear mesas por defecto si no existen
        if (MesaDAO.findAll().isEmpty()) {
            loadDefaultMesas(8);
        }

        // Cerrar BD al salir
        Runtime.getRuntime().addShutdownHook(new Thread(() ->
                DatabaseManager.getInstance().close()));

        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });
    }

    // ── Look & Feel ───────────────────────────────────────────────────────────

    private static void configureLookAndFeel() {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    UIManager.put("nimbusBase",     new java.awt.Color(21, 101, 192));
                    UIManager.put("nimbusBlueGrey", new java.awt.Color(63, 81, 181));
                    UIManager.put("control",        new java.awt.Color(245, 247, 250));
                    return;
                }
            }
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}
    }

    // ── Datos de muestra — Bar ────────────────────────────────────────────────

    private static void loadBarProducts() {
        Category cervezas  = new Category(1, "Cervezas");
        Category licores   = new Category(2, "Licores");
        Category cocteles  = new Category(3, "Cocteles");
        Category noAlc     = new Category(4, "Bebidas No Alcohólicas");
        Category snacks    = new Category(5, "Snacks / Picada");
        Category comida    = new Category(6, "Comida");
        Category otros     = new Category(7, "Otros");

        // Cervezas
        ProductDAO.save(new Product(0, "Cerveza Club Colombia 330ml",
                "Lager premium colombiana",
                new BigDecimal("5000"), 120, cervezas, "CRV-001"));
        ProductDAO.save(new Product(0, "Cerveza Águila 330ml",
                "Lager colombiana",
                new BigDecimal("4500"), 150, cervezas, "CRV-002"));
        ProductDAO.save(new Product(0, "Cerveza Heineken 330ml",
                "Lager holandesa importada",
                new BigDecimal("8000"), 60, cervezas, "CRV-003"));
        ProductDAO.save(new Product(0, "Cerveza Corona 330ml",
                "Lager mexicana, servir con limón",
                new BigDecimal("8500"), 50, cervezas, "CRV-004"));
        ProductDAO.save(new Product(0, "Cerveza Artesanal IPA 500ml",
                "India Pale Ale con aroma cítrico",
                new BigDecimal("14000"), 30, cervezas, "CRV-005"));

        // Licores
        ProductDAO.save(new Product(0, "Aguardiente Antioqueño 750ml",
                "Aguardiente sin azúcar",
                new BigDecimal("28000"), 20, licores, "LIC-001"));
        ProductDAO.save(new Product(0, "Ron Medellín Añejo 750ml",
                "Ron añejo colombiano",
                new BigDecimal("45000"), 15, licores, "LIC-002"));
        ProductDAO.save(new Product(0, "Tequila José Cuervo 750ml",
                "Tequila plata",
                new BigDecimal("52000"), 10, licores, "LIC-003"));
        ProductDAO.save(new Product(0, "Whisky Old Parr 750ml",
                "Scotch Whisky 12 años",
                new BigDecimal("95000"), 8, licores, "LIC-004"));
        ProductDAO.save(new Product(0, "Vodka Absolut 750ml",
                "Vodka sueco premium",
                new BigDecimal("60000"), 12, licores, "LIC-005"));
        ProductDAO.save(new Product(0, "Copa de Vino Tinto",
                "Vino tinto de la casa",
                new BigDecimal("15000"), 50, licores, "LIC-006"));

        // Cocteles
        ProductDAO.save(new Product(0, "Cuba Libre",
                "Ron, Coca-Cola y limón",
                new BigDecimal("16000"), 999, cocteles, "COC-001"));
        ProductDAO.save(new Product(0, "Mojito",
                "Ron blanco, hierbabuena, limón y azúcar",
                new BigDecimal("18000"), 999, cocteles, "COC-002"));
        ProductDAO.save(new Product(0, "Margarita",
                "Tequila, triple sec y limón",
                new BigDecimal("20000"), 999, cocteles, "COC-003"));
        ProductDAO.save(new Product(0, "Gin Tonic",
                "Gin con agua tónica y limón",
                new BigDecimal("18000"), 999, cocteles, "COC-004"));
        ProductDAO.save(new Product(0, "Daiquiri de Fresa",
                "Ron, fresa y limón",
                new BigDecimal("20000"), 999, cocteles, "COC-005"));

        // Bebidas No Alcohólicas
        ProductDAO.save(new Product(0, "Coca-Cola 350ml",
                "Gaseosa de cola",
                new BigDecimal("4000"), 80, noAlc, "NOA-001"));
        ProductDAO.save(new Product(0, "Agua Cristal 600ml",
                "Agua purificada sin gas",
                new BigDecimal("3000"), 100, noAlc, "NOA-002"));
        ProductDAO.save(new Product(0, "Jugo Natural 400ml",
                "Jugo de naranja o maracuyá",
                new BigDecimal("8000"), 40, noAlc, "NOA-003"));
        ProductDAO.save(new Product(0, "Red Bull 250ml",
                "Bebida energizante",
                new BigDecimal("9000"), 30, noAlc, "NOA-004"));

        // Snacks / Picada
        ProductDAO.save(new Product(0, "Patacones con Hogao",
                "Plátano verde frito con salsa",
                new BigDecimal("12000"), 999, snacks, "SNK-001"));
        ProductDAO.save(new Product(0, "Alitas de Pollo x6",
                "Alitas BBQ o picantes",
                new BigDecimal("22000"), 999, snacks, "SNK-002"));
        ProductDAO.save(new Product(0, "Papas a la Francesa",
                "Papas fritas con salsas",
                new BigDecimal("10000"), 999, snacks, "SNK-003"));
        ProductDAO.save(new Product(0, "Tabla de Quesos",
                "Tabla de quesos y embutidos",
                new BigDecimal("35000"), 999, snacks, "SNK-004"));
        ProductDAO.save(new Product(0, "Nachos con Guacamole",
                "Tortillas con guacamole y queso",
                new BigDecimal("18000"), 999, snacks, "SNK-005"));

        // Comida
        ProductDAO.save(new Product(0, "Hamburguesa Clásica",
                "Carne, queso, lechuga y tomate",
                new BigDecimal("28000"), 999, comida, "COM-001"));
        ProductDAO.save(new Product(0, "Hot Dog Especial",
                "Salchicha con toppings del bar",
                new BigDecimal("16000"), 999, comida, "COM-002"));
        ProductDAO.save(new Product(0, "Bandeja del Bar",
                "Carne, chicharrón, frijoles y arroz",
                new BigDecimal("35000"), 999, comida, "COM-003"));
    }

    // ── Mesas por defecto ─────────────────────────────────────────────────────

    private static void loadDefaultMesas(int count) {
        // Capacidades variadas para el bar
        int[] capacidades = {2, 2, 4, 4, 4, 6, 6, 8};
        for (int i = 1; i <= count; i++) {
            int cap = i <= capacidades.length ? capacidades[i - 1] : 4;
            MesaDAO.save(new Mesa(0, i, cap, Mesa.Status.LIBRE, null));
        }
    }
}
