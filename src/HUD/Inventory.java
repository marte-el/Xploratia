package HUD;

import HUD.crafting.CraftingResource;
import entity.player.Player;
import items.ItemTag;
import items.ItemTags;
import items.Items;
import main.KeyHandler;

import java.util.Arrays;
import java.util.Objects;

public class Inventory {
    Player player;
    KeyHandler keyH;
    public ItemStack[] stacks = new ItemStack[22];
    final String nullIt = Items.nullIt;
    ItemStack picked = new ItemStack();

    public Inventory(Player player) {
        this.player = player;

        for (int i = 0; i< stacks.length; i++) {
            stacks[i] = new ItemStack();
            stacks[i].itemName = nullIt;
        }

        stacks[4] = new ItemStack("bricks", 30);
        stacks[5] = new ItemStack("grass", 1);
        stacks[6] = new ItemStack("door", 4);
        stacks[7] = new ItemStack("bricks", 20);
        stacks[8] = new ItemStack("grass", 31);
        stacks[9] = new ItemStack("stone_sword", 1);
        stacks[10] = new ItemStack("door", 14);
        stacks[11] = new ItemStack("spawner", 1);
        stacks[12] = new ItemStack("chest", 1);
        stacks[13] = new ItemStack("structure_wand", 1);
        stacks[14] = new ItemStack("loot_chest", 1);
        addItemStack(new ItemStack("structure_void", 1));


        this.keyH = player.keyH;

    }

    public void close() {
        addItemStack(picked.itemName, picked.amount);
        picked.itemName = nullIt;
        picked.amount = 0;

        player.hotbarPanel.dirty = true;

    }

    public void addItemStack(String nameId, int amount) {
        ItemStack firstEmpty = null;
        int maxStack = Items.getItem(nameId).maxStack;
        if (!Objects.equals(nameId, nullIt)) {
            ItemStack[] copy = Arrays.stream(stacks, 4, stacks.length).toArray(ItemStack[]::new);
            for (ItemStack stack : copy) {
                if (Objects.equals(stack.itemName, nameId)) {
                    if (stack.amount + amount <= maxStack) {
                        stack.itemName = nameId;
                        stack.amount += amount;
                        return;
                    } else {
                        amount -= maxStack - stack.amount;
                        stack.amount = maxStack;
                    }
                } else if (Objects.equals(stack.itemName, nullIt) && firstEmpty == null) {
                    firstEmpty = stack;
                }
            }
            if (firstEmpty != null) {
                firstEmpty.itemName = nameId;
                firstEmpty.amount = amount;

            }
        }
    }
    public void addItemStack(ItemStack itemStack) {
        String nameId = itemStack.itemName;
        int amount = itemStack.amount;
        addItemStack(nameId, amount);
    }

    public void removeItemStack(ItemStack itemStack) {
        int tempAmount = itemStack.amount;
        ItemStack[] copy = Arrays.stream(stacks, 4, stacks.length).toArray(ItemStack[]::new);
        for (ItemStack stack : copy) {
            if (Objects.equals(stack.itemName, itemStack.itemName)) {
                if (tempAmount < stack.amount) {
                    stack.amount -= tempAmount;
                    return;
                }
                else {
                    tempAmount -= stack.amount;
                    stack.amount = 0;
                }
            }
            if (tempAmount <= 0) return;
        }

    }

    public void removeCraftingResource(CraftingResource resource) {
        if (resource.isTag()) {
            ItemTag tag = ItemTags.getByName(resource.getResourceName().substring(1));
            if (tag == null) throw new IllegalStateException("Item tag with name id: '" + resource.getResourceName().substring(1) + "' does not exist");
            int tempAm = resource.getAmount();
            ItemStack[] copy = Arrays.stream(stacks, 4, stacks.length).toArray(ItemStack[]::new);
            for (ItemStack stack : copy) {
                if (stack.getItem().hasTag(tag)) {
                    if (tempAm < stack.amount) {
                        stack.amount -= tempAm;
                        return;
                    }
                    else {
                        tempAm -= stack.amount;
                        stack.amount = 0;
                    }
                }
                if (tempAm <= 0) return;
            }
        } else {
            removeItemStack(new ItemStack(resource.getResourceName(), resource.getAmount()));
        }
    }

    public boolean isFull() {
        ItemStack[] copy = Arrays.stream(stacks, 4, stacks.length).toArray(ItemStack[]::new);
        for (ItemStack stack : copy) {
            if (stack.getItem() == Items.NULL || stack.amount == 0) return false;
        }
        return true;
    }

    public void rightPickItem(ItemStack stack) {
        String tempName = picked.itemName;
        int tempAm = picked.amount;
        int maxAmount = Items.getItem(stack.itemName).maxStack;
        if (!Objects.equals(tempName, stack.itemName)) {
            if (!Objects.equals(tempName, nullIt) && !Objects.equals(stack.itemName, nullIt)) {
                picked.itemName = stack.itemName;
                picked.amount = stack.amount;
                stack.itemName = tempName;
                stack.amount = tempAm;
            } else if (Objects.equals(tempName, nullIt)) {
                int t = stack.amount;
                stack.amount = (int) Math.floor((double) t / 2);
                picked.itemName = stack.itemName;
                picked.amount = (int) Math.ceil((double) t / 2);
            } else {
                stack.itemName = picked.itemName;
                stack.amount = 1;
                picked.amount--;
            }
        } else if (stack.amount + 1 <= maxAmount) {
            stack.amount++;
            picked.amount--;
        }
        if (picked.amount == 0) {
            picked.itemName = nullIt;
        }
        if (stack.amount == 0) {
            stack.itemName = nullIt;
        }
        player.hotbarPanel.dirty = true;
    }

    public void pickItem(ItemStack stack) {
        String tempName = picked.itemName;
        int tempAm = picked.amount;
        int maxAmount = Items.getItem(stack.itemName).maxStack;
        if (!Objects.equals(tempName, stack.itemName)) {
            picked.itemName = stack.itemName;
            picked.amount = stack.amount;
            stack.itemName = tempName;
            stack.amount = tempAm;
        } else if (stack.amount + picked.amount <= maxAmount) {
            stack.amount += picked.amount;
            picked.itemName = nullIt;
            picked.amount = 0;
        } else {
            int slotTempAmount = stack.amount;
            stack.amount = maxAmount;
            picked.amount -= (maxAmount-slotTempAmount);
        }
        if (picked.amount == 0) {
            picked.itemName = nullIt;
        }
        player.hotbarPanel.dirty = true;
    }

    public void exchangeItems(ItemStack stack) {
        String tempName = stack.itemName;
        int tempAm = stack.amount;

        stack.itemName = stacks[keyH.getNumPressed()+4].itemName;
        stack.amount = stacks[keyH.getNumPressed()+4].amount;

        stacks[keyH.getNumPressed()+4].itemName = tempName;
        stacks[keyH.getNumPressed()+4].amount = tempAm;

        player.hotbarPanel.dirty = true;
    }

    public boolean hasMinAmountOf(ItemStack stack) {
        if (player.creative) return true;
        int i = 0;
        ItemStack[] copy = Arrays.stream(stacks, 4, stacks.length).toArray(ItemStack[]::new);
        for (ItemStack st : copy) {
            if (Objects.equals(stack.itemName, st.itemName)) i += st.amount;
            if (i >= stack.amount) return true;
        }
        return false;
    }

    public boolean hasMinAmountOfTag(ItemTag tag, int amount) {
        if (player.creative) return true;
        int i = 0;
        ItemStack[] copy = Arrays.stream(stacks, 4, stacks.length).toArray(ItemStack[]::new);
        for (ItemStack st : copy) {
            if (st.getItem().hasTag(tag)) i += st.amount;
            if (i >= amount) return true;
        }
        return false;
    }

    public boolean canFitStack(ItemStack stack) {
        ItemStack[] copy = Arrays.stream(stacks, 4, stacks.length).toArray(ItemStack[]::new);
        for (ItemStack st : copy) {
            if ((st.item == stack.item || st.item == Items.NULL) && st.amount + stack.amount <= stack.maxStack) return true;
        }
        return false;
    }



}
