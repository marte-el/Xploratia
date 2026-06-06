package util.loot_tables;

import HUD.ItemStack;
import items.Items;
import main.Registry;
import tiles.*;

public class TileDropTables {

    public static final TileDropTable<Tile> GRASS = registerItSelf(Tiles.GRASS);
    public static final TileDropTable<Tile> BRICKS = registerItSelf(Tiles.BRICKS);
    public static final TileDropTable<DoorBlock> DOOR = registerItSelf(Tiles.DOOR);
    public static final TileDropTable<SpawnerTile> SPAWNER = register(Tiles.SPAWNER, new TileDropTable<>(Tiles.SPAWNER).setDefaultDrop(new ItemStack(Items.nullIt, 0)));
    public static final TileDropTable<ChestTile> CHEST = registerItSelf(Tiles.CHEST);
    public static final TileDropTable<Tile> STONE = registerItSelfWithTool(Tiles.STONE);

    private static <T extends Tile> TileDropTable<T> register(T tile, TileDropTable<T> dropTable) {
        return Registry.registerTileDropTable(tile, dropTable);
    }

    private static <T extends Tile> TileDropTable<T> registerItSelf(T tile) {
        return register(tile, new TileDropTable<>(tile).setDefaultDrop(new ItemStack(Registry.getTileName(tile), 1)));
    }

    private static <T extends Tile> TileDropTable<T> registerItSelfWithTool(T tile) {
        System.out.println("REG ");
        return register(tile, new TileDropTable<>(tile).setDropTileTool().setDefaultDrop(new ItemStack(Items.nullIt, 0)));
    }

    public static <T extends Tile> TileDropTable<T> get(T tile) {
        return Registry.getTileDropTable(tile);
    }

}
