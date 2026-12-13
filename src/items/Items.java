package items;

import main.Registry;
import tiles.*;

public class Items {
    public static final String nullIt = "NanO";

    public static Item NULL = registerItem(0, new Item(nullIt, new Item.Properties().setType(ItemTypes.NanO)));
    public static TileItem<Tile> GRASS = registerSimpleTileItem(1, Tiles.GRASS);
    public static TileItem<Tile> BRICKS = registerSimpleTileItem(2, Tiles.BRICKS);
    public static TileItem<DoorBlock> DOOR = registerTileItem(3, Tiles.DOOR, new Item.Properties().setMaxStack(16));
    public static Weapon STONE_SWORD = registerWeapon(4, "stone_sword", ItemTypes.SWORD, ToolAndWeaponsLevels.STONE, 2.5f, 2f, 140D, 3);
    public static TileItem<SpawnerTile> SPAWNER = registerTileItem(5, Tiles.SPAWNER, new Item.Properties().setMaxStack(1));
    public static TileItem<ChestTile> CHEST = registerTileItem(6, Tiles.CHEST, new Item.Properties().setMaxStack(4));
    public static TileItem<Tile> STONE = registerSimpleTileItem(7, Tiles.STONE);
    public static Item STRUCTURE_WAND = registerItem(8, new Item("structure_wand", new Item.Properties().setMaxStack(1).setType(ItemTypes.SPECIAL)));
    public static TileItem<LootChest> LOOT_CHEST = registerTileItem(9, Tiles.LOOT_CHEST, new Item.Properties().setMaxStack(1));

    public static Item OAK_LOG = registerItem(10, new Item("oak_log", new Item.Properties().setMaxStack(32).setType(ItemTypes.ITEM)));
    public static Item SPRUCE_LOG = registerItem(11, new Item("spruce_log", new Item.Properties().setMaxStack(32).setType(ItemTypes.ITEM)));
    public static Item BIRCH_LOG = registerItem(12, new Item("birch_log", new Item.Properties().setMaxStack(32).setType(ItemTypes.ITEM)));

    public static TileItem<Tile> OAK_PLANKS = registerSimpleTileItem(13, Tiles.OAK_PLANKS);
    public static TileItem<Tile> SPRUCE_PLANKS = registerSimpleTileItem(14, Tiles.SPRUCE_PLANKS);
    public static TileItem<Tile> BIRCH_PLANKS = registerSimpleTileItem(15, Tiles.BIRCH_PLANKS);

    public static Item STICK = registerItem(16, new Item("stick", new Item.Properties().setType(ItemTypes.ITEM).setMaxStack(64)));
    public static Weapon WOODEN_SWORD = registerWeapon(17, "wooden_sword", ItemTypes.SWORD, ToolAndWeaponsLevels.WOODEN, 1.5f, 2f, 140D, 3);
    public static Weapon IRON_SWORD = registerWeapon(18, "iron_sword", ItemTypes.SWORD, ToolAndWeaponsLevels.IRON, 4f, 2f, 140D, 4);

    public static Tool WOODEN_PICKAXE = registerTool(19, "wooden_pickaxe", ItemTypes.PICKAXE, ToolAndWeaponsLevels.WOODEN, 3f);
    public static Tool STONE_PICKAXE = registerTool(20, "stone_pickaxe", ItemTypes.PICKAXE, ToolAndWeaponsLevels.STONE, 6f);
    public static Tool IRON_PICKAXE = registerTool(21, "iron_pickaxe", ItemTypes.PICKAXE, ToolAndWeaponsLevels.IRON, 10f);

    public static Item LEAVES = registerItem(22, new Item("leaves", new Item.Properties().setMaxStack(64).setType(ItemTypes.ITEM)));
    public static Item PLANT_FIBER = registerItem(22, new Item("plant_fiber", new Item.Properties().setMaxStack(32).setType(ItemTypes.ITEM)));
    public static Item ROPE = registerItem(22, new Item("rope", new Item.Properties().setMaxStack(16).setType(ItemTypes.ITEM)));

    public static Tool WOODEN_AXE = registerTool(23, "wooden_axe", ItemTypes.AXE, ToolAndWeaponsLevels.WOODEN, 3f);
    public static Tool STONE_AXE = registerTool(24, "stone_axe", ItemTypes.AXE, ToolAndWeaponsLevels.STONE, 6f);
    public static Tool IRON_AXE = registerTool(25, "iron_axe", ItemTypes.AXE, ToolAndWeaponsLevels.IRON, 10f);

    public static TileItem<Tile> STRUCTURE_VOID = registerSimpleTileItem(26, Tiles.STRUCTURE_VOID);
    public static TileItem<BedTile> BED = registerTileItem(27, Tiles.BED, new Item.Properties().setMaxStack(1));

    public static Armor HELMET = registerArmor(28, "helmet", ArmorType.HELMET, 1.1f);
    public static Armor CHESTPLATE = registerArmor(29, "chestplate", ArmorType.CHESTPLATE, 1.5f);
    public static Armor PANTS = registerArmor(30, "pants", ArmorType.PANTS, 1.25f);
    public static Armor BOOTS = registerArmor(31, "boots", ArmorType.BOOTS, 1.1f);

    public static Weapon IRON_KNIFE = registerWeapon(32, "iron_knife", ItemTypes.SWORD, ToolAndWeaponsLevels.IRON, 3f, 1f, 90D, 2);
    public static Weapon STONE_KNIFE = registerWeapon(33, "stone_knife", ItemTypes.SWORD, ToolAndWeaponsLevels.STONE, 2f, 1.25f, 90D, 2);
    public static Weapon WOODEN_KNIFE = registerWeapon(34, "wooden_knife", ItemTypes.SWORD, ToolAndWeaponsLevels.WOODEN, 1.25f, 1.5f, 90D, 2);

    public static BowItem BOW = registerItem(35, new BowItem());
    public static ArrowItem ARROW = registerItem(36, new ArrowItem());

    public static TileItem<Tile> COBWEB = registerSimpleTileItem(37, Tiles.COBWEB, new Item.Properties().setMaxStack(8));
    public static Item SCISSORS = registerTool(38, "scissors", ItemTypes.SCISSOR, ToolAndWeaponsLevels.IRON, 15f);

    public static TileItem<LimitedSpawnerTile> LIMITED_SPAWNER = registerTileItem(39, Tiles.LIMITED_SPAWNER, new Item.Properties().setMaxStack(1));
    public static Item IRON_INGOT = registerItem(40, new Item("iron_ingot", new Item.Properties().setMaxStack(32).setType(ItemTypes.ITEM)));

    public static TileItem<Tile> RED_BRICKS = registerSimpleTileItem(41, Tiles.RED_BRICKS);
    public static TileItem<OneMobSpawnerTile> ONE_MOB_SPAWNER = registerTileItem(42, Tiles.ONE_MOB_SPAWNER, new Item.Properties().setMaxStack(1));

    public static Item BONE = registerItem(43, new Item("bone", new Item.Properties().setMaxStack(16).setType(ItemTypes.ITEM)));
    public static Item SKELETON_KING_SKULL = registerItem(44, new Item("skeleton_king_skull", new Item.Properties().setMaxStack(1).setType(ItemTypes.ITEM)));

    public static PortalItem PORTAL = registerItem(45, new PortalItem());
    public static Item ZOMBIE_KING_SKULL = registerItem(46, new Item("zombie_king_skull", new Item.Properties().setMaxStack(1).setType(ItemTypes.ITEM)));

    public static TileItem<Tile> BLUE_GRASS = registerSimpleTileItem(47, Tiles.BLUE_GRASS);
    public static TileItem<Tile> BLUE_BRICKS = registerSimpleTileItem(48, Tiles.BLUE_BRICKS);
    public static TileItem<Tile> UNBREAKABLE_BLUE_BRICKS = registerSimpleTileItem(49, Tiles.UNBREAKABLE_BLUE_BRICKS);


    public static <I extends Item> I registerItem(int id, I item) {
        return Registry.registerItem(id, item.name, item);
    }
    @SuppressWarnings("unchecked")
    public static <T extends Tool> T registerTool(int id, String name, ItemTypes type, ToolAndWeaponsLevels level, float breakingBoost) {
        Tool tool = new Tool(name, new Item.Properties().setMaxStack(1).setType(type), level, breakingBoost);

        return (T) Registry.registerItem(id, tool.name, tool);
    }
    public static Armor registerArmor(int id, String name, ArmorType type, float damageResist) {
        Armor armor = new Armor(name, new Item.Properties().setMaxStack(1).setType(ItemTypes.ARMOR), damageResist, type);

        return Registry.registerItem(id, armor.name, armor);
    }
    @SuppressWarnings("unchecked")
    public static <T extends Weapon> T registerWeapon(int id, String name, ItemTypes type, ToolAndWeaponsLevels level, float damageMultiplier, float attackCooldownMultiplier, double reachAngle, int reachDistance) {
        Weapon weapon = new Weapon(name, new Item.Properties().setMaxStack(1).setType(type), level, damageMultiplier, attackCooldownMultiplier, reachAngle, reachDistance);

        return (T) Registry.registerItem(id, weapon.name, weapon);
    }

    private static <T extends Tile> TileItem<T> registerTileItem(int id, T tile) {
        Item.Properties prop = new Item.Properties().placeable().setType(ItemTypes.TILE_ITEM);
        prop.L0Placeable = tile.L0Placeable;
        prop.L1Placeable = tile.L1Placeable;
        String name = Registry.getTileName(tile);
        return Registry.registerTileItem(id, name, new TileItem<>(name, tile, prop));
    }
    private static TileItem<Tile> registerSimpleTileItem(int id, Tile tile) {
        Item.Properties prop = new Item.Properties().placeable().setType(ItemTypes.TILE_ITEM).setMaxStack(32);
        prop.L0Placeable = tile.L0Placeable;
        prop.L1Placeable = tile.L1Placeable;
        String name = Registry.getTileName(tile);
        return Registry.registerTileItem(id, name, new TileItem<>(name, tile, prop));
    }
    private static <T extends Tile> TileItem<T> registerTileItem(int id, T tile, Item.Properties properties) {
        properties.placeable().setType(ItemTypes.TILE_ITEM);
        properties.L0Placeable = tile.L0Placeable;
        properties.L1Placeable = tile.L1Placeable;
        String name = Registry.getTileName(tile);
        return Registry.registerTileItem(id, name, new TileItem<>(name, tile, properties));
    }
    private static TileItem<Tile> registerSimpleTileItem(int id, Tile tile, Item.Properties properties) {
        properties.placeable().setType(ItemTypes.TILE_ITEM);
        properties.L0Placeable = tile.L0Placeable;
        properties.L1Placeable = tile.L1Placeable;
        String name = Registry.getTileName(tile);
        return Registry.registerTileItem(id, name, new TileItem<>(name, tile, properties));
    }

    public static <I extends Item> I getItem(String name) {
        return Registry.getItem(name);
    }

}
