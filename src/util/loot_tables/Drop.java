package util.loot_tables;

import items.Item;
import items.ItemTypes;
import items.ToolAndWeaponsLevels;

import java.util.Random;

public class Drop {

    Item item;
    int weight, min, max;
    ItemTypes tool;
    ToolAndWeaponsLevels level;

    public Drop(Item item, int min, int max, int weight, ItemTypes tool, ToolAndWeaponsLevels level) {
        this.item = item;
        this.min = min;
        this.max = max;
        this.tool = tool;
        this.level = level;
        this.weight = weight;
    }

    public int getRandomAmount(Random random) {
        if (max == 0 && min == 0) return 0;
        if (min == max) return min;
        return random.nextInt(max - min) + min;
    }

}
