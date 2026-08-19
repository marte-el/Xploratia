package HUD;

import items.Item;
import items.Items;
import main.Registry;

public class ItemStack {
    public static final ItemStack EMPTY = new ItemStack();

    private String itemName;
    private int amount;
    private Item item;
    public static final ItemStack nullStack = new ItemStack();

    public ItemStack(String itemName, int amount) {
        this.itemName = itemName;
        this.amount = amount;
        this.item = Registry.getItem(itemName);
    }

    public ItemStack(Item item, int amount) {
        this.item = item;
        this.itemName = Registry.getItemName(item);
        this.amount = amount;
    }

    public ItemStack() {
        this.itemName = Items.nullIt;
        this.amount = 0;
        this.item = Items.NULL;
    }

    public void update() {
        item = Registry.getItem(itemName);
        if (item == Items.NULL) {
            itemName = Items.nullIt;
            amount = 0;
        }
    }

    public Item getItem() {
        item = Registry.getItem(itemName);
        return item;
    }

    public int getAmount() {
        return amount;
    }

    public String getItemName() {
        return itemName;
    }

    public void setItemName(String itemName) {
        this.itemName = itemName;
        update();
    }

    public void setAmount(int amount) {
        this.amount = amount;
        update();
    }

    public int getMaxStack() {
        return item.maxStack;
    }

    public void grow(int amount) {
        this.amount += amount;
        update();
    }

    public void shrink(int amount) {
        grow(-amount);
    }

    public void setItem(Item item) {
        this.item = item;
        this.itemName = Registry.getItemName(item);
        update();
    }

    public void setEmpty() {
        setItem(Items.NULL);
        setAmount(0);
        update();
    }

    public boolean isEmpty() {
        update();
        return item == Items.NULL || amount <= 0;
    }

    public ItemStack copy() {
        return new ItemStack(itemName, amount);
    }
}
