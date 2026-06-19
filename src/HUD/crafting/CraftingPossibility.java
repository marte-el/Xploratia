package HUD.crafting;

import HUD.Inventory;
import HUD.ItemStack;

import java.util.List;

public class CraftingPossibility {

    List<CraftingResource> stacks;
    int resultAmount;

    public CraftingPossibility(List<CraftingResource> stacks, int resultAmount) {
        this.stacks = stacks;
        this.resultAmount = resultAmount;
    }

    public boolean isCraftable(Inventory inv) {
        for (CraftingResource stack : stacks) {
            if (!stack.hasMinAmountIn(inv)) return false;
        }
        return true;
    }



}
