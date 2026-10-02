package util.loot_tables.tiles;

import main.Registry;
import tiles.*;

public class TileDropTables {

    public static final TileDropTable<Tile> GRASS = registerItSelf(Tiles.GRASS);
    public static final TileDropTable<Tile> BRICKS = register(Tiles.BRICKS);
    public static final TileDropTable<DoorBlock> DOOR = registerItSelf(Tiles.DOOR);
    public static final TileDropTable<SpawnerTile> SPAWNER = registerNothing(Tiles.SPAWNER);
    public static final TileDropTable<ChestTile> CHEST = registerItSelf(Tiles.CHEST);
    public static final TileDropTable<LootChest> LOOT_CHEST = registerOther(Tiles.LOOT_CHEST, Tiles.CHEST);
    public static final TileDropTable<Tile> STONE = register(Tiles.STONE);
    public static final TileDropTable<Tree> OAK_TREE = register(Tiles.OAK_TREE);
    public static final TileDropTable<Tree> SPRUCE_TREE = register(Tiles.SPRUCE_TREE);
    public static final TileDropTable<Tree> BIRCH_TREE = register(Tiles.BIRCH_TREE);
    public static final TileDropTable<Tile> OAK_PLANKS = registerItSelf(Tiles.OAK_PLANKS);
    public static final TileDropTable<Tile> SPRUCE_PLANKS = registerItSelf(Tiles.SPRUCE_PLANKS);
    public static final TileDropTable<Tile> BIRCH_PLANKS = registerItSelf(Tiles.BIRCH_PLANKS);
    public static final TileDropTable<Tile> STRUCTURE_VOID = registerNothing(Tiles.STRUCTURE_VOID);
    public static final TileDropTable<BedTile> BED = registerItSelf(Tiles.BED);
    public static final TileDropTable<Tile> RED_BRICKS = register(Tiles.RED_BRICKS);

    private static <T extends Tile> TileDropTable<T> register(T tile) {
        TileDropTable<T> dropTable = new TileDropTable<>(tile, Registry.getTileName(tile));
        return Registry.registerTileDropTable(tile, dropTable);
    }
    private static <T extends Tile> TileDropTable<T> registerNothing(T tile) {
        TileDropTable<T> dropTable = new TileDropTable<>();
        return Registry.registerTileDropTable(tile, dropTable);
    }

    private static <T extends Tile> TileDropTable<T> registerItSelf(T tile) {
        return Registry.registerTileDropTable(tile, new TileDropTable<>(tile));
    }
    private static <T extends Tile> TileDropTable<T> registerOther(T tile, Tile dropTile) {
        return Registry.registerTileDropTable(tile, new TileDropTable<>(tile, dropTile));
    }

    public static <T extends Tile> TileDropTable<T> get(T tile) {
        return Registry.getTileDropTable(tile);
    }

}
