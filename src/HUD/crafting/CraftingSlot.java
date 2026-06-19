package HUD.crafting;

import items.Item;
import items.ItemTextureLoader;
import items.Items;

import java.awt.*;
import java.awt.image.BufferedImage;

public class CraftingSlot {

    public int x, y = 0;
    CraftingRecipe recipe;
    public static int size = 60;
    public Item item;
    public BufferedImage img;
    public boolean canCraft, lastCanCraft;

    public CraftingSlot(CraftingRecipe recipe) {
        this.recipe = recipe;
        this.item = recipe.result;
    }

    public void drawSlot() {
        img = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        if (canCraft) {
            g2.setColor(new Color(175, 250, 175));
            g2.fillRect(x, y, size, size);
            g2.setColor(new Color(100, 200, 100));
            g2.drawRect(x, y, size - 1, size - 1);
        } else {
            g2.setColor(new Color(250, 175, 175));
            g2.fillRect(x, y, size, size);
            g2.setColor(new Color(200, 100, 100));
            g2.drawRect(x, y, size - 1, size - 1);
        }

        if (item != Items.NULL) {
            g2.drawImage(ItemTextureLoader.get(item), 2, 2, size - 4, size - 4, null);
        }
    }


}

