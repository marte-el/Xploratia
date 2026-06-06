package tiles;

import entity.EntityType;
import entity.player.Player;
import org.jetbrains.annotations.Nullable;
import tiles.states.EnumProperty;
import tiles.states.TileStateContext;
import tiles.states.TileStatesProperties;
import tiles.states.models.TileModels;
import tiles.states.property_enums.TreeTypes;
import world.Chunk;
import world.World;

public class Tree extends Tile {
    public static EnumProperty<TreeTypes> TREE_TYPE = TileStatesProperties.TREE_TYPE;

    public Tree(TileBehavior.Properties tileBehavior) {
        super(tileBehavior);
        possibleStates.add(TREE_TYPE);
    }

    @Override
    public void place(Player player, int tileX, int tileY, int layer, @Nullable TileStateContext stateContext, @Nullable TilePlaceContext placeContext, @Nullable EntityType entityType) {}

    public void generate(World world, int tileX, int tileY, int layer, TreeTypes type) {
        world.setTile(tileX, tileY, layer, this);
        TileStateContext ctx = new TileStateContext(this);
        ctx.setValue(TREE_TYPE, type);
        world.setMeta(tileX, tileY, layer, TileModels.TREE.getMeta(ctx));

    }
    public void generate(Chunk chunk, int tileX, int tileY, int layer, TreeTypes type) {
        chunk.setBlock(tileX - chunk.chunkX * Chunk.defaultSize, tileY - chunk.chunkY * Chunk.defaultSize, layer, "tree");
        TileStateContext ctx = new TileStateContext(this);
        ctx.setValue(TREE_TYPE, type);
        chunk.setMeta(tileX - chunk.chunkX * Chunk.defaultSize, tileY - chunk.chunkY * Chunk.defaultSize, layer, TileModels.TREE.getMeta(ctx));
        System.out.println("generated: " + tileX + " " + tileY + " " + ctx + " " + TileModels.TREE.getMeta(ctx));
    }

}
