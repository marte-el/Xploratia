package items;

import main.Registry;
import tiles.*;

public class Items {
    public static final String nullIt = "NanO";

    public static Item NULL = registerItem(0, "NanO", new Item("NanO", new Item.Properties()));
    public static TileItem<Tile> GRASS = registerSimpleTileItem(1, "grass", Tiles.GRASS);
    public static TileItem<Tile> BRICKS = registerSimpleTileItem(2, "bricks", Tiles.BRICKS);
    public static TileItem<DoorBlock> DOOR = registerTileItem(3, "door", Tiles.DOOR, new Item.Properties().setMaxStack(16));
    public static Item STONE_SWORD = registerItem(4, "stone_sword", new Sword("stone_sword", ToolAndWeaponsLevels.STONE));
    public static TileItem<SpawnerTile> SPAWNER = registerTileItem(5, "spawner", Tiles.SPAWNER, new Item.Properties().setMaxStack(1));
    public static TileItem<ChestTile> CHEST = registerTileItem(6, "chest", Tiles.CHEST, new Item.Properties().setMaxStack(4));
    public static TileItem<Tile> STONE = registerSimpleTileItem(7, "stone", Tiles.STONE);
    public static Item STRUCTURE_WAND = registerItem(8, "structure_wand", new Item("structure_wand", new Item.Properties().setMaxStack(1).setType(ItemTypes.SPECIAL)));
    public static TileItem<LootChest> LOOT_CHEST = registerTileItem(9, "loot_chest", Tiles.LOOT_CHEST, new Item.Properties().setMaxStack(1));

    public static Item OAK_LOG = registerItem(10, "oak_log", new Item("oak_log", new Item.Properties().setMaxStack(32).setType(ItemTypes.ITEM)));
    public static Item SPRUCE_LOG = registerItem(11, "spruce_log", new Item("spruce_log", new Item.Properties().setMaxStack(32).setType(ItemTypes.ITEM)));
    public static Item BIRCH_LOG = registerItem(12, "birch_log", new Item("birch_log", new Item.Properties().setMaxStack(32).setType(ItemTypes.ITEM)));



    public static Item registerItem(int id, String name, Item item) {
        return Registry.registerItem(id, name, item);
    }

    private static <T extends Tile> TileItem<T> registerTileItem(int id, String name, T tile) {
        Item.Properties prop = new Item.Properties().placeable().setType(ItemTypes.TILE_ITEM);
        prop.L0Placeable = tile.L0Placeable;
        prop.L1Placeable = tile.L1Placeable;
        return Registry.registerTileItem(id, name, new TileItem<>(name, tile, prop));
    }
    private static TileItem<Tile> registerSimpleTileItem(int id, String name, Tile tile) {
        Item.Properties prop = new Item.Properties().placeable().setType(ItemTypes.TILE_ITEM).setMaxStack(32);
        prop.L0Placeable = tile.L0Placeable;
        prop.L1Placeable = tile.L1Placeable;
        return Registry.registerTileItem(id, name, new TileItem<>(name, tile, prop));
    }
    private static <T extends Tile> TileItem<T> registerTileItem(int id, String name, T tile, Item.Properties properties) {
        properties.placeable().setType(ItemTypes.TILE_ITEM);
        properties.L0Placeable = tile.L0Placeable;
        properties.L1Placeable = tile.L1Placeable;
        return Registry.registerTileItem(id, name, new TileItem<>(name, tile, properties));
    }
    private static TileItem<Tile> registerSimpleTileItem(int id, String name, Tile tile, Item.Properties properties) {
        properties.placeable().setType(ItemTypes.TILE_ITEM);
        properties.L0Placeable = tile.L0Placeable;
        properties.L1Placeable = tile.L1Placeable;
        return Registry.registerTileItem(id, name, new TileItem<>(name, tile, properties));
    }

    public static Item getItem(String name) {
        return Registry.getItem(name);
    }

}
