package pos.system.java.util;

import pos.system.java.dao.DatabaseManager;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.nio.file.*;
import java.util.UUID;

public final class ImageUtil {

    private static final String ICONS_PATH = "/pos/system/java/resources/icons/";

    private ImageUtil() {}

    // ── Iconos del sistema (classpath) ────────────────────────────────────────

    public static ImageIcon getIcon(String filename) {
        return getIcon(filename, 20, 20);
    }

    public static ImageIcon getIcon(String filename, int w, int h) {
        URL url = ImageUtil.class.getResource(ICONS_PATH + filename);
        if (url == null) return null;
        try {
            Image img = new ImageIcon(url).getImage().getScaledInstance(w, h, Image.SCALE_SMOOTH);
            return new ImageIcon(img);
        } catch (Exception e) {
            return null;
        }
    }

    // ── Imágenes de productos (~/Documents/PosSystem/images/) ────────────────

    /**
     * Carga la imagen de un producto. Retorna null si no existe.
     */
    public static ImageIcon loadProductImage(String filename, int w, int h) {
        if (filename == null || filename.trim().isEmpty()) return null;
        Path path = Paths.get(DatabaseManager.IMAGES_DIR, filename);
        if (!Files.exists(path)) return null;
        try {
            BufferedImage img = ImageIO.read(path.toFile());
            if (img == null) return null;
            return new ImageIcon(img.getScaledInstance(w, h, Image.SCALE_SMOOTH));
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * Copia una imagen al directorio de imágenes de productos.
     * @return nombre del archivo destino (para guardar en BD)
     */
    public static String copyProductImage(File sourceFile) throws IOException {
        String ext = getExtension(sourceFile.getName());
        String destName = UUID.randomUUID().toString().replace("-", "").substring(0, 16) + "." + ext;
        Path dest = Paths.get(DatabaseManager.IMAGES_DIR, destName);
        Files.copy(sourceFile.toPath(), dest, StandardCopyOption.REPLACE_EXISTING);
        return destName;
    }

    /**
     * Genera un placeholder gráfico para productos sin imagen.
     */
    public static ImageIcon productPlaceholder(int w, int h) {
        ImageIcon ic = getIcon("ic_products.png", w, h);
        if (ic != null) return ic;
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(new Color(241, 245, 249));
        g2.fillRoundRect(0, 0, w - 1, h - 1, 10, 10);
        g2.setColor(new Color(148, 163, 184));
        g2.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        String txt = "SIN IMG";
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(txt, (w - fm.stringWidth(txt)) / 2, h / 2 + 4);
        g2.dispose();
        return new ImageIcon(img);
    }

    // ── Helper ────────────────────────────────────────────────────────────────

    private static String getExtension(String filename) {
        int dot = filename.lastIndexOf('.');
        return dot >= 0 ? filename.substring(dot + 1).toLowerCase() : "png";
    }
}
