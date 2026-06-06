package util.loot_tables;

import HUD.ItemStack;
import entity.player.actions.TileBreakOnContext;

import java.util.ArrayList;
import java.util.List;

public abstract class DropTable {

    List<ItemStack> dropTable;
    ItemStack defaultDrop;



    public DropTable() {
        dropTable = new ArrayList<>();
    }

    @SuppressWarnings("unchecked")
    public <D extends DropTable> D setDefaultDrop(ItemStack itemStack) {
        if (defaultDrop != null) throw new IllegalStateException("Default drop already defined");
        defaultDrop = itemStack;
        dropTable.add(itemStack);
        return (D) this;
    }

    public abstract ItemStack getDrop(TileBreakOnContext ctx);

    public ItemStack getDefaultDrop() {
        return this.defaultDrop;
    }


}
