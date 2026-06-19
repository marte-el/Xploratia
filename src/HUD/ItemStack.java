package HUD;

import items.Item;
import items.Items;
import main.Registry;

public class ItemStack {
    public String itemName;
    public int amount;
    public Item item;
    public static final ItemStack nullStack = new ItemStack();
    public int maxStack;

    public ItemStack(String itemName, int amount) {
        this.itemName = itemName;
        this.amount = amount;
        this.item = Registry.getItem(itemName);
        this.maxStack = item.maxStack;
    }

    public ItemStack(Item item, int amount) {
        this.item = item;
        this.itemName = Registry.getItemName(item);
        this.amount = amount;
        this.maxStack = item.maxStack;
    }

    public ItemStack() {
        this.itemName = Items.nullIt;
        this.amount = 0;
        this.item = Items.NULL;
        this.maxStack = item.maxStack;
    }

    public void update() {
        if (amount == 0) {
            itemName = Items.nullIt;
        }
        item = Registry.getItem(itemName);
        maxStack = item.maxStack;
    }

    public Item getItem() {
        item = Registry.getItem(itemName);
        return item;
    }
}
