package util.loot_tables;

import HUD.ItemStack;
import entity.player.actions.TileBreakOnContext;
import items.ItemTypes;
import items.ToolAndWeaponsLevels;
import main.Registry;
import tiles.Tile;
import tiles.TileTags;

public class TileDropTable <T extends Tile> extends DropTable {

    ItemStack toolDrop;
    ItemTypes correctTool;
    ToolAndWeaponsLevels toolLevel;
    T tile;

    public TileDropTable(T tile) {
        super();
        this.tile = tile;

        boolean hasTool = tile.correctTool != null && tile.correctTool.isTool();
        correctTool = hasTool ? tile.correctTool : ItemTypes.NO_CORRECT_TOOL;

        if (hasTool) {
            if (tile.hasTag(TileTags.NEEDS_STONE_TOOL)) this.toolLevel = ToolAndWeaponsLevels.STONE;
            else if (tile.hasTag(TileTags.NEEDS_IRON_TOOL)) this.toolLevel = ToolAndWeaponsLevels.IRON;
            else this.toolLevel = ToolAndWeaponsLevels.WOODEN;
        }

    }


    public DropTable setCustomToolDrop(ItemTypes toolType, ToolAndWeaponsLevels level, ItemStack stack) {
        if (toolDrop != null) throw new IllegalStateException("Tool drop already defined");
        toolDrop = stack;
        correctTool = toolType;
        toolLevel = level;
        dropTable.add(stack);

        return this;
    }

    public DropTable setToolDrop(ItemStack stack) {
        if (toolDrop != null) throw new IllegalStateException("Tool drop already defined");
        toolDrop = stack;
        dropTable.add(stack);

        return this;
    }

    public DropTable setDropTileTool() {
        if (toolDrop != null) throw new IllegalStateException("Tool drop already defined");
        ItemStack stack = new ItemStack(Registry.getTileName(tile), 1);

        return setToolDrop(stack);
    }

    @Override
    public ItemStack getDrop(TileBreakOnContext ctx) {
        if (ctx.hasTool()) {
            if (ctx.getItemType() == correctTool && ctx.getToolOrWeaponLevel().isGreaterOrEqualThan(toolLevel)) return toolDrop;
            else return defaultDrop;
        } else return defaultDrop;
    }
}
