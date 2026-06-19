package entity;

import HUD.ItemStack;
import entity.player.Player;
import items.ItemTextureLoader;
import items.Items;
import main.CollisionChecker;
import main.GamePanel;
import world.World;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.Objects;

public class ItemEntity extends Entity {

    ItemStack stack;
    BufferedImage image;

    public ItemEntity(World world, ItemStack stack) {
        super(world, "item_entity");
        maxHealth = 1;
        health = 1;
        this.stack = stack;
        this.colHitbox.width = GamePanel.tileSize;
        this.colHitbox.height = GamePanel.tileSize;
        if (Objects.equals(this.stack.itemName, Items.nullIt) || this.stack.amount <= 0) this.kill();
    }

    @Override
    public void loadImages() {
        image = ItemTextureLoader.get(stack.item);
    }

    public void setStack(ItemStack stack) {
        this.stack = stack;
    }

    @Override
    public void update() {
        System.out.println("upd");
        if (CollisionChecker.intersects(world.getPlayer(), this)) {
            System.out.println("intersects");
            pickUp(world.getPlayer());
        }
    }

    public void pickUp(Player player) {
        player.give(stack);
        this.kill();
    }

    @Override
    public void damageEntity(Entity origin, int amount) {}

    @Override
    public void draw(Graphics2D g2, int camX, int camY) {
        loadImages();
        g2.drawImage(image, worldX - camX, worldY - camY, GamePanel.tileSize/2, GamePanel.tileSize/2, null);
    }

    @Override
    public BufferedImage getActualImageByState() {
        return null;
    }
}
