package util;

import main.GamePanel;
import tiles.Tiles;
import tiles.states.TileStateContext;
import tiles.states.models.TileModel;
import tiles.states.models.TileModels;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.InputStream;

public class GameImages {
    public static BufferedImage[] breaking = new BufferedImage[5];
    public static BufferedImage breaking0 = breakingSetup(0);
    public static BufferedImage breaking1 = breakingSetup(1);
    public static BufferedImage breaking2 = breakingSetup(2);
    public static BufferedImage breaking3 = breakingSetup(3);
    public static BufferedImage breaking4 = breakingSetup(4);

    public static BufferedImage left_click = setup("left_click", 50);
    public static BufferedImage right_click = setup("right_click", 50);
    public static BufferedImage q_letter = setup("q_letter", 50);

    public static BufferedImage craftingButton = setup("craft_button", 70);
    public static BufferedImage disabledCraftingButton = translucentSetup("craft_button");
    public static BufferedImage pressedCraftingButton = setup("craft_button_pressed", 70);

    public static BufferedImage arrow_left = setup("arrow_left", 30);
    public static BufferedImage arrow_right = setup("arrow_right", 30);

    public static BufferedImage world_background = setStone();

    public static BufferedImage[] how_to_play = new BufferedImage[5];
    public static BufferedImage htp1 = howToPlaySetup("first", 0);
    public static BufferedImage htp2 = howToPlaySetup("second", 1);
    public static BufferedImage htp3 = howToPlaySetup("third", 2);
    public static BufferedImage htp4 = howToPlaySetup("fourth", 3);
    //public static BufferedImage htp5 = howToPlaySetup("fifth", 4);

    private static BufferedImage setStone() {
        BufferedImage raw = TileModels.STONE.getImage(new TileStateContext(Tiles.STONE));
        BufferedImage result = new BufferedImage(GamePanel.tileSize, GamePanel.tileSize, Transparency.TRANSLUCENT);
        Graphics2D g2 = result.createGraphics();
        g2.drawImage(raw, 0, 0, GamePanel.tileSize, GamePanel.tileSize, null);
        g2.setColor(new Color(0, 0, 0, 180));
        g2.fillRect(0, 0, GamePanel.tileSize, GamePanel.tileSize);
        return result;
    }

    private static BufferedImage howToPlaySetup(String type, int index) {
        BufferedImage scaled = new BufferedImage(640, 338, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2 = scaled.createGraphics();

        String location = "how_to_play/images/" + type + ".png";

        InputStream is = TileModel.class.getClassLoader().getResourceAsStream(location);

        if (is == null) {
            System.err.println("Image location resource not found → " + location);
            return null;
        }
        try {
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            g2.drawImage(ImageIO.read(is), 0, 0, 640, 338, null);
            g2.dispose();
            how_to_play[index] = scaled;
        } catch (Exception e) {
            System.out.println("Can't load Image: " + location);
        }

        return scaled;
    }

    private static BufferedImage breakingSetup(int type) {
        BufferedImage scaled = new BufferedImage(32, 32, Transparency.TRANSLUCENT);
        Graphics2D g2 = scaled.createGraphics();

        String location = "util/images/breaking_" + type + ".png";

        InputStream is = TileModel.class.getClassLoader().getResourceAsStream(location);

        if (is == null) {
            System.err.println("Image location resource not found → " + location);
            return null;
        }
        try {
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.6f));
            g2.drawImage(ImageIO.read(is), 0, 0, 32, 32, null);
            g2.dispose();
            breaking[type] = scaled;
        } catch (Exception e) {
            System.out.println("Can't load Image: " + location);
        }

        return scaled;
    }

    private static BufferedImage translucentSetup(String name) {
        BufferedImage scaled = new BufferedImage(70, 70, Transparency.TRANSLUCENT);
        Graphics2D g2 = scaled.createGraphics();
        String location = "util/images/" + name + ".png";

        InputStream is = TileModel.class.getClassLoader().getResourceAsStream(location);

        if (is == null) {
            System.err.println("Image location resource not found → " + location);
            return null;
        }
        try {
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.4f));
            g2.drawImage(ImageIO.read(is), 0, 0, 70, 70, null);
            g2.dispose();

        } catch (Exception e) {
            System.out.println("Can't load Image: " + location);
        }

        return scaled;
    }


    private static BufferedImage setup(String name, int size) {
        BufferedImage scaled = new BufferedImage(size, size, Transparency.TRANSLUCENT);
        Graphics2D g2 = scaled.createGraphics();
        String location = "util/images/" + name + ".png";

        InputStream is = TileModel.class.getClassLoader().getResourceAsStream(location);

        if (is == null) {
            System.err.println("Image location resource not found → " + location);
            return null;
        }
        try {
            g2.drawImage(ImageIO.read(is), 0, 0, size, size, null);
            g2.dispose();

        } catch (Exception e) {
            System.out.println("Can't load Image: " + location);
        }

        return scaled;
    }

    public static BufferedImage getBreakingImage(int imageId) {
        return breaking[imageId];
    }
}
