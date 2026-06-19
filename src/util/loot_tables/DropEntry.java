package util.loot_tables;

import items.ItemTypes;
import items.ToolAndWeaponsLevels;

import java.util.List;

public class DropEntry {
    List<Drop> drops;
    ItemTypes tool;
    ToolAndWeaponsLevels level;

    public DropEntry(List<Drop> drops, ItemTypes tool, ToolAndWeaponsLevels level) {
        this.drops = drops;
        this.tool = tool;
        this.level = level;
    }
}
