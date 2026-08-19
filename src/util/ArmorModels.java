package util;

import items.ArmorType;
import main.GamePanel;
import tiles.states.models.TileModel;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

public class ArmorModels {

    public static List<ArmorModel> models = new ArrayList<>();

    public static ArmorModel HELMET_DOWN = create("helmet_down", EntityModelType.DOWN, ArmorType.HELMET);
    public static ArmorModel HELMET_UP = create("helmet_up", EntityModelType.UP, ArmorType.HELMET);
    public static ArmorModel HELMET_LEFT = create("helmet_side", EntityModelType.LEFT, ArmorType.HELMET);
    public static ArmorModel HELMET_RIGHT = createMirrored("helmet_side", EntityModelType.RIGHT, ArmorType.HELMET);

    public static ArmorModel CHESTPLATE_UP_1 = create("chestplate_vertical_1", EntityModelType.UP_1, ArmorType.CHESTPLATE);
    public static ArmorModel CHESTPLATE_UP_2 = create("chestplate_vertical_2", EntityModelType.UP_2, ArmorType.CHESTPLATE);
    public static ArmorModel CHESTPLATE_DOWN_1 = create("chestplate_vertical_1", EntityModelType.DOWN_1, ArmorType.CHESTPLATE);
    public static ArmorModel CHESTPLATE_DOWN_2 = create("chestplate_vertical_2", EntityModelType.DOWN_2, ArmorType.CHESTPLATE);
    public static ArmorModel CHESTPLATE_LEFT_1 = create("chestplate_side_1", EntityModelType.LEFT_1, ArmorType.CHESTPLATE);
    public static ArmorModel CHESTPLATE_LEFT_2 = create("chestplate_side_2", EntityModelType.LEFT_2, ArmorType.CHESTPLATE);
    public static ArmorModel CHESTPLATE_RIGHT_1 = createMirrored("chestplate_side_1", EntityModelType.RIGHT_1, ArmorType.CHESTPLATE);
    public static ArmorModel CHESTPLATE_RIGHT_2 = createMirrored("chestplate_side_2", EntityModelType.RIGHT_2, ArmorType.CHESTPLATE);

    public static ArmorModel LEGS_UP_1 = create("legs_vertical_1", EntityModelType.UP_1, ArmorType.LEGS);
    public static ArmorModel LEGS_UP_2 = create("legs_vertical_2", EntityModelType.UP_2, ArmorType.LEGS);
    public static ArmorModel LEGS_DOWN_1 = create("legs_vertical_1", EntityModelType.DOWN_1, ArmorType.LEGS);
    public static ArmorModel LEGS_DOWN_2 = create("legs_vertical_2", EntityModelType.DOWN_2, ArmorType.LEGS);
    public static ArmorModel LEGS_LEFT_1 = create("legs_side_1", EntityModelType.LEFT_1, ArmorType.LEGS);
    public static ArmorModel LEGS_LEFT_2 = create("legs_side_2", EntityModelType.LEFT_2, ArmorType.LEGS);
    public static ArmorModel LEGS_RIGHT_1 = createMirrored("legs_side_1", EntityModelType.RIGHT_1, ArmorType.LEGS);
    public static ArmorModel LEGS_RIGHT_2 = createMirrored("legs_side_2", EntityModelType.RIGHT_2, ArmorType.LEGS);


    private static ArmorModel create(String name, EntityModelType modelType, ArmorType armorType) {
        ArmorModel newModel = new ArmorModel(setup(name), modelType, armorType);
        models.add(newModel);
        return newModel;
    }
    private static ArmorModel createMirrored(String name, EntityModelType modelType, ArmorType armorType) {
        ArmorModel newModel = new ArmorModel(mirrorLRSetup(name), modelType, armorType);
        models.add(newModel);
        return newModel;
    }

    protected static BufferedImage setup(String name) {
        BufferedImage scaled = new BufferedImage(GamePanel.tileSize, GamePanel.tileSize, Transparency.TRANSLUCENT);
        Graphics2D g2 = scaled.createGraphics();
        if (name == null) {
            System.err.println("Image location is null");
            return null;
        }

        InputStream is = TileModel.class.getClassLoader().getResourceAsStream("armor_models/" + name + ".png");

        if (is == null) {
            System.err.println("Image location resource not found → " + "armor_models/" + name + ".png");
            return null;
        }

        try {
            g2.drawImage(ImageIO.read(is), 0, 0, GamePanel.tileSize, GamePanel.tileSize, null);
        } catch (Exception e) {
            System.out.println("Can't load Image: " + "armor_models/" + name + ".png");
        }

        return scaled;
    }

    protected static BufferedImage mirrorLRSetup(String name) {
        BufferedImage scaled = new BufferedImage(GamePanel.tileSize, GamePanel.tileSize, Transparency.TRANSLUCENT);
        Graphics2D g2 = scaled.createGraphics();
        if (name == null) {
            System.err.println("Image location is null");
            return null;
        }

        InputStream is = TileModel.class.getClassLoader().getResourceAsStream("armor_models/" + name + ".png");

        if (is == null) {
            System.err.println("Image location resource not found → " + "armor_models/" + name + ".png");
            return null;
        }

        try {
            AffineTransform at = new AffineTransform();
            at.translate(scaled.getWidth(), 0);
            at.scale(-1, 1);
            g2.setTransform(at);
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
            g2.drawImage(ImageIO.read(is), 0, 0, GamePanel.tileSize, GamePanel.tileSize, null);
            g2.dispose();
        } catch (Exception e) {
            System.out.println("Can't load Image: " + "armor_models/" + name + ".png");
        }

        return scaled;
    }

}
