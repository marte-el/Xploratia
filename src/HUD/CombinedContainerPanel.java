package HUD;

import entity.player.Player;

import java.awt.*;
import java.util.Objects;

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
        for (int i = 0; i < slots.length; i++) {
            drawContainerSlot(g2, i);
            slots[i].update();
        }
        for (int i = 0; i < slots2.length; i++) {
            drawSecondContainerSlot(g2, i);
            slots2[i].update();
        }
        for (int i = 0; i < 18; i++) {
            drawPlayerSlot(g2, i);
            playerSlots[i].update();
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
