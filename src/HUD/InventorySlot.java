package HUD;

import items.Item;
import items.Items;
import items.ItemTextureLoader;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.Objects;

public class InventorySlot {
    public int x, y;

    public int size = 52;
    public ItemStack stack;
    public BufferedImage img, imgOn, pickedItemIm;
    public boolean mouseOn;
    public InventorySlot() {
        this.stack = new ItemStack();
    }

    public ItemStack getItemStack() {
        return this.stack;
    }

    public void update() {
        stack.update();
    }

    public void drawSlot() {
        img = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        g2.setColor(new Color(200, 200, 200));
        g2.fillRect(x, y, size, size);
        g2.setColor(new Color(100, 100, 100));
        g2.drawRect(x, y, size-1, size-1);
        Item item = Items.getItem(stack.itemName);
        if (item != Items.NULL) {
            g2.drawImage(ItemTextureLoader.get(item), x + 8, y + 8, size - 16, size - 16, null);
            if (stack.amount > 1) {
                g2.setColor(Color.BLACK);
                g2.setFont(new Font("Arial", Font.BOLD, 20));
                FontMetrics fm = g2.getFontMetrics();
                int textWidth = fm.stringWidth(Integer.toString(stack.amount));

                g2.drawString(Integer.toString(stack.amount), this.x + size - textWidth - 1, y + size - 4);
                g2.setColor(Color.WHITE);
                g2.drawString(Integer.toString(stack.amount), this.x + size - textWidth - 3, size + y - 6);
            }
        }
        imgOn = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2On = imgOn.createGraphics();
        g2On.setColor(new Color(240, 240, 240));
        g2On.fillRect(x, y, size, size);
        g2On.setColor(new Color(100, 100, 100));
        g2On.drawRect(x, y, size-1, size-1);

        if (item != Items.NULL) {
            g2On.drawImage(ItemTextureLoader.get(item), x + 8, y + 8, size - 16, size - 16, null);
            if (stack.amount > 1) {
                g2On.setColor(Color.BLACK);
                g2On.setFont(new Font("Arial", Font.BOLD, 20));
                FontMetrics fm = g2On.getFontMetrics();
                int textWidth = fm.stringWidth(Integer.toString(stack.amount));

                g2On.drawString(Integer.toString(stack.amount), this.x + size - textWidth - 1, y + size - 4);
                g2On.setColor(Color.WHITE);
                g2On.drawString(Integer.toString(stack.amount), this.x + size - textWidth - 3, size + y - 6);
            }
        }

        pickedItemIm = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2it = pickedItemIm.createGraphics();

        if (item != Items.NULL) {
            g2it.drawImage(ItemTextureLoader.get(item), x + 8, y + 8, size - 12, size - 12, null);
            if (stack.amount > 1) {
                g2it.setColor(Color.BLACK);
                g2it.setFont(new Font("Arial", Font.BOLD, 22));
                FontMetrics fm = g2it.getFontMetrics();
                int textWidth = fm.stringWidth(Integer.toString(stack.amount));

                g2it.drawString(Integer.toString(stack.amount), this.x + size - textWidth - 1, y + size - 4);
                g2it.setColor(Color.WHITE);
                g2it.drawString(Integer.toString(stack.amount), this.x + size - textWidth - 3, size + y - 6);
            }
        }
    }

    public void drawIndividualSlot() {
        img = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        g2.setColor(new Color(150, 150, 150));
        g2.fillRect(x, y, size, size);
        g2.setColor(new Color(200, 200, 200));
        g2.fillRect(x+5, y+5, size-10, size-10);

        if (!Objects.equals(stack.itemName, Items.nullIt)) {
            g2.drawImage(ItemTextureLoader.get(stack.itemName), x+8, y+8, size-16, size-16, null);
            if (stack.amount > 1) {
                g2.setColor(Color.BLACK);
                g2.setFont(new Font("Arial", Font.BOLD, 20));
                g2.drawString(Integer.toString(stack.amount), x+size-18, y+size-6);
                g2.setColor(Color.WHITE);
                g2.drawString(Integer.toString(stack.amount), x+size-20, size+y-8);

            }
        }

        g2.dispose();
    }



}
