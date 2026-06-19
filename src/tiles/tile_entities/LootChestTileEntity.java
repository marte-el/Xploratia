package tiles.tile_entities;

import HUD.ItemStack;
import main.Registry;
import util.loot_tables.ChestLootTableTypes;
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

    public void use() {
        chunk.tileEntityManager.removeTileEntity(this);
        chunk.tileEntityManager.addTileEntity(new ChestTileEntity(posX, posY, layer, world));
        ChestTileEntity newChestTE = chunk.tileEntityManager.getTileEntityAt(posX, posY, layer);
        Random rand = new Random((long) posX * 563463073L ^ (long) posY * 98674216343L ^ world.chestLootTablesSeed);
        List<ItemStack> stacks = Registry.getChestLootTable(lootTableType).generate(rand);

        for (ItemStack stack : stacks) {
            newChestTE.inventory.addItemStack(stack);
        }

    }
}
