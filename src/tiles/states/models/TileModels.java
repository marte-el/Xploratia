package tiles.states.models;

import main.Registry;
import tiles.*;
import tiles.states.TileStateContext;

import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.Map;

public class TileModels {

    public static Map<Tile, Model> TILE_MODELS = new HashMap<>();

    /*public static SimpleTileModel AIR;
    public static SimpleTileModel GRASS;
    public static SimpleTileModel WATER;
    public static SimpleTileModel BRICKS;
    public static TileModel<DoorBlock> DOOR;
    */

    public static FluidModel<Air> AIR = createFluid(Tiles.AIR, "air");
    public static SimpleTileModel GRASS = createSimple(Tiles.GRASS, "grass");
    public static FluidModel<Water> WATER = createFluid(Tiles.WATER,  "water");
    public static SimpleTileModel BRICKS = createSimple(Tiles.BRICKS,"bricks");
    public static TileModel<DoorBlock> DOOR = create(Tiles.DOOR, "door");
    public static TileModel<SpawnerTile> SPAWNER = create(Tiles.SPAWNER, "spawner");
    public static SimpleTileModel STONE = createSimple(Tiles.STONE, "stone");
    public static TileModel<ChestTile> CHEST = create(Tiles.CHEST, "chest");
    public static TileModel<LootChest> LOOT_CHEST = create(Tiles.LOOT_CHEST, "chest");
    public static SimpleTileModel OAK_TREE = createSimple(Tiles.OAK_TREE, "oak_tree");
    public static SimpleTileModel SPRUCE_TREE = createSimple(Tiles.SPRUCE_TREE, "spruce_tree");
    public static SimpleTileModel BIRCH_TREE = createSimple(Tiles.BIRCH_TREE, "birch_tree");
    public static SimpleTileModel BIRCH_PLANKS = createSimple(Tiles.BIRCH_PLANKS, "birch_planks");
    public static SimpleTileModel OAK_PLANKS = createSimple(Tiles.OAK_PLANKS, "oak_planks");
    public static SimpleTileModel SPRUCE_PLANKS = createSimple(Tiles.SPRUCE_PLANKS, "spruce_planks");
    public static SimpleTileModel STRUCTURE_VOID = createSimple(Tiles.STRUCTURE_VOID, "structure_void");
    public static TileModel<BedTile> BED = create(Tiles.BED, "bed");
    public static SimpleTileModel GRAVE = createSimple(Tiles.GRAVE, "grave");
    public static SimpleTileModel COBWEB = createSimple(Tiles.COBWEB, "cobweb");
    public static TileModel<LimitedSpawnerTile> LIMITED_SPAWNER = create(Tiles.LIMITED_SPAWNER, "spawner");
    public static SimpleTileModel RED_BRICKS = createSimple(Tiles.RED_BRICKS, "red_bricks");
    public static TileModel<OneMobSpawnerTile> ONE_MOB_SPAWNER = create(Tiles.ONE_MOB_SPAWNER, "spawner");
    public static SimpleTileModel PORTAL = createSimple(Tiles.PORTAL, "portal");
    public static SimpleTileModel BLUE_GRASS = createSimple(Tiles.BLUE_GRASS, "blue_grass");
    public static SimpleTileModel BLUE_BRICKS = createSimple(Tiles.BLUE_BRICKS, "blue_bricks");
    public static SimpleTileModel UNBREAKABLE_BLUE_BRICKS = createSimple(Tiles.UNBREAKABLE_BLUE_BRICKS, "blue_bricks");

    private static <T extends Tile> TileModel<T> create(T tile, String name) {
        TileModel<T> tm = new TileModel<>(tile, name);
        TILE_MODELS.put(tile, tm);
        return tm;
    }
    private static SimpleTileModel createSimple(Tile tile, String name) {
        SimpleTileModel tm = new SimpleTileModel(tile, name);
        TILE_MODELS.put(tile, tm);
        return tm;
    }

    private static <T extends Tile> FluidModel<T> createFluid(T fluid, String name) {
        FluidModel<T> tm = new FluidModel<>(fluid, name);
        TILE_MODELS.put(fluid, tm);
        return tm;
    }

    public static <T extends Tile> BufferedImage getImage(int id, int meta) {
        T tile = Registry.getTile(Registry.getTileName(id));
        TileStateContext ctx = TileModels.TILE_MODELS.get(tile).getState(meta);
        return TILE_MODELS.get(ctx.getTile()).getImage(ctx);
    }

    public static TileStateContext createContext(int id, int meta) {
        Tile tile = Registry.getTile(Registry.getTileName(id));
        return TileModels.TILE_MODELS.get(tile).getState(meta);
    }
    public static TileStateContext createContext(Tile tile, int meta) {
        return TileModels.TILE_MODELS.get(tile).getState(meta);
    }
    public static <T extends Tile> Model getModel(T tile) {
        return TILE_MODELS.get(tile);
    }

}
