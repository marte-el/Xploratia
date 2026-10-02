package tiles;

import entity.EntityType;
import entity.player.Player;
import entity.player.actions.TileBreakOnContext;
import items.ItemTypes;
import org.jetbrains.annotations.Nullable;
import tiles.states.BooleanProperty;
import tiles.states.TileStateContext;
import tiles.states.TileStatesProperties;
import tiles.states.models.TileModels;
import tiles.tile_entities.LimitedSpawnerTileEntity;
import tiles.tile_entities.OneMobSpawnerTileEntity;
import tiles.tile_entities.SpawnerTileEntity;
import world.Chunk;
import world.World;

public class LimitedSpawnerTile extends Tile {

    public BooleanProperty ACTIVE = TileStatesProperties.ACTIVE;


    public LimitedSpawnerTile() {
        super(new TileBehavior.Properties().hasCollision().L1Placeable().hardness(50).correctTool(ItemTypes.PICKAXE));

        this.possibleStates.add(ACTIVE);
    }

    @Override
    public void place(Player player, int tileX, int tileY, int layer, @Nullable TileStateContext stateContext, @Nullable TilePlaceContext placeContext, @Nullable EntityType entityType) {
        super.place(player, tileX, tileY, layer, new TileStateContext(this).setValue(TileStatesProperties.ACTIVE, false), placeContext, entityType);
        World world = player.getWorld();
        Chunk chunk = world.getChunkIn(tileX, tileY);
        LimitedSpawnerTileEntity te = new LimitedSpawnerTileEntity(tileX, tileY, layer, entityType, world);
        if (!te.toRemove) chunk.tileEntityManager.addTileEntity(te);
    }

    @Override
    public void breakT(Player player, int tileX, int tileY, int layer) {
        super.breakT(player, tileX, tileY, layer);
        World world = player.getWorld();
        Chunk chunk = world.getChunkIn(tileX, tileY);
        chunk.tileEntityManager.removeTileEntityAt(tileX, tileY, layer);
    }

    @Override
    public void breakDropT(Player player, int tileX, int tileY, int layer, TileBreakOnContext ctx) {
        super.breakDropT(player, tileX, tileY, layer, ctx);
        World world = player.getWorld();
        Chunk chunk = world.getChunkIn(tileX, tileY);
        chunk.tileEntityManager.removeTileEntityAt(tileX, tileY, layer);
    }

    @Override
    public void update(World wld, int tileX, int tileY, int layer) {
        Chunk chunk = wld.getChunkIn(tileX, tileY);
        LimitedSpawnerTileEntity tileEntity = chunk.tileEntityManager.getTileEntityAt(tileX, tileY, layer);
        TileStateContext newCtx = new TileStateContext(this);
        newCtx.setValue(ACTIVE, tileEntity.activated);
        wld.setMeta(tileX, tileY, layer, TileModels.LIMITED_SPAWNER.getMeta(newCtx));
    }


}
