package pos.system.java;

import pos.system.java.dao.ProductDAO;
import pos.system.java.model.Category;
import pos.system.java.model.Product;
import pos.system.java.view.MainFrame;

import javax.swing.*;
import java.math.BigDecimal;

/**
 * Sistema POS — Punto de Venta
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
        loadSampleData();

        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });
    }

    private static void configureLookAndFeel() {
        try {
            // Nimbus provides a modern, cleaner look on all platforms
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    // Adjust Nimbus default colors to reduce visual conflicts
                    UIManager.put("nimbusBase", new java.awt.Color(21, 101, 192));
                    UIManager.put("nimbusBlueGrey", new java.awt.Color(63, 81, 181));
                    UIManager.put("control", new java.awt.Color(245, 247, 250));
                    return;
                }
            }
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // Fallback to Metal LAF — no action needed
        }
    }

    private static void loadSampleData() {
        Category electronics = new Category(1, "Electrónica");
        Category food        = new Category(2, "Alimentos");
        Category drinks      = new Category(3, "Bebidas");
        Category stationery  = new Category(4, "Papelería");
        Category home        = new Category(5, "Hogar");

        ProductDAO.save(new Product(0, "Laptop HP 15.6\"",
                "Procesador Intel Core i5, 8GB RAM, 256GB SSD",
                new BigDecimal("1850000"), 8, electronics, "LAP-001"));

        ProductDAO.save(new Product(0, "Mouse Inalámbrico Logitech",
                "Mouse óptico 2.4GHz, alcance 10m",
                new BigDecimal("55000"), 30, electronics, "MOU-001"));

        ProductDAO.save(new Product(0, "Teclado USB Genius",
                "Teclado multimedia en español",
                new BigDecimal("35000"), 20, electronics, "TEC-001"));

        ProductDAO.save(new Product(0, "Auriculares Bluetooth JBL",
                "Sonido premium, batería 20h",
                new BigDecimal("120000"), 15, electronics, "AUR-001"));

        ProductDAO.save(new Product(0, "Gaseosa Cola 1.5L",
                "Bebida gaseosa sabor cola",
                new BigDecimal("6500"), 100, drinks, "BEB-001"));

        ProductDAO.save(new Product(0, "Agua Cristal 600ml",
                "Agua purificada sin gas",
                new BigDecimal("2500"), 150, drinks, "BEB-002"));

        ProductDAO.save(new Product(0, "Jugo Hit Mango 500ml",
                "Jugo de fruta natural",
                new BigDecimal("4200"), 80, drinks, "BEB-003"));

        ProductDAO.save(new Product(0, "Arroz Diana 1kg",
                "Arroz blanco de primera calidad",
                new BigDecimal("5800"), 60, food, "ALI-001"));

        ProductDAO.save(new Product(0, "Pan Integral Bimbo",
                "Pan de molde integral 450g",
                new BigDecimal("7200"), 40, food, "ALI-002"));

        ProductDAO.save(new Product(0, "Cuaderno Norma 100 hojas",
                "Cuaderno universitario, pasta dura",
                new BigDecimal("8500"), 50, stationery, "PAP-001"));

        ProductDAO.save(new Product(0, "Esfero BIC Cristal x12",
                "Pack de 12 esferos azules",
                new BigDecimal("12000"), 25, stationery, "PAP-002"));

        ProductDAO.save(new Product(0, "Bombillo LED 9W",
                "Luz blanca, bajo consumo energético",
                new BigDecimal("9800"), 3, home, "HOG-001")); // stock bajo para demo
    }
}
