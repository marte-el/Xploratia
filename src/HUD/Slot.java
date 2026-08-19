package HUD;


import items.ItemTextureLoader;
import tiles.states.models.TileModel;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.InputStream;

public class Slot {
    public BufferedImage unSelIm, selIm, itemIm;
    public boolean selected;
    public String itemName;
    public int amount;

    public Slot(InventorySlot inventorySlot) {
        this.itemName = inventorySlot.stack.getItemName();
        this.amount = inventorySlot.stack.getAmount();
        unSelIm = setup("player/unsel_slot.png");
        selIm = setup("player/sel_slot.png");

        Graphics2D g = unSelIm.createGraphics();

        g.dispose();
    }

    private BufferedImage setup(String location) {
        BufferedImage scaled = new BufferedImage(32, 32, Transparency.TRANSLUCENT);
        Graphics2D g2 = scaled.createGraphics();
        if (location == null) {
            System.err.println("Image location is null");
            return null;
        }

        InputStream is = TileModel.class.getClassLoader().getResourceAsStream(location);

        if (is == null) {
            System.err.println("Image location resource not found → " + location);
            return null;
        }
        try {
            g2.drawImage(ImageIO.read(is), 0, 0, 32, 32, null);
        } catch (Exception e) {
            System.out.println("Can't load Image: " + location);
        }

        return scaled;
    }

    public boolean isSelected() {
        return selected;
    }
    public void updateImage() {
        try {
            this.itemIm = ItemTextureLoader.get(itemName);
        } catch (Exception e) {
            System.err.println("Could not find image of name: " + itemName);
        }
    }
}
