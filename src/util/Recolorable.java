package util;

import java.awt.*;
import java.awt.image.BufferedImage;

public interface Recolorable {
    default BufferedImage recolor(BufferedImage image, Color newColor) {
        BufferedImage result = new BufferedImage(image.getWidth(), image.getHeight(), BufferedImage.TYPE_INT_ARGB);

        for (int y = 0; y < image.getHeight(); y++) {
            for (int x = 0; x < image.getWidth(); x++) {
                int pixel = image.getRGB(x, y);
                int alpha = (pixel >> 24) & 0xFF;

                if (alpha > 0) {
                    // mezclar color original con el nuevo
                    int r = (pixel >> 16) & 0xFF;
                    int g = (pixel >> 8) & 0xFF;
                    int b = pixel & 0xFF;

                    float t = newColor.getAlpha() / 255f; // 0.0 a 1.0
                    int nr = (int)(r * (1 - t) + newColor.getRed()   * t);
                    int ng = (int)(g * (1 - t) + newColor.getGreen() * t);
                    int nb = (int)(b * (1 - t) + newColor.getBlue()  * t);

                    result.setRGB(x, y, (alpha << 24) | (nr << 16) | (ng << 8) | nb);
                }
                // transparente → no se toca
            }
        }
        return result;
    }

    default BufferedImage damageRecolor(BufferedImage image) {
        return recolor(image, new Color(255, 20, 0, 130));
    }

}
