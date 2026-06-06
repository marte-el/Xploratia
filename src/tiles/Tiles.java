package tiles;

import items.ItemTypes;
import main.Registry;

public class Tiles {

    public static Air AIR;
    public static Tile GRASS;
    public static Water WATER;
    public static Tile BRICKS;
    public static DoorBlock DOOR;
    public static SpawnerTile SPAWNER;
    public static Tile STONE;
    public static ChestTile CHEST;
    public static LootChest LOOT_CHEST;
    public static Tree TREE;

    public static void init() {
        AIR = register(0, "air", new Air(TileBehavior.Properties.of()
                .simple()
                .L0Placeable()
                .L1Placeable()));
        GRASS = register(1, "grass", new Tile(TileBehavior.Properties.of()
                .simple()
                .hardness(2f)
                .hasCollision()
                .L0Placeable()
                .L1Placeable()));
        WATER = register(2, "water", new Water(TileBehavior.Properties.of()
                .simple()
                .hardness(-1f)
                .L0Placeable()));
        BRICKS = register(3, "bricks", new Tile(TileBehavior.Properties.of()
                .simple()
                .hardness(10f)
                .hasCollision()
                .L1Placeable()
                .L0Placeable()
                .requiresCorrectToolForDrops()));
        DOOR = register(4, "door", new DoorBlock(TileBehavior.Properties.of()
                .L1Placeable()
                .hasCollision()
                .dynamic()
                .hardness(4f)
                .usable()));
        SPAWNER = register(5, "spawner", new SpawnerTile());

        STONE = register(6, "stone", new Tile(TileBehavior.Properties.of()
                .hardness(8f)
                .L1Placeable()
                .L0Placeable()
                .simple()
                .hasCollision()
                .requiresCorrectToolForDrops()));
        CHEST = register(7, "chest", new ChestTile());
        LOOT_CHEST = register(8, "loot_chest", new LootChest());
        TREE = register(9, "tree", new Tree(new TileBehavior.Properties().hasCollision().simple().hardness(10).L1Placeable().correctTool(ItemTypes.AXE)));
    }

    public static <T extends Tile> T getTile(String id) {
        return Registry.getTile(id);
    }

    private static <T extends Tile> T register(int id, String name, T tile) {
        return Registry.registerTile(id, name, tile);
    }

}
