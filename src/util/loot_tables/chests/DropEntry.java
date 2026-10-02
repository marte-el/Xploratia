package util.loot_tables.chests;

import items.ItemTypes;
import items.ToolAndWeaponsLevels;
import util.loot_tables.tiles.Drop;

import java.util.List;

public class DropEntry {
    public List<Drop> drops;
    public ItemTypes tool;
    public ToolAndWeaponsLevels level;

    public DropEntry(List<Drop> drops, ItemTypes tool, ToolAndWeaponsLevels level) {
        this.drops = drops;
        this.tool = tool;
        this.level = level;
    }
}
