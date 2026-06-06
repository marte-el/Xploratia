package HUD;

import entity.player.Player;
import items.Items;
import items.ItemTextureLoader;
import main.KeyHandler;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class InventoryPanel extends JPanel {
    Player player;
    KeyHandler keyH;
    public InventorySlot[] slots = new InventorySlot[27];
    Inventory inv;
    public boolean open = false;
    Map<Integer, Point> coordinates = new HashMap<>();
    final String nullIt = Items.nullIt;
    String pickedName = nullIt;
    BufferedImage pickedImage;
    int pickedAmount = 0;



    public InventoryPanel(Player player) {
        this.setVisible(false);
        this.setLayout(null);
        this.setBackground(Color.WHITE);
        loadCoordinates();
        this.player = player;
        this.inv = player.inventory;

        for (int i = 0; i < slots.length; i++) {
            slots[i] = new InventorySlot();
            slots[i].stack = player.inventory.stacks[i];
        }
        this.keyH = player.keyH;
        update();
    }

    public void toggleOpen() {
        if (open) close();
        else open();
    }

    public void open() {
        this.setVisible(true);
        this.setOpaque(true);
        open = true;
        update();
    }

    public void close() {
        inv.close();
        pickedImage = null;
        update();
        this.setVisible(false);
        this.setOpaque(false);
        open = false;
    }

    @Override
    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;


        drawIndividualSlot(g2, 0);
        drawIndividualSlot(g2, 1);
        drawIndividualSlot(g2, 2);
        drawIndividualSlot(g2, 3);

        for (int i = 4; i < 22; i++) {
            drawSlot(g2, i);
            slots[i].update();
        }

        if (keyH.leftClickPressed) {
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

        g2.dispose();
    }

    public void rightPickItem() {
        update();
        InventorySlot slot;
        if (isOnSlot()) {
            slot = slots[getIdSlotOn()];
        } else return;
        String tempName = pickedName;
        inv.rightPickItem(slot.getItemStack());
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
        update();
        player.hotbarPanel.dirty = true;
    }

    public void update() {
        pickedName = inv.picked.itemName;
        pickedAmount = inv.picked.amount;
    }

    public void pickItem() {
        update();
        String tempName = pickedName;
        InventorySlot slot;
        if (isOnSlot()) {
            slot = slots[getIdSlotOn()];
        } else return;
        inv.pickItem(slot.getItemStack());
        if (!Objects.equals(tempName, slot.stack.itemName)) {
            pickedImage = slot.pickedItemIm;
        }
        if (pickedAmount == 0) {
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
        inv.exchangeItems(slot.getItemStack());

        update();
        player.hotbarPanel.dirty = true;
    }

    private void drawIndividualSlot(Graphics2D g2, int s) {
        slots[s].drawIndividualSlot();
        g2.drawImage(slots[s].img, coordinates.get(s).x, coordinates.get(s).y, null);

    }

    private void updatePickedItemIm() {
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
