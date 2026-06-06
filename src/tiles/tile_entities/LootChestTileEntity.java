package tiles.tile_entities;

import HUD.ItemStack;
import main.Registry;
import util.loot_tables.ChestLootTableTypes;
import world.World;

import javax.swing.*;
import java.util.List;

public class LootChestTileEntity extends ChestTileEntity {

    public ChestLootTableTypes lootTableType;

    public LootChestTileEntity(int posX, int posY, int layer, World world) {
        super(posX, posY, layer, world);
        String input = JOptionPane.showInputDialog(null, "Insert the id/name of the desired Loot Table: ", "Loot Table", JOptionPane.QUESTION_MESSAGE);

        if (isInt(input)) {
            lootTableType = ChestLootTableTypes.get(Integer.parseInt(input));
        } else lootTableType = ChestLootTableTypes.get(input);
    }

    private boolean isInt(String s) {
        try {
            Integer.parseInt(s);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    public void use() {
        chunk.tileEntityManager.removeTileEntity(this);
        chunk.tileEntityManager.addTileEntity(new ChestTileEntity(posX, posY, layer, world));
        ChestTileEntity newChestTE = chunk.tileEntityManager.getTileEntityAt(posX, posY, layer);

        List<ItemStack> stacks = Registry.getChestLootTable(lootTableType).generate(world.chestLootTablesRandom);

        for (ItemStack stack : stacks) {
            newChestTE.inventory.addItemStack(stack);
        }

    }
}
