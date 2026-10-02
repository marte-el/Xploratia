package entity;

import HUD.ItemStack;
import entity.player.Player;
import items.ItemTextureLoader;
import main.CollisionChecker;
import main.GamePanel;
import world.World;

import java.awt.*;
import java.awt.image.BufferedImage;

public class ItemEntity extends Entity {

    ItemStack stack;
    BufferedImage image;
    int cooldown = 0;
    public double vx = 0, vy = 0;

    public ItemEntity(World world, ItemStack stack) {
        super(world, "item_entity");
        maxHealth = 1;
        health = 1;
        this.stack = stack;
        this.colHitbox.width = GamePanel.tileSize;
        this.colHitbox.height = GamePanel.tileSize;
        if (stack.isEmpty()) this.kill();
    }

    public void loadItemImage() {
        image = ItemTextureLoader.get(stack.getItem());
    }

    public void setStack(ItemStack stack) {
        this.stack = stack;
    }

    @Override
    public void update() {
        if (cooldown > 0) cooldown--;
        if (vx != 0) {
            vx -= Math.signum(vx)/10;
        }
        if (vy != 0) {
            vy -= Math.signum(vy)/10;
        }
        if (vx < 1 && vx > -1 && vy < 1 && vy > -1) {
            vx = 0;
            vy = 0;
        }
        world.getGp().colChecker.moveItemWithCol(this);
        if (CollisionChecker.intersects(world.getPlayer(), this) && cooldown == 0) {
            pickUp(world.getPlayer());
        }
    }

    public void setCooldown(int cooldown) {
        this.cooldown = cooldown;
    }

    public int getCooldown() {
        return cooldown;
    }

    public void setVelocity(double vx, double vy) {
        this.vx = vx;
        this.vy = vy;
    }

    public void pickUp(Player player) {
        if (player.inventory.canFitStack(stack)) {
            player.give(stack);
            this.kill();
        }
    }

    @Override
    public void draw(Graphics2D g2, int camX, int camY) {
        loadItemImage();
        g2.drawImage(image, worldX - camX, worldY - camY, GamePanel.tileSize/2, GamePanel.tileSize/2, null);
    }

    @Override
    public BufferedImage getActualImageByState() {
        return null;
    }
}
