package util.loot_tables;

import HUD.ItemStack;
import items.Item;
import items.Items;
import main.Registry;

import java.util.Objects;
import java.util.Random;


public class LootEntry {

    String itemName;
    int weight;
    int min, max;

    public LootEntry(String itemName, int weight, int min, int max) {
        this.itemName = itemName;
        this.weight = weight;
        this.min = min;
        this.max = max;
    }

    public boolean isEmpty() {
        return Objects.equals(itemName, Items.nullIt);
    }

    public ItemStack createStack(Random random) {
        Item item = Registry.getItem(itemName);
        int count = random.nextInt(max - min + 1) + min;
        return new ItemStack(item, count);
    }



}
