package HUD;

import entity.player.Player;
import items.Item;
import items.Items;

import java.awt.*;
import java.awt.image.BufferedImage;

public class CombinedContainerPanel extends ContainerPanel {

    public ContainerInventory secondContainer;
    public InventorySlot[] slots2;

    public CombinedContainerPanel(Player player, ContainerInventory containerInventory1, ContainerInventory containerInventory2) {
        super(player, containerInventory1);
        this.secondContainer = containerInventory2;
        slots2 = new InventorySlot[containerInventory2.size];
        setAllItemStacks2();
        loadCoordinates();
    }

    protected void setAllItemStacks2() {
        for (int i = 0; i < slots2.length; i++) {
            slots2[i] = new InventorySlot();
        }
        for (int i = 0; i < slots2.length; i++) {
            slots2[i].stack = secondContainer.stacks[i];
        }
    }

    @Override
    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        InventorySlot slotOn = null;
        for (int i = 0; i < slots.length; i++) {
            drawContainerSlot(g2, i);
            slots[i].update();
            if (slots[i].mouseOn) slotOn = slots[i];
        }
        for (int i = 0; i < slots2.length; i++) {
            drawSecondContainerSlot(g2, i);
            slots2[i].update();
            if (slots2[i].mouseOn) slotOn = slots2[i];
        }
        for (int i = 0; i < 18; i++) {
            drawPlayerSlot(g2, i);
            playerSlots[i].update();
            if (playerSlots[i].mouseOn) slotOn = playerSlots[i];
        }

        if (keyH.leftClickPressed) {
            pickItem();
            keyH.leftClickPressed = false;
        } else if (keyH.rightClickPressed) {
            rightPickItem();
            keyH.rightClickPressed = false;
        } else if (keyH.isNumPressed()) {
            exchangeItems();
            keyH.hotbarNumbers[keyH.getNumPressed()] = false;
        }

        updatePickedItemIm();
        if (!picked.isEmpty()) {
            g2.drawImage(pickedImage, MouseInfo.getPointerInfo().getLocation().x - this.getLocationOnScreen().x - pickedImage.getWidth()/2, MouseInfo.getPointerInfo().getLocation().y - this.getLocationOnScreen().y - pickedImage.getHeight()/2, null);
        }
        if (slotOn != null) {
            BufferedImage descriptionImage = getSlotInfoImage(slotOn);
            if (descriptionImage != null) {
                int x = MouseInfo.getPointerInfo().getLocation().x - this.getLocationOnScreen().x;
                int y = MouseInfo.getPointerInfo().getLocation().y - this.getLocationOnScreen().y;
                if (x + descriptionImage.getWidth() >= this.getWidth()) x -= descriptionImage.getWidth();
                if (y + descriptionImage.getHeight() >= this.getHeight()) y -= descriptionImage.getHeight();
                g2.drawImage(descriptionImage, x, y, descriptionImage.getWidth(), descriptionImage.getHeight(), null);
            }
        }

        g2.dispose();
    }

    protected BufferedImage getSlotInfoImage(InventorySlot slot) {
        ItemStack stack = slot.stack;
        if (stack.isEmpty()) return null;
        Font font = new Font("Arial", Font.BOLD, 20);
        FontMetrics fm = getFontMetrics(font);
        int width = fm.stringWidth(stack.getItemName()) + 25;
        int height = fm.getHeight() + 10;
        BufferedImage image = new BufferedImage(width, height, Transparency.TRANSLUCENT);
        Graphics2D g2 = image.createGraphics();
        g2.setColor(new Color(0, 0, 30));
        g2.fillRoundRect(0, 0, width, height, 10, 10);
        g2.setColor(new Color(170, 180, 255));
        g2.drawRoundRect(0, 0, width, height, 10, 10);
        g2.setFont(font);
        g2.setColor(Color.WHITE);
        g2.drawString(stack.getItemName(), 15, height - 10);

        return image;
    }

    @Override
    public void open() {
        this.setVisible(true);
        this.setOpaque(true);
        open = true;
        containerInventory.updateContents(slots);
        secondContainer.updateContents(slots2);
    }

    @Override
    public InventorySlot getSlotOn() {
        for (InventorySlot s : slots) {
            if (s.mouseOn) {
                return s;
            }
        }
        for (InventorySlot s : slots2) {
            if (s.mouseOn) {
                return s;
            }
        }
        for (InventorySlot s : playerSlots) {
            if (s.mouseOn) {
                return s;
            }
        }
        return null;
    }

    private void drawSecondContainerSlot(Graphics2D g2, int s) {
        slots2[s].drawSlot();
        int t = s + slots.length;
        if (MouseInfo.getPointerInfo().getLocation().x <= coordinates.get(t).x + slots2[s].size + this.getLocationOnScreen().x && MouseInfo.getPointerInfo().getLocation().x > coordinates.get(t).x + this.getLocationOnScreen().x && MouseInfo.getPointerInfo().getLocation().y <= coordinates.get(t).y + slots2[s].size + this.getLocationOnScreen().y && MouseInfo.getPointerInfo().getLocation().y > coordinates.get(t).y + this.getLocationOnScreen().y) {
            g2.drawImage(slots2[s].imgOn, coordinates.get(t).x, coordinates.get(t).y, null);
            slots2[s].mouseOn = true;
        } else {
            g2.drawImage(slots2[s].img, coordinates.get(t).x, coordinates.get(t).y, null);
            slots2[s].mouseOn = false;
        }
    }

    public void addAllStack() {
        containerInventory.updateContents(slots);
        InventorySlot slot;
        if (isOnSlot()) {
            slot = getSlotOn();
        } else return;

        ItemStack stack = slot.stack;

        if (isPlayerSlot()) addItemStackTo(stack, slots, slots2);
        else addItemStackTo(stack, playerSlots);

        slot.stack.setEmpty();

        player.hotbarPanel.dirty = true;


        containerInventory.updateContents(slots);
        player.hotbarPanel.dirty = true;
    }
    public void addItemStackTo(ItemStack stack, InventorySlot[]... inventories) {
        int amount = stack.getAmount();
        Item item = stack.getItem();
        int firstEmpty = -1;
        InventorySlot[] arrayOfFirstSlot = null;
        int maxStack = item.maxStack;
        if (item != Items.NULL) {
            for (InventorySlot[] slots : inventories) {
                for (int i = 0; i < slots.length; i++) {
                    if (slots[i].stack.getItem() == item) {
                        if (slots[i].stack.getAmount() + amount <= maxStack) {
                            slots[i].stack.setItem(item);
                            slots[i].stack.grow(amount);
                            return;
                        } else {
                            amount -= maxStack - slots[i].stack.getAmount();
                            slots[i].stack.setAmount(maxStack);
                        }
                    } else if (slots[i].stack.isEmpty() && firstEmpty == -1) {
                        firstEmpty = i;
                        arrayOfFirstSlot = slots;
                    }
                }
            }
            if (arrayOfFirstSlot == null) return;
            arrayOfFirstSlot[firstEmpty].stack.setItem(item);
            arrayOfFirstSlot[firstEmpty].stack.setAmount(amount);
        }

    }


    private void loadCoordinates() {
        int x = 10;
        int length = slots.length+slots2.length;
        for (int i = 0; i < Math.min(9, length); i++) {
            coordinates.put(i, new Point(x, 20));
            x += 52;
        }
        x = 10;
        for (int i = 9; i < Math.min(18, length); i++) {
            coordinates.put(i, new Point(x, 72));
            x += 52;
        }
        x = 10;
        for (int i = 18; i < Math.min(27, length); i++) {
            coordinates.put(i, new Point(x, 124));
            x += 52;
        }
        x = 10;
        for (int i = 27; i < Math.min(36, length); i++) {
            coordinates.put(i, new Point(x, 176));
            x += 52;
        }
        x = 10;
        for (int i = 0; i < Math.min(9, playerSlots.length); i++) {
            playerCoordinates.put(i, new Point(x, getHeight() - 82));
            x += 52;
        }
        x = 10;
        for (int i = 9; i < Math.min(18, playerSlots.length); i++) {
            playerCoordinates.put(i, new Point(x, getHeight() - 144));
            x += 52;
        }

    }

}
