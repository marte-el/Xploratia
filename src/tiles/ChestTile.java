package tiles;

import HUD.ContainerInventory;
import HUD.ItemStack;
import entity.EntityType;
import entity.player.Player;
import entity.player.actions.TileBreakOnContext;
import items.ItemTypes;
import items.Items;
import main.GamePanel;
import org.jetbrains.annotations.Nullable;
import tiles.states.EnumProperty;
import tiles.states.TileStateContext;
import tiles.states.TileStatesProperties;
import tiles.states.models.TileModels;
import tiles.states.property_enums.ChestType;
import tiles.states.property_enums.FacingDir;
import tiles.tile_entities.ChestTileEntity;
import world.Chunk;
import world.TileEntityManager;
import world.World;

public class ChestTile extends Tile {

    public static EnumProperty<FacingDir> FACING = TileStatesProperties.FACING;
    public static EnumProperty<ChestType> CHEST_TYPE = TileStatesProperties.CHEST_TYPE;

    public ChestTile() {
        super(TileBehavior.Properties.of().hasCollision().L1Placeable().L0Placeable().usable().correctTool(ItemTypes.AXE));
        possibleStates.add(FACING);
        possibleStates.add(CHEST_TYPE);
    }

    TileStateContext getDefaultState() {
        TileStateContext defaultState = new TileStateContext(this);
        defaultState.setValue(FACING, FacingDir.NORTH).setValue(CHEST_TYPE, ChestType.SINGLE);
        return defaultState;
    }

    @Override
    public void place(Player player, int tileX, int tileY, int layer, @Nullable TileStateContext stateContext, @Nullable TilePlaceContext placeContext, @Nullable EntityType entityType) {
        World world = player.getWorld();
        Chunk chunk = world.getChunkIn(tileX, tileY);
        ChestType left = null;
        ChestType right = null;
        ChestType bottom = null;
        ChestType top = null;
        if (world.getTile(tileX-1, tileY, layer) == this) left = TileModels.getModel(this).getState(world.getTileMeta(tileX-1, tileY, layer)).getValue(CHEST_TYPE);
        if (world.getTile(tileX+1, tileY, layer) == this) right = TileModels.getModel(this).getState(world.getTileMeta(tileX+1, tileY, layer)).getValue(CHEST_TYPE);
        if (world.getTile(tileX, tileY-1, layer) == this) top = TileModels.getModel(this).getState(world.getTileMeta(tileX, tileY-1, layer)).getValue(CHEST_TYPE);
        if (world.getTile(tileX, tileY+1, layer) == this) bottom = TileModels.getModel(this).getState(world.getTileMeta(tileX, tileY+1, layer)).getValue(CHEST_TYPE);

        FacingDir playerFacing = null;
        if (placeContext != null) playerFacing = placeContext.getFacingDirection();

        switch (playerFacing) {
            case NORTH, SOUTH -> {
                if (world.getTile(tileX, tileY-1, layer) == this) return;
                if (world.getTile(tileX, tileY+1, layer) == this) return;
                if (world.getTile(tileX-1, tileY, layer) == this && left != ChestType.SINGLE) return;
                if (world.getTile(tileX+1, tileY, layer) == this && right != ChestType.SINGLE) return;
            }
            case EAST, WEST -> {
                if (world.getTile(tileX-1, tileY, layer) == this) return;
                if (world.getTile(tileX+1, tileY, layer) == this) return;
                if (world.getTile(tileX, tileY-1, layer) == this && top != ChestType.SINGLE) return;
                if (world.getTile(tileX, tileY+1, layer) == this && bottom != ChestType.SINGLE) return;

            }
            case null -> {}
        }

        super.place(player, tileX, tileY, layer, stateContext, placeContext, entityType);
        chunk.tileEntityManager.addTileEntity(new ChestTileEntity(tileX, tileY, layer, world));

        if (stateContext != null && placeContext == null) {
            world.setMeta(tileX, tileY, layer, TileModels.CHEST.getMeta(stateContext));
        } else if (placeContext != null && stateContext == null) {
            TileStateContext newStateCtx = getDefaultState();
            newStateCtx.setValue(FACING, placeContext.getFacingDirection());
            /*
            System.out.println("Searching state: " + newStateCtx);
            System.out.println("Available states in the model:");
            for (Map.Entry<Integer, TileStateContext> e : TileModels.DOOR.stateByMeta.entrySet()) {
                System.out.println("  meta=" + e.getKey() + " → " + e.getValue());
            }
            */
            world.setMeta(tileX, tileY, layer, TileModels.CHEST.getMeta(newStateCtx));
            int meta = getCorrectMeta(world, tileX, tileY, layer);
            System.out.println("place: " + TileModels.CHEST.getState(meta));
            world.setMeta(tileX, tileY, layer, meta);


        }
    }

    @Override
    public void breakT(Player player, int tileX, int tileY, int layer) {
        super.breakT(player, tileX, tileY, layer);
        World world = player.getWorld();
        Chunk chunk = world.getChunkIn(tileX, tileY);
        TileEntityManager tEntMan = chunk.tileEntityManager;
        ChestTileEntity te = tEntMan.getTileEntityAt(tileX, tileY, layer);
        for (ItemStack is : te.getInventory().stacks) {
            if (is.item != Items.NULL) {
                chunk.eManager.spawnItem(tileX * GamePanel.tileSize, tileY * GamePanel.tileSize, is);
            }
        }
        chunk.tileEntityManager.removeTileEntityAt(tileX, tileY, layer);
    }

    @Override
    public void breakDropT(Player player, int tileX, int tileY, int layer, TileBreakOnContext ctx) {
        World world = player.getWorld();
        Chunk chunk = world.getChunkIn(tileX, tileY);
        chunk.tileEntityManager.removeTileEntityAt(tileX, tileY, layer);
        super.breakDropT(player, tileX, tileY, layer, ctx);
    }

    @Override
    public void use(World world, int worldX, int worldY, int layer) {
        world.getChunkIn(worldX, worldY).tileEntityManager.getTileEntityAt(worldX, worldY, layer).use(world);
        System.out.println("used");
    }

    public boolean isLeft(World wld, int tileX, int tileY, int layer) {
        return TileModels.CHEST.getState(wld.getTileMeta(tileX, tileY, layer)).getValue(CHEST_TYPE) == ChestType.LEFT;
    }

    public ContainerInventory getSecondContainer(World wld, int tileX, int tileY, int layer) {
        TileStateContext ctx = TileModels.getModel(this).getState(wld.getTileMeta(tileX, tileY, layer));
        ChestType type = ctx.getValue(CHEST_TYPE);
        if (type == ChestType.SINGLE) return null;
        FacingDir facing = ctx.getValue(FACING);

        switch (facing) {
            case NORTH -> {
                if (type == ChestType.RIGHT) {
                    ChestTileEntity te = wld.getTileEntity(tileX - 1, tileY, layer);
                    return te.getContainer();
                } else if (type == ChestType.LEFT) {
                    ChestTileEntity te = wld.getTileEntity(tileX + 1, tileY, layer);
                    return te.getContainer();
                }
            }
            case SOUTH -> {
                if (type == ChestType.RIGHT) {
                    ChestTileEntity te = wld.getTileEntity(tileX + 1, tileY, layer);
                    return te.getContainer();
                } else if (type == ChestType.LEFT) {
                    ChestTileEntity te = wld.getTileEntity(tileX - 1, tileY, layer);
                    return te.getContainer();
                }
            }
            case EAST -> {
                if (type == ChestType.RIGHT) {
                    ChestTileEntity te = wld.getTileEntity(tileX, tileY - 1, layer);
                    return te.getContainer();
                } else if (type == ChestType.LEFT) {
                    ChestTileEntity te = wld.getTileEntity(tileX, tileY + 1, layer);
                    return te.getContainer();
                }
            }
            case WEST -> {
                if (type == ChestType.RIGHT) {
                    ChestTileEntity te = wld.getTileEntity(tileX, tileY + 1, layer);
                    return te.getContainer();
                } else if (type == ChestType.LEFT) {
                    ChestTileEntity te = wld.getTileEntity(tileX, tileY - 1, layer);
                    return te.getContainer();
                }
            }
        }
        return null;
    }

    public int getCorrectMeta(World wld, int tileX, int tileY, int layer) {
        TileStateContext ctx = TileModels.getModel(this).getState(wld.getTileMeta(tileX, tileY, layer));
        FacingDir facing = ctx.getValue(FACING);
        ctx.setValue(CHEST_TYPE, ChestType.SINGLE);
        FacingDir fTop = null;
        FacingDir fRight = null;
        FacingDir fBottom = null;
        FacingDir fLeft = null;
        if (wld.getTile(tileX, tileY - 1, layer) == this)
            fTop = TileModels.getModel(this).getState(wld.getTileMeta(tileX, tileY - 1, layer)).getValue(FACING);
        if (wld.getTile(tileX + 1, tileY, layer) == this)
            fRight = TileModels.getModel(this).getState(wld.getTileMeta(tileX + 1, tileY, layer)).getValue(FACING);
        if (wld.getTile(tileX, tileY + 1, layer) == this)
            fBottom = TileModels.getModel(this).getState(wld.getTileMeta(tileX, tileY + 1, layer)).getValue(FACING);
        if (wld.getTile(tileX - 1, tileY, layer) == this)
            fLeft = TileModels.getModel(this).getState(wld.getTileMeta(tileX - 1, tileY, layer)).getValue(FACING);
        switch (facing) {
            case NORTH -> {
                if (wld.getTile(tileX - 1, tileY, layer) == this && fLeft == FacingDir.NORTH) {
                    ctx.setValue(CHEST_TYPE, ChestType.RIGHT);
                    wld.updateTile(tileX - 1, tileY, layer);
                } else if (wld.getTile(tileX + 1, tileY, layer) == this && fRight == FacingDir.NORTH) {
                    ctx.setValue(CHEST_TYPE, ChestType.LEFT);
                    wld.updateTile(tileX + 1, tileY, layer);
                }
            }
            case SOUTH -> {
                if (wld.getTile(tileX + 1, tileY, layer) == this && fRight == FacingDir.SOUTH) {
                    ctx.setValue(CHEST_TYPE, ChestType.RIGHT);
                    wld.updateTile(tileX + 1, tileY, layer);
                } else if (wld.getTile(tileX - 1, tileY, layer) == this && fLeft == FacingDir.SOUTH) {
                    ctx.setValue(CHEST_TYPE, ChestType.LEFT);
                    wld.updateTile(tileX - 1, tileY, layer);
                }
            }
            case EAST -> {
                if (wld.getTile(tileX, tileY - 1, layer) == this && fTop == FacingDir.EAST) {
                    ctx.setValue(CHEST_TYPE, ChestType.RIGHT);
                    wld.updateTile(tileX, tileY - 1, layer);
                } else if (wld.getTile(tileX, tileY + 1, layer) == this && fBottom == FacingDir.EAST) {
                    ctx.setValue(CHEST_TYPE, ChestType.LEFT);
                    wld.updateTile(tileX, tileY + 1, layer);
                }
            }
            case WEST -> {
                if (wld.getTile(tileX, tileY + 1, layer) == this && fBottom == FacingDir.WEST) {
                    ctx.setValue(CHEST_TYPE, ChestType.RIGHT);
                    wld.updateTile(tileX, tileY + 1, layer);
                } else if (wld.getTile(tileX, tileY - 1, layer) == this && fTop == FacingDir.WEST) {
                    ctx.setValue(CHEST_TYPE, ChestType.LEFT);
                    wld.updateTile(tileX, tileY - 1, layer);
                }
            }
        }
        System.out.println(ctx);
        return TileModels.getModel(this).getMeta(ctx);
    }

    @Override
    public <T extends Tile> void update(World wld, int tileX, int tileY, int layer) {
        System.out.println("upd");
        TileStateContext ctx = TileModels.getModel(this).getState(wld.getTileMeta(tileX, tileY, layer));
        FacingDir facing = ctx.getValue(FACING);
        ctx.setValue(CHEST_TYPE, ChestType.SINGLE);
        FacingDir fTop = null;
        FacingDir fRight = null;
        FacingDir fBottom = null;
        FacingDir fLeft = null;
        if (wld.getTile(tileX, tileY - 1, layer) == this)
            fTop = TileModels.getModel(this).getState(wld.getTileMeta(tileX, tileY - 1, layer)).getValue(FACING);
        if (wld.getTile(tileX + 1, tileY, layer) == this)
            fRight = TileModels.getModel(this).getState(wld.getTileMeta(tileX + 1, tileY, layer)).getValue(FACING);
        if (wld.getTile(tileX, tileY + 1, layer) == this)
            fBottom = TileModels.getModel(this).getState(wld.getTileMeta(tileX, tileY + 1, layer)).getValue(FACING);
        if (wld.getTile(tileX - 1, tileY, layer) == this)
            fLeft = TileModels.getModel(this).getState(wld.getTileMeta(tileX - 1, tileY, layer)).getValue(FACING);
        switch (facing) {
            case NORTH -> {
                if (wld.getTile(tileX - 1, tileY, layer) == this && fLeft == FacingDir.NORTH) {
                    ctx.setValue(CHEST_TYPE, ChestType.RIGHT);
                } else if (wld.getTile(tileX + 1, tileY, layer) == this && fRight == FacingDir.NORTH) {
                    ctx.setValue(CHEST_TYPE, ChestType.LEFT);
                }
            }
            case SOUTH -> {
                if (wld.getTile(tileX + 1, tileY, layer) == this && fRight == FacingDir.SOUTH) {
                    ctx.setValue(CHEST_TYPE, ChestType.RIGHT);
                } else if (wld.getTile(tileX - 1, tileY, layer) == this && fLeft == FacingDir.SOUTH) {
                    ctx.setValue(CHEST_TYPE, ChestType.LEFT);
                }
            }
            case EAST -> {
                if (wld.getTile(tileX, tileY - 1, layer) == this && fTop == FacingDir.EAST) {
                    ctx.setValue(CHEST_TYPE, ChestType.RIGHT);
                } else if (wld.getTile(tileX, tileY + 1, layer) == this && fBottom == FacingDir.EAST) {
                    ctx.setValue(CHEST_TYPE, ChestType.LEFT);
                }
            }
            case WEST -> {
                if (wld.getTile(tileX, tileY + 1, layer) == this && fBottom == FacingDir.WEST) {
                    ctx.setValue(CHEST_TYPE, ChestType.RIGHT);
                } else if (wld.getTile(tileX, tileY - 1, layer) == this && fTop == FacingDir.WEST) {
                    ctx.setValue(CHEST_TYPE, ChestType.LEFT);
                }
            }
        }
        wld.setMeta(tileX, tileY, layer, TileModels.getModel(this).getMeta(ctx));
    }
}
