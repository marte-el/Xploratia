package tiles;

import entity.EntityType;
import entity.player.Player;
import org.jetbrains.annotations.Nullable;
import tiles.states.TileStateContext;
import tiles.states.models.TileModels;
import tiles.states.property_enums.ChestType;
import tiles.states.property_enums.FacingDir;
import tiles.tile_entities.LootChestTileEntity;
import util.loot_tables.ChestLootTableTypes;
import world.Chunk;
import world.World;

public class LootChest extends ChestTile {

    ChestLootTableTypes lootTableType;

    public LootChest() {
        super();
    }


    @Override
    public void place(Player player, int tileX, int tileY, int layer, @Nullable TileStateContext stateContext, @Nullable TilePlaceContext placeContext, @Nullable EntityType entityType) {
        World world = player.getWorld();
        Chunk chunk = world.getChunkIn(tileX, tileY);
        ChestType left = null;
        ChestType right = null;
        ChestType bottom = null;
        ChestType top = null;
        if (world.getTile(tileX-1, tileY, layer) == this) left = TileModels.getModel(Tiles.CHEST).getState(world.getTileMeta(tileX-1, tileY, layer)).getValue(CHEST_TYPE);
        if (world.getTile(tileX+1, tileY, layer) == this) right = TileModels.getModel(Tiles.CHEST).getState(world.getTileMeta(tileX+1, tileY, layer)).getValue(CHEST_TYPE);
        if (world.getTile(tileX, tileY-1, layer) == this) top = TileModels.getModel(Tiles.CHEST).getState(world.getTileMeta(tileX, tileY-1, layer)).getValue(CHEST_TYPE);
        if (world.getTile(tileX, tileY+1, layer) == this) bottom = TileModels.getModel(Tiles.CHEST).getState(world.getTileMeta(tileX, tileY+1, layer)).getValue(CHEST_TYPE);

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

        player.getWorld().setTile(tileX, tileY, layer, this); // Tile place method
        chunk.tileEntityManager.addTileEntity(new LootChestTileEntity(tileX, tileY, layer, world));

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
    public void use(World world, int worldX, int worldY, int layer) {
        world.setTile(worldX, worldY, layer, Tiles.CHEST);

        LootChestTileEntity lootChestTE = world.getChunkIn(worldX, worldY).tileEntityManager.getTileEntityAt(worldX, worldY, layer);
        lootChestTE.use();

        Tiles.CHEST.use(world, worldX, worldY, layer);
    }
}
