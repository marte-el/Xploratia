package tiles;

import items.ItemTypes;
import main.Registry;
import tiles.tile_entities.LimitedSpawnerTileEntity;

public class Tiles {

    public static Air AIR;
    public static Tile STRUCTURE_VOID;
    public static Tile GRASS;
    public static Water WATER;
    public static Tile BRICKS;
    public static DoorBlock DOOR;
    public static SpawnerTile SPAWNER;
    public static Tile STONE;
    public static ChestTile CHEST;
    public static LootChest LOOT_CHEST;
    public static Tree OAK_TREE;
    public static Tree SPRUCE_TREE;
    public static Tree BIRCH_TREE;

    public static Tile OAK_PLANKS;
    public static Tile SPRUCE_PLANKS;
    public static Tile BIRCH_PLANKS;

    public static BedTile BED;
    public static Grave GRAVE;

    public static Tile COBWEB;
    public static LimitedSpawnerTile LIMITED_SPAWNER;

    public static Tile RED_BRICKS;

    public static OneMobSpawnerTile ONE_MOB_SPAWNER;
    public static PortalTile PORTAL;
    public static Tile BLUE_GRASS;
    public static Tile BLUE_BRICKS;
    public static Tile UNBREAKABLE_BLUE_BRICKS;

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
                .L1Placeable()
                .correctTool(ItemTypes.SHOVEL)));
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
                .requiresCorrectToolForDrops()
                .correctTool(ItemTypes.PICKAXE)));
        DOOR = register(4, "door", new DoorBlock(TileBehavior.Properties.of()
                .L1Placeable()
                .hasCollision()
                .dynamic()
                .hardness(5f)
                .usable()
                .correctTool(ItemTypes.AXE)));
        SPAWNER = register(5, "spawner", new SpawnerTile());

        STONE = register(6, "stone", new Tile(TileBehavior.Properties.of()
                .hardness(10f)
                .L1Placeable()
                .L0Placeable()
                .simple()
                .hasCollision()
                .requiresCorrectToolForDrops()
                .correctTool(ItemTypes.PICKAXE)));
        CHEST = register(7, "chest", new ChestTile());
        LOOT_CHEST = register(8, "loot_chest", new LootChest());

        OAK_TREE = register(9, "oak_tree", new Tree(new TileBehavior.Properties().hasCollision().simple().hardness(10f).L1Placeable().correctTool(ItemTypes.AXE)));
        SPRUCE_TREE = register(10, "spruce_tree", new Tree(new TileBehavior.Properties().hasCollision().simple().hardness(10f).L1Placeable().correctTool(ItemTypes.AXE)));
        BIRCH_TREE = register(11, "birch_tree", new Tree(new TileBehavior.Properties().hasCollision().simple().hardness(10f).L1Placeable().correctTool(ItemTypes.AXE)));

        BIRCH_PLANKS = register(12, "birch_planks", new Tile(TileBehavior.Properties.of()
                .hardness(3f)
                .hasCollision()
                .L0Placeable()
                .L1Placeable()
                .simple()
                .correctTool(ItemTypes.AXE)));
        OAK_PLANKS = register(13, "oak_planks", new Tile(TileBehavior.Properties.of()
                .hardness(3f)
                .hasCollision()
                .L0Placeable()
                .L1Placeable()
                .simple()
                .correctTool(ItemTypes.AXE)));
        SPRUCE_PLANKS = register(14, "spruce_planks", new Tile(TileBehavior.Properties.of()
                .hardness(3f)
                .hasCollision()
                .L0Placeable()
                .L1Placeable()
                .simple()
                .correctTool(ItemTypes.AXE)));
        STRUCTURE_VOID = register(15, "structure_void", new Tile(TileBehavior.Properties.of()
                .simple()
                .L0Placeable()
                .L1Placeable()));
        BED = register(16, "bed", new BedTile());
        GRAVE = register(17, "grave", new Grave());
        COBWEB = register(18, "cobweb", new Tile(TileBehavior.Properties.of()
                .L1Placeable()
                .hardness(15)
                .correctTool(ItemTypes.SCISSOR)));
        LIMITED_SPAWNER = register(19, "limited_spawner", new LimitedSpawnerTile());

        RED_BRICKS = register(20, "red_bricks", new Tile(TileBehavior.Properties.of()
                .simple()
                .L1Placeable()
                .L0Placeable()
                .hardness(10f)
                .hasCollision()
                .requiresCorrectToolForDrops()
                .correctTool(ItemTypes.PICKAXE)));
        ONE_MOB_SPAWNER = register(21, "one_mob_spawner", new OneMobSpawnerTile());
        PORTAL = register(22, "portal", new PortalTile());
        BLUE_GRASS = register(23, "blue_grass", new Tile(TileBehavior.Properties.of()
                .hardness(3f)
                .hasCollision()
                .L0Placeable()
                .L1Placeable()
                .simple()
                .correctTool(ItemTypes.AXE)));
        UNBREAKABLE_BLUE_BRICKS = register(24, "unbreakable_blue_bricks", new Tile(TileBehavior.Properties.of()
                .hardness(-1f)
                .hasCollision()
                .L0Placeable()
                .L1Placeable()
                .simple()
                .correctTool(ItemTypes.PICKAXE)));
        BLUE_BRICKS = register(25, "blue_bricks", new Tile(TileBehavior.Properties.of()
                .hardness(10f)
                .hasCollision()
                .L0Placeable()
                .L1Placeable()
                .simple()
                .requiresCorrectToolForDrops()
                .correctTool(ItemTypes.PICKAXE)));
    }

    public static <T extends Tile> T getTile(String id) {
        return Registry.getTile(id);
    }

    private static <T extends Tile> T register(int id, String name, T tile) {
        return Registry.registerTile(id, name, tile);
    }
}