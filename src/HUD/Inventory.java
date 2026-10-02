package HUD;

import HUD.crafting.CraftingResource;
import entity.Direction;
import entity.player.Player;
import items.*;
import items.tags.ItemTag;
import items.tags.ItemTags;
import main.KeyHandler;
import main.Registry;
import util.ArmorCombination;

import java.awt.*;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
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
        }

        this.keyH = player.keyH;
    }

    public void save(DataOutputStream dos) throws IOException {
        dos.writeInt(stacks.length);
        for (ItemStack stack : stacks) {
            dos.writeInt(Registry.getItemId(stack.getItemName()));
            dos.writeInt(stack.getAmount());
        }
    }
    public void load(DataInputStream dis) throws IOException {
        int stacksSize = dis.readInt();
        stacks = new ItemStack[stacksSize];
        for (int i = 0; i < stacksSize; i++) {
            String itemName = Registry.getItemName(dis.readInt());
            int amount = dis.readInt();
            stacks[i] = new ItemStack(itemName, amount);
        }
        addItemStack("one_mob_spawner", 1);
        /* Building Kit
        addItemStack("grass", 1);
        addItemStack("red_bricks", 1);
        addItemStack("bricks", 1);
        addItemStack("door", 1);
        addItemStack("structure_void", 1);
        addItemStack("structure_wand", 1);
        addItemStack("limited_spawner", 1);
        addItemStack("spawner", 1);
        addItemStack("loot_chest", 1);
        addItemStack("cobweb", 1);
        addItemStack("bed", 1);
        */

        rebindSlots();
    }

    public void rebindSlots() {
        for (int i = 0; i < player.inventoryPanel.slots.length; i++) {
            player.inventoryPanel.slots[i].stack = stacks[i];
        }
        for (int i = 0; i < player.hotbarPanel.slots.length; i++) {
            player.hotbarPanel.slots[i].itemName = stacks[i + 4].getItemName();
            player.hotbarPanel.slots[i].amount = stacks[i + 4].getAmount();
        }
        player.hotbarPanel.dirty = true;
    }


    public void close() {
        addItemStack(picked);
        picked.setEmpty();

        player.hotbarPanel.dirty = true;
    }

    public void dropItemStack(ItemStack stack) {
        Direction direction = player.direction;
        Point playerPos = player.getTilePos();
        switch (direction) {
            case UP -> player.getWorld().spawnItem(playerPos.x, playerPos.y, 0, -5, stack.copy());
            case LEFT -> player.getWorld().spawnItem(playerPos.x, playerPos.y, -5, 0, stack.copy());
            case DOWN -> player.getWorld().spawnItem(playerPos.x, playerPos.y, 0, 5, stack.copy());
            case RIGHT -> player.getWorld().spawnItem(playerPos.x, playerPos.y, 5, 0, stack.copy());
        }
        stack.setEmpty();
    }

    public void addItemStackTo(ItemStack stack, Inventory inventory) {
        int amount = stack.getAmount();
        Item item = stack.getItem();
        ItemStack[] stacks = inventory.stacks;
        int firstEmpty = -1;
        int maxStack = item.maxStack;
        if (!stack.isEmpty()) {
            for (int i = 4; i < stacks.length; i++) {
                if (stacks[i].getItem() == item) {
                    if (stacks[i].getAmount() + amount <= maxStack) {
                        stacks[i].setItem(item);
                        stacks[i].grow(amount);
                        stack.setEmpty();
                        return;
                    } else {
                        amount -= maxStack - stacks[i].getAmount();
                        stacks[i].setAmount(maxStack);
                    }
                } else if (stacks[i].getItem() == Items.NULL && firstEmpty == -1) {
                    firstEmpty = i;
                }
            }
            if (firstEmpty == -1) return;
            stacks[firstEmpty].setItem(item);
            stacks[firstEmpty].setAmount(amount);
            stack.setEmpty();
        }

    }

    public void addItemStack(String nameId, int amount) {
        player.hotbarPanel.dirty = true;
        ItemStack firstEmpty = null;
        int maxStack = Items.getItem(nameId).maxStack;
        if (!Objects.equals(nameId, nullIt)) {
            ItemStack[] copy = Arrays.stream(stacks, 4, stacks.length).toArray(ItemStack[]::new);
            for (ItemStack stack : copy) {
                if (Objects.equals(stack.getItemName(), nameId)) {
                    if (stack.getAmount() + amount <= maxStack) {
                        stack.setItemName(nameId);
                        stack.grow(amount);
                        return;
                    } else {
                        amount -= maxStack - stack.getAmount();
                        stack.setAmount(maxStack);
                    }
                } else if (stack.getItem() == Items.NULL && firstEmpty == null) {
                    firstEmpty = stack;
                }
            }
            if (firstEmpty != null) {
                firstEmpty.setItemName(nameId);
                firstEmpty.setAmount(amount);

            }
        }
    }

    public void addItemStack(ItemStack itemStack) {
        String nameId = itemStack.getItemName();
        int amount = itemStack.getAmount();
        addItemStack(nameId, amount);
    }

    public void removeItemStack(ItemStack itemStack) {
        player.hotbarPanel.dirty = true;
        int tempAmount = itemStack.getAmount();
        ItemStack[] copy = Arrays.stream(stacks, 4, stacks.length).toArray(ItemStack[]::new);
        for (ItemStack stack : copy) {
            if (stack.getItem() == itemStack.getItem()) {
                if (tempAmount < stack.getAmount()) {
                    stack.shrink(tempAmount);
                    return;
                }
                else {
                    tempAmount -= stack.getAmount();
                    stack.setEmpty();
                }
            }
            if (tempAmount <= 0) return;
        }
    }

    public void removeCraftingResource(CraftingResource resource) {
        player.hotbarPanel.dirty = true;
        if (resource.isTag()) {
            ItemTag tag = ItemTags.getByName(resource.getResourceName().substring(1));
            if (tag == null) throw new IllegalStateException("Item tag with name id: '" + resource.getResourceName().substring(1) + "' does not exist");
            int tempAm = resource.getAmount();
            ItemStack[] copy = Arrays.stream(stacks, 4, stacks.length).toArray(ItemStack[]::new);
            for (ItemStack stack : copy) {
                if (stack.getItem().hasTag(tag)) {
                    if (tempAm < stack.getAmount()) {
                        stack.shrink(tempAm);
                        return;
                    }
                    else {
                        tempAm -= stack.getAmount();
                        stack.setEmpty();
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
            if (stack.isEmpty()) return false;
        }
        return true;

    }

    public void rightPickItem(ItemStack stack) {
        Item tempItem = picked.getItem();
        int tempAm = picked.getAmount();
        int maxAmount = tempItem.maxStack;
        if (tempItem != stack.getItem()) {
            if (!picked.isEmpty() && !stack.isEmpty()) {
                picked.setItem(stack.getItem());
                picked.setAmount(stack.getAmount());
                stack.setItem(tempItem);
                stack.setAmount(tempAm);
            } else if (picked.isEmpty()) {
                int t = stack.getAmount();
                stack.setAmount((int) Math.floor((double) t / 2));
                picked.setItem(stack.getItem());
                picked.setAmount((int) Math.ceil((double) t / 2));
            } else {
                stack.setItem(picked.getItem());
                stack.setAmount(1);
                picked.shrink(1);
            }
        } else if (stack.getAmount() + 1 <= maxAmount) {
            stack.grow(1);
            picked.shrink(1);
        }
        player.hotbarPanel.dirty = true;
    }

    public void pickItem(InventorySlot slot) {
        picked.update();
        ItemStack stack = slot.stack;
        Item tempItem = picked.getItem();
        int tempAm = picked.getAmount();
        int maxAmount = tempItem.maxStack;
        if (slot.individual && (picked.getItem().type == ItemTypes.ARMOR || picked.isEmpty())) {
            Armor armor = null;
            if (!picked.isEmpty()) armor = (Armor) picked.getItem();

            if (armor != null) {
                if (armor.type == slot.armorType) {
                    if (stack.isEmpty()) {
                        stack.setItem(picked.getItem());
                        stack.setAmount(picked.getAmount());
                        picked = new ItemStack();
                    } else {
                        stack.setItem(picked.getItem());
                        stack.setAmount(picked.getAmount());
                        picked.setItem(tempItem);
                        picked.setAmount(tempAm);
                    }
                }
            } else if (!stack.isEmpty()) {
                picked.setItem(stack.getItem());
                picked.setAmount(stack.getAmount());
                stack.setEmpty();
            }
            slot.stack = stack;
            return;
        }
        if (slot.individual) return;
        if (tempItem != stack.getItem()) {
            picked.setItem(stack.getItem());
            picked.setAmount(stack.getAmount());
            stack.setItem(tempItem);
            stack.setAmount(tempAm);

        } else if (stack.getAmount() + picked.getAmount() <= maxAmount) {
            stack.grow(picked.getAmount());
            picked.setEmpty();
        } else {
            int slotTempAmount = stack.getAmount();
            stack.setAmount(maxAmount);
            picked.shrink(maxAmount-slotTempAmount);
        }
        player.hotbarPanel.dirty = true;
    }

    public void exchangeItems(InventorySlot slotOnMouse, InventorySlot slotOnHotbar) {
        ItemStack stack = slotOnMouse.getItemStack();
        if (slotOnMouse.individual && slotOnHotbar.stack.getItem() instanceof Armor armorOnHotbar) {
            if (slotOnMouse.armorType != armorOnHotbar.type) {
                return;
            }
        } else if (slotOnMouse.individual && slotOnHotbar.stack.getItem() != Items.NULL) return;
        Item tempItem = stack.getItem();
        int tempAm = stack.getAmount();

        stack.setItem(stacks[keyH.getNumPressed()+4].getItem());
        stack.setAmount(stacks[keyH.getNumPressed()+4].getAmount());

        stacks[keyH.getNumPressed()+4].setItem(tempItem);
        stacks[keyH.getNumPressed()+4].setAmount(tempAm);

        player.hotbarPanel.dirty = true;
    }

    public boolean hasMinAmountOf(ItemStack stack) {
        if (player.creative) return true;
        int i = 0;
        ItemStack[] copy = Arrays.stream(stacks, 4, stacks.length).toArray(ItemStack[]::new);
        for (ItemStack st : copy) {
            if (stack.getItem() == st.getItem()) i += st.getAmount();
            if (i >= stack.getAmount()) return true;
        }
        return false;
    }

    public boolean hasMinAmountOfTag(ItemTag tag, int amount) {
        if (player.creative) return true;
        int i = 0;
        ItemStack[] copy = Arrays.stream(stacks, 4, stacks.length).toArray(ItemStack[]::new);
        for (ItemStack st : copy) {
            if (st.getItem().hasTag(tag)) i += st.getAmount();
            if (i >= amount) return true;
        }
        return false;
    }

    public boolean canFitStack(ItemStack stack) {
        ItemStack[] copy = Arrays.stream(stacks, 4, stacks.length).toArray(ItemStack[]::new);
        for (ItemStack st : copy) {
            if ((st.getItem() == stack.getItem() || st.isEmpty()) && st.getAmount() + stack.getAmount() <= stack.getMaxStack()) return true;
        }
        return false;
    }

    public Inventory copy() {
        Player deadPlayer = new Player(player.getWorld());

        Inventory copy = new Inventory(deadPlayer);

        for (int i = 0; i < stacks.length; i++) {
            copy.stacks[i] = stacks[i].copy();
        }
        return copy;
    }

    public void empty() {
        stacks = Arrays.stream(stacks).map(s -> new ItemStack()).toArray(ItemStack[]::new);
    }

    public ItemStack[] getArmorStacks() {
        return Arrays.copyOfRange(stacks, 0, 4);
    }

    public double getArmorProtection() {
        double result = 1;
        for (ItemStack stack : getArmorStacks()) {
            if (stack.isEmpty()) continue;
            Armor armor = (Armor) stack.getItem();
            result *= armor.damageResistance;
        }
        return result;
    }


    public ArmorCombination getArmorCombination() {
        List<ItemStack> armor = Arrays.stream(getArmorStacks()).toList();
        List<ArmorType> combination = new ArrayList<>();
        if (!armor.get(0).isEmpty()) {
            combination.add(ArmorType.HELMET);
        }
        if (!armor.get(1).isEmpty()) {
            combination.add(ArmorType.CHESTPLATE);
        }
        if (!armor.get(2).isEmpty()) {
            combination.add(ArmorType.PANTS);
        }
        if (!armor.get(3).isEmpty()) {
            combination.add(ArmorType.BOOTS);
        }
        return new ArmorCombination(combination);
    }

    public ItemStack getProjectileForBow() {
        for (ItemStack is : stacks) {
            if (is.getItem().type == ItemTypes.ARROW) return is;
        }
        return new ItemStack();
    }

}
