package tiles.tile_entities;

import HUD.ItemStack;
import main.Registry;
import tiles.Tiles;
import tiles.states.TileStateContext;
import tiles.states.TileStatesProperties;
import tiles.states.models.TileModels;
import tiles.states.property_enums.ChestType;
import tiles.states.property_enums.FacingDir;
import util.loot_tables.chests.ChestLootTableTypes;
import world.World;

import javax.swing.*;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.List;
import java.util.Random;

public class LootChestTileEntity extends ChestTileEntity {

    public ChestLootTableTypes lootTableType;

    public LootChestTileEntity(int posX, int posY, int layer, World world) {
        super(posX, posY, layer, world);
        String input = JOptionPane.showInputDialog(null, "Insert the id/name of the desired Loot Table: ", "Loot Table", JOptionPane.QUESTION_MESSAGE);
        if (isInt(input)) {
            lootTableType = ChestLootTableTypes.get(Integer.parseInt(input));
        } else lootTableType = ChestLootTableTypes.get(input);
        if (lootTableType == null) lootTableType = ChestLootTableTypes.get(0);
    }
    public LootChestTileEntity(int posX, int posY, int layer, World world, ChestLootTableTypes type) {
        super(posX, posY, layer, world);
        lootTableType = type;
    }

    private boolean isInt(String s) {
        try {
            Integer.parseInt(s);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    @Override
    public void save(DataOutputStream dos) throws IOException {
        super.save(dos);
        dos.writeUTF(lootTableType.getName());
    }

    @Override
    public void load(DataInputStream dis) throws IOException {
        super.load(dis);
        lootTableType = ChestLootTableTypes.get(dis.readUTF());
    }

    @Override
    public String getType() {
        return "loot_chest";
    }

    @Override
    public TileEntity copy() {
        LootChestTileEntity copy = new LootChestTileEntity(posX, posY, layer, world, lootTableType);
        copy.getInventory().copyOf(this.getInventory());
        return copy;
    }

    public void use(World world) {
        chunk.tileEntityManager.removeTileEntity(this);
        chunk.tileEntityManager.addTileEntity(new ChestTileEntity(posX, posY, layer, world));
        ChestTileEntity newChestTE = chunk.tileEntityManager.getTileEntityAt(posX, posY, layer);
        Random rand = new Random((long) posX * 563463073L ^ (long) posY * 98674216343L ^ world.chestLootTablesSeed);
        List<ItemStack> stacks = Registry.getChestLootTable(lootTableType).generate(rand);

        for (ItemStack stack : stacks) {
            newChestTE.inventory.addItemStack(stack);
        }
        LootChestTileEntity neighbor = getNeighbor();
        if (neighbor != null) {
            world.setTile(neighbor.posX, neighbor.posY, neighbor.layer, Tiles.CHEST);
            neighbor.use(world);
        }

    }

    public LootChestTileEntity getNeighbor() {
        TileStateContext ctx = TileModels.createContext(Tiles.LOOT_CHEST, world.getTileMeta(posX, posY, layer));
        ChestType type = ctx.getValue(TileStatesProperties.CHEST_TYPE);
        if (type == ChestType.SINGLE) return null;
        FacingDir facing = ctx.getValue(TileStatesProperties.FACING);
        TileEntity te = switch (facing) {
            case NORTH -> type == ChestType.LEFT ? world.getTileEntity(posX+1, posY, layer) : world.getTileEntity(posX-1, posY, layer);
            case SOUTH -> type != ChestType.LEFT ? world.getTileEntity(posX+1, posY, layer) : world.getTileEntity(posX-1, posY, layer);
            case EAST -> type == ChestType.LEFT ? world.getTileEntity(posX, posY+1, layer) : world.getTileEntity(posX, posY-1, layer);
            case WEST -> type != ChestType.LEFT ? world.getTileEntity(posX, posY+1, layer) : world.getTileEntity(posX, posY-1, layer);
        };
        if (te instanceof LootChestTileEntity lootChest) return lootChest;
        return null;
    }
}