package HUD;

import items.Items;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;

public class ContainerInventory {
    public ItemStack[] stacks;
    int size;
    final String nullIt = Items.nullIt;
    Inventory inv;
    ItemStack picked;
    ContainerPanel cp;

    public ContainerInventory(int size) {
        this.size = size;
        stacks = new ItemStack[size];
        for (int i = 0; i < stacks.length; i++) {
            stacks[i] = new ItemStack();
        }
    }

    public void copyOf(ContainerInventory ci) {
        int noSlots = Math.min(size, ci.size);
        for (int i = 0; i < noSlots; i++) {
            stacks[i] = new ItemStack(ci.stacks[i].itemName, ci.stacks[i].amount);
        }
    }

    public void addItemStack(String nameId, int amount) {
        int firstEmpty = -1;
        int maxStack = Items.getItem(nameId).maxStack;
        if (!Objects.equals(nameId, nullIt)) {
            for (int i = 0; i < stacks.length; i++) {
                if (Objects.equals(stacks[i].itemName, nameId)) {
                    if (stacks[i].amount + amount <= maxStack) {
                        stacks[i].itemName = nameId;
                        stacks[i].amount += amount;
                        return;
                    } else {
                        amount -= maxStack - stacks[i].amount;
                        stacks[i].amount = maxStack;
                    }
                } else if (Objects.equals(stacks[i].itemName, nullIt) && firstEmpty == -1) {
                    firstEmpty = i;
                }
            }
            stacks[firstEmpty].itemName = nameId;
            stacks[firstEmpty].amount = amount;
        }

    }

    public void open(Inventory inv, boolean isFirst, @Nullable ContainerInventory secondContainer) {
        this.inv = inv;
        this.picked = inv.picked;
        if (secondContainer == null) {
            this.cp = new ContainerPanel(inv.player, this);
            cp.open();
        } else {
            if (isFirst) this.cp = new CombinedContainerPanel(inv.player, secondContainer, this);
            else this.cp = new CombinedContainerPanel(inv.player, this, secondContainer);
            cp.open();
        }
        inv.player.chestInv = this;
        inv.player.onChestInv = true;

    }

    public void close() {
        inv.player.onChestInv = false;
        this.inv = null;
        this.picked = null;
        cp.close();
        this.cp = null;
    }

    public void updateContents(InventorySlot[] slots) {
        for (int i = 0; i < slots.length; i++) {
            this.stacks[i] = slots[i].stack;
        }
    }

    public void addItemStack(ItemStack itemStack) {
        String nameId = itemStack.itemName;
        int amount = itemStack.amount;
        int firstEmpty = -1;
        if (!Objects.equals(nameId, nullIt)) {
            for (int i = 0; i < stacks.length; i++) {
                if (Objects.equals(stacks[i].itemName, nameId)) {
                    if (stacks[i].amount + amount <= itemStack.maxStack) {
                        stacks[i].itemName = nameId;
                        stacks[i].amount += amount;
                        return;
                    } else {
                        amount -= itemStack.maxStack - stacks[i].amount;
                        stacks[i].amount = itemStack.maxStack;
                    }
                } else if (Objects.equals(stacks[i].itemName, nullIt) && firstEmpty == -1) {
                    firstEmpty = i;
                }
            }
            stacks[firstEmpty].itemName = nameId;
            stacks[firstEmpty].amount = amount;
        }
    }
}
