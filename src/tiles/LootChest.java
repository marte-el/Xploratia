package tiles;

import HUD.ItemStack;
import entity.EntityType;
import entity.player.Player;
import entity.player.actions.TileBreakOnContext;
import main.Registry;
import org.jetbrains.annotations.Nullable;
import tiles.states.TileStateContext;
import tiles.states.models.TileModels;
import tiles.states.property_enums.ChestType;
import tiles.states.property_enums.FacingDir;
import tiles.tile_entities.ChestTileEntity;
import tiles.tile_entities.LootChestTileEntity;
import world.Chunk;
import world.World;

import java.util.List;
import java.util.Random;

public class LootChest extends ChestTile {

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
            world.setMeta(tileX, tileY, layer, meta);
        }
    }

    @Override
    public void breakDropT(Player player, int tileX, int tileY, int layer, TileBreakOnContext ctx) {
        Chunk chunk = player.getWorld().getChunkIn(tileX, tileY);
        player.getWorld().setTile(tileX, tileY, layer, Tiles.CHEST);
        LootChestTileEntity lootChestTE = chunk.tileEntityManager.getTileEntityAt(tileX, tileY, layer);
        chunk.tileEntityManager.removeTileEntity(lootChestTE);
        ChestTileEntity newChestTE = new ChestTileEntity(tileX, tileY, layer, player.getWorld());
        chunk.tileEntityManager.addTileEntity(newChestTE);
        Random rand = new Random((long) tileX * 563463073L ^ (long) tileY * 98674216343L ^ player.world.chestLootTablesSeed);
        List<ItemStack> stacks = Registry.getChestLootTable(lootChestTE.lootTableType).generate(rand);

        for (ItemStack stack : stacks) {
            newChestTE.addInventoryStack(stack);
        }

        super.breakDropT(player, tileX, tileY, layer, ctx);
    }

    @Override
    public void use(Player player, int worldX, int worldY, int layer) {
        World world = player.getWorld();
        world.setTile(worldX, worldY, layer, Tiles.CHEST);

        LootChestTileEntity lootChestTE = world.getChunkIn(worldX, worldY).tileEntityManager.getTileEntityAt(worldX, worldY, layer);
        lootChestTE.use(world);

        Tiles.CHEST.use(player, worldX, worldY, layer);
    }
}
