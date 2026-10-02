package HUD;

import Options.Settings;
import entity.player.Player;
import items.ArmorType;
import items.Item;
import items.Items;
import items.ItemTextureLoader;
import main.KeyHandler;
import main.Main;
import util.GameImages;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.Map;

public class InventoryPanel extends JPanel {
    Player player;
    KeyHandler keyH;
    public InventorySlot[] slots = new InventorySlot[22];
    Inventory inv;
    public boolean open = false;
    Map<Integer, Point> coordinates = new HashMap<>();
    BufferedImage pickedImage;
    ItemStack picked = new ItemStack();
    public JPanel keyHints;

    public InventoryPanel(Player player) {
        this.setVisible(false);
        this.setLayout(null);
        this.setBackground(Color.WHITE);
        setOpaque(false);
        this.player = player;
        this.inv = player.inventory;
        this.keyHints = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                int w = 300;
                int h = 225;
                g2.setFont(new Font("Arial", Font.BOLD, 18));
                setSize(w, h);
                FontMetrics fm = g2.getFontMetrics();
                g2.setColor(Color.BLACK);
                int y1 = 50/2 + fm.getHeight()/2;
                g2.drawImage(GameImages.left_click, w - 50, 0, 50, 50, null);
                g2.drawString("Take Stack", w - 55 - fm.stringWidth("Take Stack"), y1);
                int y2 = 50/2 + fm.getHeight()/2 + 55;
                g2.drawImage(GameImages.right_click, w - 50, 55, 50, 50, null);
                g2.drawString("Split/Leave Single", w - 55 - fm.stringWidth("Split/Leave Single"), y2);
                int y3 = 50/2 + fm.getHeight()/2 + 110;
                g2.drawImage(GameImages.q_letter, w - 50, 110, 50, 50, null);
                g2.drawString("Drop Stack", w - 55 - fm.stringWidth("Drop Stack"), y3);

            }
        };
        keyHints.setVisible(false);
        keyHints.setSize(300, 150);
        keyHints.setOpaque(false);
        Main.layeredPane.add(keyHints, Integer.valueOf(3));

        for (int i = 0; i < slots.length; i++) {
            slots[i] = new InventorySlot();
            slots[i].stack = player.inventory.stacks[i];
            if (i <= 3) {
                slots[i].individual = true;
                slots[i].armorType = ArmorType.getByOrdinal(i);
            }
        }
        loadCoordinates();
        this.keyH = player.keyH;
        update();
    }

    public void toggleOpen() {
        if (open) close();
        else open();
    }

    public void open() {
        this.setVisible(true);
        if (Settings.tutorialEnabled.getValue()) keyHints.setVisible(true);
        player.craftingPanel.open();
        open = true;
        update();
    }

    public void close() {
        inv.close();
        pickedImage = null;
        update();
        this.setVisible(false);
        keyHints.setVisible(false);
        player.craftingPanel.close();
        open = false;
    }

    @Override
    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setColor(Color.WHITE);
        g2.fillRoundRect(0, 0, this.getWidth(), this.getHeight(), 25, 25);


        InventorySlot slotOn = null;
        for (int i = 4; i < 22; i++) {
            drawSlot(g2, i);
            slots[i].update();
            if (slots[i].mouseOn) slotOn = slots[i];
        }
        for (int i = 0; i < 4; i++) {
            drawIndividualSlot(g2, i);
            slots[i].update();
            if (slots[i].mouseOn) slotOn = slots[i];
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
        } else if (keyH.dropPressed) {
            dropItem();
            keyH.dropPressed = false;
        }

        player.createModel();
        g2.drawImage(player.down1, 232, 10, 128, 128, null);

        updatePickedItemIm();
        if (!picked.isEmpty()) {
            g2.drawImage(pickedImage, MouseInfo.getPointerInfo().getLocation().x - this.getLocationOnScreen().x - pickedImage.getWidth()/2, MouseInfo.getPointerInfo().getLocation().y - this.getLocationOnScreen().y - pickedImage.getHeight()/2, null);
        } else {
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

        }
        keyHints.repaint();
    }

    public void dropItem() {
        update();
        InventorySlot slot;
        if (isOnSlot()) {
            slot = slots[getIdSlotOn()];
        } else return;
        inv.dropItemStack(slot.stack);

        player.hotbarPanel.dirty = true;
        update();
    }

    public void rightPickItem() {
        update();
        InventorySlot slot;
        if (isOnSlot()) {
            slot = slots[getIdSlotOn()];
        } else return;
        Item tempItem = picked.getItem();
        inv.rightPickItem(slot.getItemStack());
        if (tempItem != slot.stack.getItem()) {
            if (tempItem != Items.NULL && !slot.stack.isEmpty()) {
                pickedImage = slot.pickedItemIm;
            } else if (tempItem == Items.NULL) {
                pickedImage = slot.pickedItemIm;
            } else {
                slot.pickedItemIm = pickedImage;
            }
        }
        if (picked.isEmpty()) {
            pickedImage = null;
        }
        update();
        player.hotbarPanel.dirty = true;
    }

    public void update() {
        picked = inv.picked;
    }

    public void pickItem() {
        update();
        Item tempItem = picked.getItem();
        InventorySlot slot;
        if (isOnSlot()) {
            slot = slots[getIdSlotOn()];
        } else return;
        inv.pickItem(slot);
        if (tempItem != slot.stack.getItem()) {
            pickedImage = slot.pickedItemIm;
        }
        if (picked.isEmpty()) {
            pickedImage = null;
        }
        update();
        player.hotbarPanel.dirty = true;
    }

    public void exchangeItems() {
        update();
        InventorySlot slot;
        if (isOnSlot()) {
            slot = slots[getIdSlotOn()];
        } else return;
        inv.exchangeItems(slot, slots[keyH.getNumPressed() + 4]);

        update();
        player.hotbarPanel.dirty = true;
    }

    private void drawIndividualSlot(Graphics2D g2, int s) {
        slots[s].drawIndividualSlot();
        if (MouseInfo.getPointerInfo().getLocation().x <= coordinates.get(s).x + slots[s].size + this.getLocationOnScreen().x && MouseInfo.getPointerInfo().getLocation().x > coordinates.get(s).x + this.getLocationOnScreen().x && MouseInfo.getPointerInfo().getLocation().y <= coordinates.get(s).y + slots[s].size + this.getLocationOnScreen().y && MouseInfo.getPointerInfo().getLocation().y > coordinates.get(s).y + this.getLocationOnScreen().y) {
            g2.drawImage(slots[s].imgOn, coordinates.get(s).x, coordinates.get(s).y, null);
            slots[s].mouseOn = true;
        } else {
            g2.drawImage(slots[s].img, coordinates.get(s).x, coordinates.get(s).y, null);
            slots[s].mouseOn = false;
        }
    }

    private void updatePickedItemIm() {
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

    private void drawSlot(Graphics2D g2, int s) {
        slots[s].drawSlot();
        if (MouseInfo.getPointerInfo().getLocation().x <= coordinates.get(s).x + slots[s].size + this.getLocationOnScreen().x && MouseInfo.getPointerInfo().getLocation().x > coordinates.get(s).x + this.getLocationOnScreen().x && MouseInfo.getPointerInfo().getLocation().y <= coordinates.get(s).y + slots[s].size + this.getLocationOnScreen().y && MouseInfo.getPointerInfo().getLocation().y > coordinates.get(s).y + this.getLocationOnScreen().y) {
            g2.drawImage(slots[s].imgOn, coordinates.get(s).x, coordinates.get(s).y, null);
            slots[s].mouseOn = true;
        } else {
            g2.drawImage(slots[s].img, coordinates.get(s).x, coordinates.get(s).y, null);
            slots[s].mouseOn = false;
        }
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

    private boolean isOnSlot() {
        return getIdSlotOn() != -1;
    }

    public int getIdSlotOn() {
        for (int i = 0; i < slots.length; i++) {
            if (slots[i].mouseOn) {
                return i;
            }
        }
        return -1;
    }

    private void loadCoordinates() {
        coordinates.put(0, new Point(144, 20));
        coordinates.put(1, new Point(344, 20));
        coordinates.put(2, new Point(144, 97));
        coordinates.put(3, new Point(344, 97));
        int x = 10;
        for (int i = 4; i < 13; i++) {
            coordinates.put(i, new Point(x, 438));
            x+=52;
        }
        int x1 = 10;
        for (int i = 13; i < 22; i++) {
            coordinates.put(i, new Point(x1, 376));
            x1+=52;
        }
    }

}
