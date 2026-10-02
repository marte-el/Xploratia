package HUD;

import items.Items;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;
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
            stacks[i] = new ItemStack(ci.stacks[i].getItemName(), ci.stacks[i].getAmount());
        }
    }

    public void addItemStack(String nameId, int amount) {
        ItemStack firstEmpty = null;
        if (!Objects.equals(nameId, nullIt) && Items.getItem(nameId) != null) {
            int maxStack = Items.getItem(nameId).maxStack;
            ItemStack[] copy = Arrays.stream(stacks).toArray(ItemStack[]::new);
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
        addItemStack(itemStack.getItemName(), itemStack.getAmount());
    }
}
