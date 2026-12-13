package items;

import util.CubeIsoRenderer;
import main.Registry;
import tiles.states.models.TileModel;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

public class ItemTextureLoader {
    public static final Map<Item, BufferedImage> textures = new HashMap<>();

    public static BufferedImage NULL = load(Items.NULL);
    public static BufferedImage GRASS = loadTopBottomCube(Items.GRASS);
    public static BufferedImage BRICKS = loadSimCube(Items.BRICKS);
    public static BufferedImage DOOR = load(Items.DOOR);
    public static BufferedImage STONE_SWORD = load(Items.STONE_SWORD);
    public static BufferedImage SPAWNER = loadSimCube(Items.SPAWNER);
    public static BufferedImage CHEST = loadCube(Items.CHEST, "chest_item_top", "chest_item_front", "chest_item_side");
    public static BufferedImage STONE = loadSimCube(Items.STONE);
    public static BufferedImage STRUCTURE_WAND = load(Items.STRUCTURE_WAND);
    public static BufferedImage LOOT_CHEST = loadCube(Items.LOOT_CHEST, "chest_item_top", "chest_item_front", "loot_chest_item_side");

    public static BufferedImage OAK_LOG = load(Items.OAK_LOG);
    public static BufferedImage SPRUCE_LOG = load(Items.SPRUCE_LOG);
    public static BufferedImage BIRCH_LOG = load(Items.BIRCH_LOG);

    public static BufferedImage BIRCH_PLANKS = loadSimCube(Items.BIRCH_PLANKS);
    public static BufferedImage OAK_PLANKS = loadSimCube(Items.OAK_PLANKS);
    public static BufferedImage SPRUCE_PLANKS = loadSimCube(Items.SPRUCE_PLANKS);

    public static BufferedImage STICK = load(Items.STICK);

    public static BufferedImage WOODEN_PICKAXE = load(Items.WOODEN_PICKAXE);
    public static BufferedImage WOODEN_SWORD = load(Items.WOODEN_SWORD);
    public static BufferedImage STONE_PICKAXE = load(Items.STONE_PICKAXE);
    public static BufferedImage IRON_PICKAXE = load(Items.IRON_PICKAXE);
    public static BufferedImage IRON_SWORD = load(Items.IRON_SWORD);
    public static BufferedImage WOODEN_AXE = load(Items.WOODEN_AXE);
    public static BufferedImage STONE_AXE = load(Items.STONE_AXE);
    public static BufferedImage IRON_AXE = load(Items.IRON_AXE);

    public static BufferedImage LEAVES = load(Items.LEAVES);
    public static BufferedImage PLANT_FIBER = load(Items.PLANT_FIBER);
    public static BufferedImage ROPE = load(Items.ROPE);

    public static BufferedImage STRUCTURE_VOID = load(Items.STRUCTURE_VOID);
    public static BufferedImage BED = load(Items.BED);

    public static BufferedImage HELMET = load(Items.HELMET);
    public static BufferedImage CHESTPLATE = load(Items.CHESTPLATE);
    public static BufferedImage PANTS = load(Items.PANTS);
    public static BufferedImage BOOTS = load(Items.BOOTS);

    public static BufferedImage STONE_KNIFE = load(Items.STONE_KNIFE);
    public static BufferedImage WOODEN_KNIFE = load(Items.WOODEN_KNIFE);
    public static BufferedImage IRON_KNIFE = load(Items.IRON_KNIFE);

    public static BufferedImage BOW = load(Items.BOW);
    public static BufferedImage ARROW = load(Items.ARROW);

    public static BufferedImage COBWEB = loadTile(Items.COBWEB);
    public static BufferedImage SCISSORS = load(Items.SCISSORS);

    public static BufferedImage LIMITED_SPAWNER = loadSimCube(Items.LIMITED_SPAWNER, Items.SPAWNER);

    public static BufferedImage IRON_INGOT = load(Items.IRON_INGOT);

    public static BufferedImage RED_BRICKS = loadSimCube(Items.RED_BRICKS);
    public static BufferedImage ONE_MOB_SPAWNER = loadSimCube(Items.ONE_MOB_SPAWNER, Items.SPAWNER);

    public static BufferedImage BONES = load(Items.BONE);
    public static BufferedImage SKELETON_KING_SKULL = load(Items.SKELETON_KING_SKULL);
    public static BufferedImage ZOMBIE_KING_SKULL = load(Items.ZOMBIE_KING_SKULL);
    public static BufferedImage PORTAL = load(Items.PORTAL);
    public static BufferedImage BLUE_GRASS = loadTopBottomCube(Items.BLUE_GRASS);
    public static BufferedImage BLUE_BRICKS = loadSimCube(Items.BLUE_BRICKS);
    public static BufferedImage UNBREAKABLE_BLUE_BRICKS = loadSimCube(Items.UNBREAKABLE_BLUE_BRICKS, Items.BLUE_BRICKS);

    private static <I extends Item> BufferedImage load(I item) {
        BufferedImage im = null;
        if (item == Items.NULL || item.name == null) {
            System.err.println("Item image location is null or Item is NULL");
            return null;
        }
        String path = "items/" + item.name + ".png";
        InputStream is = TileModel.class.getClassLoader().getResourceAsStream(path);

        try {
            if (is != null) im = ImageIO.read(is);
        } catch (Exception e) {
            System.out.println("Can't load item image: items/" + item.name);
        }
        textures.put(item, im);
        return im;
    }

    private static <I extends Item> BufferedImage loadTile(I item) {
        BufferedImage im = null;
        if (item == Items.NULL || item.name == null) {
            System.err.println("Item image location is null or Item is NULL");
            return null;
        }
        String path = "tiles/" + item.name + ".png";
        InputStream is = TileModel.class.getClassLoader().getResourceAsStream(path);

        try {
            if (is != null) im = ImageIO.read(is);
        } catch (Exception e) {
            System.out.println("Can't load item image: tiles/" + item.name);
        }
        textures.put(item, im);
        return im;
    }

    private static <I extends Item> BufferedImage loadCube(I item, String pathTop, String pathLeft, String pathRight) {
        BufferedImage im = CubeIsoRenderer.renderCube(256, "/tiles/" + pathTop + ".png", "/tiles/" + pathLeft + ".png", "/tiles/" + pathRight + ".png");
        textures.put(item, im);
        return im;
    }

    private static <I extends Item> BufferedImage loadTopBottomCube(I item) {
        BufferedImage im = CubeIsoRenderer.renderTopBottomCube(256, "/tiles/" + item.name + ".png", "/items/" + item.name + "_side.png");
        textures.put(item, im);
        return im;
    }

    private static <I extends Item> BufferedImage loadTopBottomCube(I item, String topName, String sideName) {
        BufferedImage im = CubeIsoRenderer.renderTopBottomCube(256, "/tiles/" + topName + ".png", "/tiles/" + sideName + ".png");
        textures.put(item, im);
        return im;
    }

    private static <I extends Item> BufferedImage loadSimCube(I item) {
        BufferedImage im = CubeIsoRenderer.renderSimCube(256, "/tiles/" + item.name + ".png");
        textures.put(item, im);
        return im;
    }

    private static <I extends Item> BufferedImage loadSimCube(I item, I textureFromItem) {
        BufferedImage im = CubeIsoRenderer.renderSimCube(256, "/tiles/" + textureFromItem.name + ".png");
        textures.put(item, im);
        return im;
    }

    public static <I extends Item> BufferedImage get(I item) {
        return textures.get(item);
    }
    public static BufferedImage get(String name) {
        return textures.get(Registry.getItem(name));
    }


}
