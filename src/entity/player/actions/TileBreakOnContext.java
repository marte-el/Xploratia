package entity.player.actions;

import HUD.HotbarPanel;
import entity.player.Player;
import items.ItemTypes;
import items.Tool;
import items.ToolAndWeaponsLevels;
import main.KeyHandler;

public class TileBreakOnContext {

    HotbarPanel hotbar;
    Player player;
    KeyHandler keyH;

    public TileBreakOnContext(Player player) {
        this.player = player;
        this.hotbar = player.hotbarPanel;
        this.keyH = player.keyH;
    }

    public ItemTypes getItemType() {
        return hotbar.getItemInHand().getItem().type;
    }

    public boolean hasTool() {
        return hotbar.getItemInHand().getItem().type.isTool();
    }

    @SuppressWarnings("unchecked")
    public <T extends Tool> ToolAndWeaponsLevels getToolOrWeaponLevel() {
        if (hasTool()) {
            T tool = (T) hotbar.getItemInHand().getItem();
            return tool.getLevel();
        } else return ToolAndWeaponsLevels.NAT;
    }



}
