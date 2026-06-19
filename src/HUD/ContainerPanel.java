package HUD;

import entity.player.Player;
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
    String pickedName = nullIt;
    BufferedImage pickedImage;
    int pickedAmount = 0;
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
        player.inventory.addItemStack(pickedName, pickedAmount);
        open = false;
    }

    public void exchangeItems() {
        containerInventory.updateContents(slots);
        InventorySlot slot;
        if (isOnSlot()) {
            slot = getSlotOn();
        } else return;

        ItemStack stack = slot.stack;

        String tempName = stack.itemName;
        int tempAm = stack.amount;

        stack.itemName = playerSlots[keyH.getNumPressed()].stack.itemName;
        stack.amount = playerSlots[keyH.getNumPressed()].stack.amount;

        playerSlots[keyH.getNumPressed()].stack.itemName = tempName;
        playerSlots[keyH.getNumPressed()].stack.amount = tempAm;

        player.hotbarPanel.dirty = true;


        containerInventory.updateContents(slots);
        player.hotbarPanel.dirty = true;
    }

    public void rightPickItem() {
        containerInventory.updateContents(slots);
        InventorySlot slot;
        if (isOnSlot()) {
            slot = getSlotOn();
        } else return;
        String tempName = pickedName;

        //------- Right Pick Item --------
        ItemStack stack = slot.stack;
        int tempAm = pickedAmount;
        int maxAmount = Items.getItem(stack.itemName).maxStack;
        if (!Objects.equals(tempName, stack.itemName)) {
            if (!Objects.equals(tempName, nullIt) && !Objects.equals(stack.itemName, nullIt)) {
                pickedName = stack.itemName;
                pickedAmount = stack.amount;
                stack.itemName = tempName;
                stack.amount = tempAm;
            } else if (Objects.equals(tempName, nullIt)) {
                int t = stack.amount;
                stack.amount = (int) Math.floor((double) t / 2);
                pickedName = stack.itemName;
                pickedAmount = (int) Math.ceil((double) t / 2);
            } else {
                stack.itemName = pickedName;
                stack.amount = 1;
                pickedAmount--;
            }
        } else if (stack.amount + 1 <= maxAmount) {
            stack.amount++;
            pickedAmount--;
        }
        if (pickedAmount == 0) {
            pickedName = nullIt;
        }
        if (stack.amount == 0) {
            stack.itemName = nullIt;
        }
        player.hotbarPanel.dirty = true;

        //---------------------------------
        if (!Objects.equals(tempName, slot.stack.itemName)) {
            if (!Objects.equals(tempName, nullIt) && !Objects.equals(slot.stack, ItemStack.nullStack)) {
                pickedImage = slot.pickedItemIm;
            } else if (Objects.equals(tempName, nullIt)) {
                pickedImage = slot.pickedItemIm;
            } else {
                slot.pickedItemIm = pickedImage;
            }
        }
        if (pickedAmount == 0) {
            pickedImage = null;
        }
        containerInventory.updateContents(slots);
        player.hotbarPanel.dirty = true;
    }

    public void pickItem() {
        containerInventory.updateContents(slots);
        String tempName = pickedName;
        InventorySlot slot;
        if (isOnSlot()) {
            slot = getSlotOn();
        } else return;

        //------- Pick Item --------
        ItemStack stack = slot.stack;
        int tempAm = pickedAmount;
        int maxAmount = Items.getItem(stack.itemName).maxStack;
        if (!Objects.equals(tempName, stack.itemName)) {
            pickedName = stack.itemName;
            pickedAmount = stack.amount;
            stack.itemName = tempName;
            stack.amount = tempAm;
        } else if (stack.amount + pickedAmount <= maxAmount) {
            stack.amount += pickedAmount;
            pickedName = nullIt;
            pickedAmount = 0;
        } else {
            int slotTempAmount = stack.amount;
            stack.amount = maxAmount;
            pickedAmount -= (maxAmount-slotTempAmount);
        }
        if (pickedAmount == 0) {
            pickedName = nullIt;
        }
        player.hotbarPanel.dirty = true;

        //--------------------------
        if (!Objects.equals(tempName, slot.stack.itemName)) {
            pickedImage = slot.pickedItemIm;
        }
        if (pickedAmount == 0) {
            pickedImage = null;
        }
        containerInventory.updateContents(slots);
        player.hotbarPanel.dirty = true;
    }

    public void addItemStackTo(ItemStack stack, InventorySlot[] slots) {
        int amount = stack.amount;
        String nameId = stack.itemName;
        int firstEmpty = -1;
        int maxStack = Items.getItem(nameId).maxStack;
        if (!Objects.equals(nameId, nullIt)) {
            for (int i = 0; i < slots.length; i++) {
                if (Objects.equals(slots[i].stack.itemName, nameId)) {
                    if (slots[i].stack.amount + amount <= maxStack) {
                        slots[i].stack.itemName = nameId;
                        slots[i].stack.amount += amount;
                        return;
                    } else {
                        amount -= maxStack - slots[i].stack.amount;
                        slots[i].stack.amount = maxStack;
                    }
                } else if (Objects.equals(slots[i].stack.itemName, nullIt) && firstEmpty == -1) {
                    firstEmpty = i;
                }
            }
            slots[firstEmpty].stack.itemName = nameId;
            slots[firstEmpty].stack.amount = amount;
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

        slot.stack.itemName = nullIt;
        slot.stack.amount = 0;

        player.hotbarPanel.dirty = true;


        containerInventory.updateContents(slots);
        player.hotbarPanel.dirty = true;
    }

    private boolean isPlayerSlot() {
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
            keyH.numbers[keyH.getNumPressed()] = false;
        }

        updatePickedItemIm();
        if (!Objects.equals(pickedName, nullIt)) {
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
        if (stack.item == Items.NULL || stack.amount <= 0) return null;
        Font font = new Font("Arial", Font.BOLD, 20);
        FontMetrics fm = getFontMetrics(font);
        int width = fm.stringWidth(stack.itemName) + 25;
        int height = fm.getHeight() + 10;
        BufferedImage image = new BufferedImage(width, height, Transparency.TRANSLUCENT);
        Graphics2D g2 = image.createGraphics();
        g2.setColor(new Color(0, 0, 30));
        g2.fillRoundRect(0, 0, width, height, 10, 10);
        g2.setColor(new Color(170, 180, 255));
        g2.drawRoundRect(0, 0, width, height, 10, 10);
        g2.setFont(font);
        g2.setColor(Color.WHITE);
        g2.drawString(stack.itemName, 15, height - 10);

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

        if (!Objects.equals(pickedName, nullIt)) {
            g2it.drawImage(ItemTextureLoader.get(pickedName), 8, 8, size - 16, size - 16, null);
            if (pickedAmount > 1) {
                g2it.setColor(Color.BLACK);
                g2it.setFont(new Font("Arial", Font.BOLD, 22));
                FontMetrics fm = g2it.getFontMetrics();
                int textWidth = fm.stringWidth(Integer.toString(pickedAmount));

                g2it.drawString(Integer.toString(pickedAmount), size - textWidth - 1, size - 4);
                g2it.setColor(Color.WHITE);
                g2it.drawString(Integer.toString(pickedAmount), size - textWidth - 3, size - 6);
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
