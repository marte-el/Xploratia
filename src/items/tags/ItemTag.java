package items.tags;


import items.Item;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class ItemTag {

    public List<Item> items = new ArrayList<>();
    public String name;

    public ItemTag(String name) {
        this.name = name;
    }

    public void addItem(Item... item) {
        items.addAll(Arrays.asList(item));
    }

    public boolean hasItem(Item item) {
        for (Item i : items) {
            if (i == item) return true;
        }
        return false;
    }

}
