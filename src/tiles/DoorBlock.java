package tiles;

import entity.EntityType;
import entity.player.Player;
import org.jetbrains.annotations.Nullable;
import tiles.states.models.TileModel;
import tiles.states.models.TileModels;
import tiles.states.property_enums.FacingDir;
import tiles.states.property_enums.Hinge;
import tiles.states.*;
import util.Quadrant;
import world.Chunk;
import world.World;

public class DoorBlock extends Tile {

    public EnumProperty<FacingDir> FACING = TileStatesProperties.FACING;
    public EnumProperty<Hinge> HINGE = TileStatesProperties.HINGE;
    public BooleanProperty OPEN = TileStatesProperties.OPEN;


    public DoorBlock(TileBehavior.Properties properties) {
        super(properties);
        possibleStates.add(OPEN);
        possibleStates.add(FACING);
        possibleStates.add(HINGE);
    }

    private TileStateContext getDefaultState() {
        TileStateContext defaultState = new TileStateContext(this);
        defaultState.setValue(OPEN, false).setValue(HINGE, Hinge.LEFT).setValue(FACING, FacingDir.NORTH);
        return defaultState;
    }

    @Override
    public void use(World world, int worldX, int worldY, int layer) {
        Chunk c = world.getChunkIn(worldX, worldY);
        if (c == null) return;

        int meta = world.getTileMeta(worldX, worldY, 1);
        TileModel<DoorBlock> model = TileModels.DOOR;
        TileStateContext ctx = model.getState(meta);
        boolean current = ctx.getValue(OPEN);
        TileStateContext newCtx = model.findState(OPEN, !current, ctx);
        world.setMeta(worldX, worldY, 1, model.getMeta(newCtx));

        c.dirty = true;
        c.dirtySave = true;
    }

    @Override
    public void place(Player player, int tileX, int tileY, int layer, @Nullable TileStateContext stateContext, TilePlaceContext placeContext, @Nullable EntityType entityType) {
        World world = player.getWorld();
        world.setTile(tileX, tileY, layer, this);
        if (stateContext != null && placeContext == null) {
            world.setMeta(tileX, tileY, layer, TileModels.DOOR.getMeta(stateContext));
        } else if (placeContext != null && stateContext == null) {
            TileStateContext newStateCtx = getDefaultState();
            newStateCtx.setValue(FACING, placeContext.getFacingDirection());
            newStateCtx.setValue(HINGE, getHinge(placeContext));
            /*
            System.out.println("Searching state: " + newStateCtx);
            System.out.println("Available states in the model:");
            for (Map.Entry<Integer, TileStateContext> e : TileModels.DOOR.stateByMeta.entrySet()) {
                System.out.println("  meta=" + e.getKey() + " → " + e.getValue());
            }
            */
            world.setMeta(tileX, tileY, layer, TileModels.DOOR.getMeta(newStateCtx));
        }
    }

    private Hinge getHinge(TilePlaceContext placeContext) {
        Quadrant q = placeContext.getTileQuadrant();
        FacingDir direction = placeContext.getFacingDirection();
        return switch (direction) {
            case NORTH -> q == Quadrant.FIRST || q == Quadrant.FOURTH ? Hinge.LEFT : Hinge.RIGHT;
            case EAST -> q == Quadrant.THIRD || q == Quadrant.FOURTH ? Hinge.LEFT : Hinge.RIGHT;
            case SOUTH -> q == Quadrant.SECOND || q == Quadrant.THIRD ? Hinge.LEFT : Hinge.RIGHT;
            case WEST -> q == Quadrant.FIRST || q == Quadrant.SECOND ? Hinge.LEFT : Hinge.RIGHT;
        };
    }
}


