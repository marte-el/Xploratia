package HUD.crafting;


import HUD.Inventory;
import HUD.ItemStack;
import items.tags.ItemTags;

public class CraftingResource {

    String resourceName;
    boolean isTag;
    int amount;

    public CraftingResource(String itemOrTagName, int amount) {
        this.resourceName = itemOrTagName;
        this.amount = amount;
        isTag = itemOrTagName.toCharArray()[0] == '#';
    }

    public boolean hasMinAmountIn(Inventory inv) {
        if (!isTag) return inv.hasMinAmountOf(new ItemStack(resourceName, amount));
        else {
            String tagName = resourceName.substring(1);
            return inv.hasMinAmountOfTag(ItemTags.getByName(tagName), amount);
        }
    }

    public boolean isTag() {
        return isTag;
    }

    public String getResourceName() {
        return resourceName;
    }

    public int getAmount() {
        return amount;
    }
}
