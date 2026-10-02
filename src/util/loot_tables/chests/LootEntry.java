package util.loot_tables.chests;

import HUD.ItemStack;
import items.Item;
import items.tags.ItemTag;
import items.tags.ItemTags;
import items.Items;
import main.Registry;

import java.util.Objects;
import java.util.Random;


public class LootEntry {

    String itemOrTagName;
    int weight;
    int min, max;
    boolean isTag;

    public LootEntry(String itemOrTagName, int weight, int min, int max) {
        this.itemOrTagName = itemOrTagName;
        if (itemOrTagName.charAt(0) == '#') isTag = true;

        this.weight = weight;
        this.min = min;
        this.max = max;
    }

    public boolean isEmpty() {
        return Objects.equals(itemOrTagName, Items.nullIt);
    }

    public ItemStack createStack(Random random) {
        Item item;
        if (isTag) {
            ItemTag tag = ItemTags.getByName(itemOrTagName.substring(1));
            if (tag == null) throw new IllegalStateException("Couldn't find tag: ");
            item = tag.items.get(random.nextInt(tag.items.size()));

        } else item = Registry.getItem(itemOrTagName);

        int count = random.nextInt(max - min + 1) + min;
        return new ItemStack(item, count);
    }



}
