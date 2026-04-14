package pos.system.java.util;

import javax.swing.*;
import java.awt.*;
import java.net.URL;

public class ImageUtil {

    private static final String BASE_PATH = "/pos/system/java/resources/icons/";

    public static ImageIcon getIcon(String filename) {
        return getIcon(filename, 20, 20);
    }

    public static ImageIcon getIcon(String filename, int width, int height) {
        URL url = ImageUtil.class.getResource(BASE_PATH + filename);
        if (url == null) return null;
        Image img = new ImageIcon(url).getImage().getScaledInstance(width, height, Image.SCALE_SMOOTH);
        return new ImageIcon(img);
    }
}
