package main;

import HUD.crafting.CraftingRecipe;
import items.Item;
import items.TileItem;
import tiles.Tile;
import util.BiMap;
import util.loot_tables.chests.ChestLootTable;
import util.loot_tables.chests.ChestLootTableTypes;
import util.loot_tables.tiles.TileDropTable;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Registry {

    private static final BiMap<String, Tile> TILES = new BiMap<>();
    private static final BiMap<String, Integer> tileNameId = new BiMap<>();
    private static final Map<Integer, Tile> TILES_BY_ID = new HashMap<>();

    private static final BiMap<String, Item> ITEMS = new BiMap<>();
    private static final BiMap<String, Integer> itemNameId = new BiMap<>();

    private static final BiMap<Tile, TileDropTable<?>> TILE_DROP_TABLES = new BiMap<>();
    private static final BiMap<ChestLootTableTypes, ChestLootTable> CHEST_LOOT_TABLES = new BiMap<>();

    private static final BiMap<Item, CraftingRecipe> CRAFTING_RECIPES = new BiMap<>();

    public static CraftingRecipe registerCraftingRecipe(Item item) {
        CraftingRecipe recipe = new CraftingRecipe(getItemName(item));
        CRAFTING_RECIPES.put(item, recipe);
        return recipe;
    }

    public static List<CraftingRecipe> getCraftingRecipes() {
        return CRAFTING_RECIPES.values().stream().toList();
    }

    public static CraftingRecipe getCraftingRecipe(Item item) {
        return CRAFTING_RECIPES.get(item);
    }


    public static ChestLootTable registerChestLootTable(ChestLootTableTypes lootTableType, ChestLootTable lootTable) {
        CHEST_LOOT_TABLES.put(lootTableType, lootTable);
        return lootTable;
    }

    public static ChestLootTable getChestLootTable(int id) {
        return getChestLootTable(ChestLootTableTypes.get(id));
    }

    public static ChestLootTable getChestLootTable(ChestLootTableTypes lootTableType) {
        return CHEST_LOOT_TABLES.get(lootTableType);
    }

    public static String getChestLootTableName(ChestLootTable lootTable) {
        return CHEST_LOOT_TABLES.getKey(lootTable).name;
    }



    @SuppressWarnings("unchecked")
    public static <T extends Tile> T registerTile(int id, String name, Tile tile) {
        tileNameId.put(name, id);
        TILES.put(name, tile);
        TILES_BY_ID.put(id, tile);
        return (T) tile;
    }

    public static <I extends Item> I registerItem(int id, String name, I item) {
        itemNameId.put(name, id);
        ITEMS.put(name, item);
        return item;
    }
    public static <T extends Tile> TileItem<T> registerTileItem(int id, String name, TileItem<T> tItem) {
        itemNameId.put(name, id);
        ITEMS.put(name, tItem);
        return tItem;
    }
    public static <T extends Tile> TileDropTable<T> registerTileDropTable(Tile tile, TileDropTable<T> dropTable) {
        TILE_DROP_TABLES.put(tile, dropTable);
        return dropTable;
    }
    @SuppressWarnings("unchecked")
    public static <T extends Item> T getItem(String name) {
        return (T) ITEMS.get(name);
    }
    public static String getItemName(Item item) {
        return ITEMS.getKey(item);
    }
    public static String getItemName(int id) {
        return itemNameId.getKey(id);
    }
    public static Integer getItemId(String name) {
        return itemNameId.get(name);
    }

    @SuppressWarnings("unchecked")
    public static <T extends Tile> T getTile(String name) {
        return (T) TILES.get(name);
    }

    public static String getTileName(Tile tile) {
        return TILES.getKey(tile);
    }

    public static String getTileName(int id) {
        return tileNameId.getKey(id);
    }

    public static Integer getTileId(String name) {
        return tileNameId.get(name);
    }
    @SuppressWarnings("unchecked")
    public static <T extends Tile> T getTileById(int id) {
        return (T) TILES_BY_ID.get(id);
    }

    @SuppressWarnings("unchecked")
    public static <T extends Tile> TileDropTable<T> getTileDropTable(T tile) {
        return (TileDropTable<T>) TILE_DROP_TABLES.get(tile);
    }


}
