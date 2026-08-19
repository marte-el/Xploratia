package tiles;

import entity.EntityType;
import entity.player.Player;
import main.Registry;
import org.jetbrains.annotations.Nullable;
import tiles.states.TileStateContext;
import tiles.states.property_enums.TreeTypes;
import world.Chunk;
import world.World;

public class Tree extends Tile {

    public Tree(TileBehavior.Properties tileBehavior) {
        super(tileBehavior);
    }

    @Override
    public void place(Player player, int tileX, int tileY, int layer, @Nullable TileStateContext stateContext, @Nullable TilePlaceContext placeContext, @Nullable EntityType entityType) {}

    public void generate(World world, int tileX, int tileY, int layer, TreeTypes type) {
        Tree tree = switch (type) {
            case OAK -> Tiles.OAK_TREE;
            case BIRCH -> Tiles.BIRCH_TREE;
            case SPRUCE -> Tiles.SPRUCE_TREE;
        };
        world.setTile(tileX, tileY, layer, tree);

    }
    public static void generate(Chunk chunk, int tileX, int tileY, int layer, TreeTypes type) {
        String name = switch (type) {
            case OAK -> Registry.getTileName(Tiles.OAK_TREE);
            case BIRCH -> Registry.getTileName(Tiles.BIRCH_TREE);
            case SPRUCE -> Registry.getTileName(Tiles.SPRUCE_TREE);
        };
        chunk.setGenerateTile(tileX - chunk.chunkX * Chunk.defaultSize, tileY - chunk.chunkY * Chunk.defaultSize, layer, name);
    }

}
