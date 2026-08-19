package HUD;

import items.ArmorType;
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
    public boolean individual = false;
    public ArmorType armorType;
    public InventorySlot() {
        this.stack = new ItemStack();
    }

    public ItemStack getItemStack() {
        return this.stack;
    }

    public void update() {
        stack.update();
        stack.getItem();
    }

    public void drawSlot() {
        img = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        g2.setColor(new Color(200, 200, 200));
        g2.fillRect(x, y, size, size);
        g2.setColor(new Color(100, 100, 100));
        g2.drawRect(x, y, size-1, size-1);
        Item item = stack.getItem();
        if (!stack.isEmpty()) {
            g2.drawImage(ItemTextureLoader.get(item), x + 8, y + 8, size - 16, size - 16, null);
            if (stack.getAmount() > 1) {
                g2.setColor(Color.BLACK);
                g2.setFont(new Font("Arial", Font.BOLD, 20));
                FontMetrics fm = g2.getFontMetrics();
                int textWidth = fm.stringWidth(Integer.toString(stack.getAmount()));

                g2.drawString(Integer.toString(stack.getAmount()), this.x + size - textWidth - 1, y + size - 4);
                g2.setColor(Color.WHITE);
                g2.drawString(Integer.toString(stack.getAmount()), this.x + size - textWidth - 3, size + y - 6);
            }
        }
        imgOn = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2On = imgOn.createGraphics();
        g2On.setColor(new Color(240, 240, 240));
        g2On.fillRect(x, y, size, size);
        g2On.setColor(new Color(100, 100, 100));
        g2On.drawRect(x, y, size-1, size-1);

        if (!stack.isEmpty()) {
            g2On.drawImage(ItemTextureLoader.get(item), x + 8, y + 8, size - 16, size - 16, null);
            if (stack.getAmount() > 1) {
                g2On.setColor(Color.BLACK);
                g2On.setFont(new Font("Arial", Font.BOLD, 20));
                FontMetrics fm = g2On.getFontMetrics();
                int textWidth = fm.stringWidth(Integer.toString(stack.getAmount()));

                g2On.drawString(Integer.toString(stack.getAmount()), this.x + size - textWidth - 1, y + size - 4);
                g2On.setColor(Color.WHITE);
                g2On.drawString(Integer.toString(stack.getAmount()), this.x + size - textWidth - 3, size + y - 6);
            }
        }

        pickedItemIm = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2it = pickedItemIm.createGraphics();

        if (!stack.isEmpty()) {
            g2it.drawImage(ItemTextureLoader.get(item), x + 8, y + 8, size - 12, size - 12, null);
            if (stack.getAmount() > 1) {
                g2it.setColor(Color.BLACK);
                g2it.setFont(new Font("Arial", Font.BOLD, 22));
                FontMetrics fm = g2it.getFontMetrics();
                int textWidth = fm.stringWidth(Integer.toString(stack.getAmount()));

                g2it.drawString(Integer.toString(stack.getAmount()), this.x + size - textWidth - 1, y + size - 4);
                g2it.setColor(Color.WHITE);
                g2it.drawString(Integer.toString(stack.getAmount()), this.x + size - textWidth - 3, size + y - 6);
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

        Item item = stack.getItem();

        if (!stack.isEmpty()) {
            g2.drawImage(ItemTextureLoader.get(stack.getItem()), x+8, y+8, size-16, size-16, null);
            if (stack.getAmount() > 1) {
                g2.setColor(Color.BLACK);
                g2.setFont(new Font("Arial", Font.BOLD, 20));
                g2.drawString(Integer.toString(stack.getAmount()), x+size-18, y+size-6);
                g2.setColor(Color.WHITE);
                g2.drawString(Integer.toString(stack.getAmount()), x+size-20, size+y-8);

            }
        }

        imgOn = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2On = imgOn.createGraphics();
        g2On.setColor(new Color(240, 240, 240));
        g2On.fillRect(x, y, size, size);
        g2On.setColor(new Color(100, 100, 100));
        g2On.fillRect(x+5, y+5, size-10, size-10);

        if (!stack.isEmpty()) {
            g2On.drawImage(ItemTextureLoader.get(item), x + 8, y + 8, size - 16, size - 16, null);
            if (stack.getAmount() > 1) {
                g2On.setColor(Color.BLACK);
                g2On.setFont(new Font("Arial", Font.BOLD, 20));
                FontMetrics fm = g2On.getFontMetrics();
                int textWidth = fm.stringWidth(Integer.toString(stack.getAmount()));

                g2On.drawString(Integer.toString(stack.getAmount()), this.x + size - textWidth - 1, y + size - 4);
                g2On.setColor(Color.WHITE);
                g2On.drawString(Integer.toString(stack.getAmount()), this.x + size - textWidth - 3, size + y - 6);
            }
        }

        pickedItemIm = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2it = pickedItemIm.createGraphics();

        if (!stack.isEmpty()) {
            g2it.drawImage(ItemTextureLoader.get(item), x + 8, y + 8, size - 12, size - 12, null);
            if (stack.getAmount() > 1) {
                g2it.setColor(Color.BLACK);
                g2it.setFont(new Font("Arial", Font.BOLD, 22));
                FontMetrics fm = g2it.getFontMetrics();
                int textWidth = fm.stringWidth(Integer.toString(stack.getAmount()));

                g2it.drawString(Integer.toString(stack.getAmount()), this.x + size - textWidth - 1, y + size - 4);
                g2it.setColor(Color.WHITE);
                g2it.drawString(Integer.toString(stack.getAmount()), this.x + size - textWidth - 3, size + y - 6);
            }
        }


        g2.dispose();
    }



}
