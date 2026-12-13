package HUD;

import entity.player.Player;
import items.Item;
import items.ItemTextureLoader;
import items.Items;
import main.KeyHandler;
import main.Main;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class ContainerPanel extends JPanel {

    Player player;
    KeyHandler keyH;
    public InventorySlot[] playerSlots;
    public InventorySlot[] slots;
    public boolean open = false;
    Map<Integer, Point> coordinates = new HashMap<>();
    Map<Integer, Point> playerCoordinates = new HashMap<>();
    final String nullIt = Items.nullIt;
    BufferedImage pickedImage;
    ItemStack picked = new ItemStack();
    ContainerInventory containerInventory;
    static final int width = 488;
    static final int height = 450;


    public ContainerPanel(Player player, ContainerInventory containerInventory) {
        this.setVisible(false);
        this.setLayout(null);
        this.setBackground(Color.WHITE);
        Main.layeredPane.add(this, Integer.valueOf(2));
        setBounds((Main.layeredPane.getWidth()-width) /2, (Main.layeredPane.getHeight()-height) /2, width, height);

        this.player = player;
        this.keyH = player.keyH;
        this.containerInventory = containerInventory;
        playerSlots = new InventorySlot[player.inventoryPanel.slots.length-4];
        for (int i = 4; i < player.inventoryPanel.slots.length; i++) {
            playerSlots[i-4] = player.inventoryPanel.slots[i];
        }
        slots = new InventorySlot[containerInventory.size];
        setAllItemStacks();
        loadCoordinates();
    }

    protected void setAllItemStacks() {
        for (int i = 0; i < slots.length; i++) {
            slots[i] = new InventorySlot();
        }
        for (int i = 0; i < slots.length; i++) {
            slots[i].stack = containerInventory.stacks[i];
        }
    }

    public void open() {
        this.setVisible(true);
        this.setOpaque(true);
        open = true;
        containerInventory.updateContents(slots);
    }

    public void close() {
        this.setVisible(false);
        this.setOpaque(false);
        for (int i = 0; i < slots.length; i++) {
            containerInventory.stacks[i] = slots[i].stack;
        }
        player.inventory.addItemStack(picked);
        picked = new ItemStack();
        open = false;
    }

    public void exchangeItems() {
        containerInventory.updateContents(slots);
        InventorySlot slot;
        if (isOnSlot()) {
            slot = getSlotOn();
        } else return;

        ItemStack stack = slot.stack;

        Item tempItem = stack.getItem();
        int tempAm = stack.getAmount();

        stack.setItem(playerSlots[keyH.getNumPressed()].stack.getItem());
        stack.setAmount(playerSlots[keyH.getNumPressed()].stack.getAmount());

        playerSlots[keyH.getNumPressed()].stack.setItem(tempItem);
        playerSlots[keyH.getNumPressed()].stack.setAmount(tempAm);

        containerInventory.updateContents(slots);
        player.hotbarPanel.dirty = true;
    }

    public void rightPickItem() {
        containerInventory.updateContents(slots);
        InventorySlot slot;
        if (isOnSlot()) {
            slot = getSlotOn();
        } else return;

        //------- Right Pick Item --------
        ItemStack stack = slot.stack;
        Item tempItem = picked.getItem();
        int tempAm = picked.getAmount();
        int maxAmount = stack.getMaxStack();
        if (!Objects.equals(tempItem, stack.getItem())) {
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
                picked.shrink(1);            }
        } else if (stack.getAmount() + 1 <= maxAmount) {
            stack.grow(1);
            picked.shrink(1);
        }

        //---------------------------------
        if (picked.isEmpty()) {
            pickedImage = null;
        } else if (tempItem != stack.getItem()) {
            if (tempItem != Items.NULL && !slot.stack.isEmpty()) {
                pickedImage = slot.pickedItemIm;
            } else if (tempItem == Items.NULL) {
                pickedImage = slot.pickedItemIm;
            }
        }
        containerInventory.updateContents(slots);
        player.hotbarPanel.dirty = true;
    }

    public void pickItem() {
        containerInventory.updateContents(slots);
        Item tempItem = picked.getItem();
        InventorySlot slot;
        if (isOnSlot()) {
            slot = getSlotOn();
        } else return;

        //------- Pick Item --------
        ItemStack stack = slot.stack;
        int tempAm = picked.getAmount();
        int maxAmount = stack.getItem().maxStack;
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

        //--------------------------
        if (tempItem != slot.stack.getItem()) {
            pickedImage = slot.pickedItemIm;
        }
        if (picked.isEmpty()) {
            pickedImage = null;
        }
        containerInventory.updateContents(slots);
        player.hotbarPanel.dirty = true;
    }

    public void addItemStackTo(ItemStack stack, InventorySlot[] slots) {
        int amount = stack.getAmount();
        Item item = stack.getItem();
        int firstEmpty = -1;
        int maxStack = item.maxStack;
        if (!stack.isEmpty()) {
            for (int i = 0; i < slots.length; i++) {
                if (Objects.equals(slots[i].stack.getItem(), item)) {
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
                }
            }
            if (firstEmpty == -1) return;
            slots[firstEmpty].stack.setItem(item);
            slots[firstEmpty].stack.setAmount(amount);
        }

    }

    public void addAllStack() {
        containerInventory.updateContents(slots);
        InventorySlot slot;
        if (isOnSlot()) {
            slot = getSlotOn();
        } else return;

        ItemStack stack = slot.stack;

        if (isPlayerSlot()) addItemStackTo(stack, slots);
        else addItemStackTo(stack, playerSlots);

        slot.stack.setEmpty();

        containerInventory.updateContents(slots);
        player.hotbarPanel.dirty = true;
    }

    boolean isPlayerSlot() {
        for (InventorySlot s : playerSlots) {
            if (s.mouseOn) {
                return true;
            }
        }
        return false;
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
        for (int i = 0; i < 18; i++) {
            drawPlayerSlot(g2, i);
            playerSlots[i].update();
            if (playerSlots[i].mouseOn) slotOn = playerSlots[i];
        }
        if (keyH.leftClickPressed && keyH.shiftPressed) {
            addAllStack();
            keyH.leftClickPressed = false;
        } else if (keyH.leftClickPressed) {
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
        if (stack.isEmpty() || stack.getAmount() <= 0) return null;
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

    public InventorySlot getSlotOn() {
        for (InventorySlot s : slots) {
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

    public boolean isOnSlot() {
        return getSlotOn() != null;
    }

    void drawContainerSlot(Graphics2D g2, int s) {
        slots[s].drawSlot();
        if (MouseInfo.getPointerInfo().getLocation().x <= coordinates.get(s).x + slots[s].size + this.getLocationOnScreen().x && MouseInfo.getPointerInfo().getLocation().x > coordinates.get(s).x + this.getLocationOnScreen().x && MouseInfo.getPointerInfo().getLocation().y <= coordinates.get(s).y + slots[s].size + this.getLocationOnScreen().y && MouseInfo.getPointerInfo().getLocation().y > coordinates.get(s).y + this.getLocationOnScreen().y) {
            g2.drawImage(slots[s].imgOn, coordinates.get(s).x, coordinates.get(s).y, null);
            slots[s].mouseOn = true;
        } else {
            g2.drawImage(slots[s].img, coordinates.get(s).x, coordinates.get(s).y, null);
            slots[s].mouseOn = false;
        }
    }

    void drawPlayerSlot(Graphics2D g2, int s) {
        playerSlots[s].drawSlot();
        if (MouseInfo.getPointerInfo().getLocation().x <= playerCoordinates.get(s).x + playerSlots[s].size + this.getLocationOnScreen().x && MouseInfo.getPointerInfo().getLocation().x > playerCoordinates.get(s).x + this.getLocationOnScreen().x && MouseInfo.getPointerInfo().getLocation().y <= playerCoordinates.get(s).y + playerSlots[s].size + this.getLocationOnScreen().y && MouseInfo.getPointerInfo().getLocation().y > playerCoordinates.get(s).y + this.getLocationOnScreen().y) {
            g2.drawImage(playerSlots[s].imgOn, playerCoordinates.get(s).x, playerCoordinates.get(s).y, null);
            playerSlots[s].mouseOn = true;
        } else {
            g2.drawImage(playerSlots[s].img, playerCoordinates.get(s).x, playerCoordinates.get(s).y, null);
            playerSlots[s].mouseOn = false;
        }
    }

    void updatePickedItemIm() {
        int size = slots[5].size;
        pickedImage = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2it = pickedImage.createGraphics();

        if (!picked.isEmpty()) {
            g2it.drawImage(ItemTextureLoader.get(picked.getItem()), 8, 8, size - 16, size - 16, null);
            if (picked.getAmount() > 1) {
                g2it.setColor(Color.BLACK);
                g2it.setFont(new Font("Arial", Font.BOLD, 22));
                FontMetrics fm = g2it.getFontMetrics();
                int textWidth = fm.stringWidth(Integer.toString(picked.getAmount()));

                g2it.drawString(Integer.toString(picked.getAmount()), size - textWidth - 1, size - 4);
                g2it.setColor(Color.WHITE);
                g2it.drawString(Integer.toString(picked.getAmount()), size - textWidth - 3, size - 6);
            }
        }
    }

    private void loadCoordinates() {
        int x = 10;
        for (int i = 0; i < Math.min(9, slots.length); i++) {
            coordinates.put(i, new Point(x, 20));
            x += 52;
        }
        x = 10;
        for (int i = 9; i < Math.min(18, slots.length); i++) {
            coordinates.put(i, new Point(x, 72));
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
