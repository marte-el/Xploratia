package entity;

import entity.player.Player;
import main.GamePanel;
import tiles.states.models.TileModel;
import util.Hitbox;
import util.Recolorable;
import world.World;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.lang.management.PlatformLoggingMXBean;

public abstract class Entity implements Recolorable {
    public int worldX, worldY;
    public int speed;
    public BufferedImage up1, up2, down1, down2, left1, left2, right1, right2;
    public BufferedImage actualImage;
    public Direction direction;
    public Hitbox colHitbox, hitHitbox;
    public boolean collisionYOn = false;
    public boolean collisionXOn = false;
    public Direction xMove, yMove;
    public int layer = 1;
    public int spriteCounter = 0;
    public int spriteNum = 1;
    public double health;
    public double maxHealth;
    public int hitCounter = 0;
    public int maxHit;
    public int attackCounter = 0;
    public int maxAttack;
    public int normalSpeed;
    public boolean damaging = false;
    public int damageInd = 0;
    public int knockbackCapacity;
    public int knockbackReceived;
    public int dxHit, dyHit;
    public String name;
    public World world;

    public Entity(World world, String name) {
        this.world = world;
        this.name = name;
        this.colHitbox = new Hitbox();
        this.hitHitbox = new Hitbox();

    }

    public void damageEntity(Entity origin, int amount) {
        if (this instanceof Player pl) {
            if (pl.creative) return;
        }
        if (this.hitCounter >= maxHit && origin.attackCounter >= origin.maxAttack) {
            this.health -= amount;

            this.dxHit = this.worldX - origin.worldX;
            this.dyHit = this.worldY - origin.worldY;
            this.knockbackReceived = origin.knockbackCapacity;
            this.damaging = true;
            this.damageInd = 0;
            this.hitCounter = 0;
        }

        if (this.health <= 0) {
            kill();
            System.out.println(this.name + " was killed by " + origin.name);
        }
    }
    protected static BufferedImage setup(String location) {
        BufferedImage scaled = new BufferedImage(GamePanel.tileSize, GamePanel.tileSize, Transparency.TRANSLUCENT);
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
            g2.drawImage(ImageIO.read(is), 0, 0, GamePanel.tileSize, GamePanel.tileSize, null);
        } catch (Exception e) {
            System.out.println("Can't load Image: " + location);
        }

        return scaled;
    }

    protected static BufferedImage mirrorLRSetup(String location) {
        BufferedImage scaled = new BufferedImage(GamePanel.tileSize, GamePanel.tileSize, Transparency.TRANSLUCENT);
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
            AffineTransform at = new AffineTransform();
            at.translate(scaled.getWidth(), 0);
            at.scale(-1, 1);
            g2.setTransform(at);
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
            g2.drawImage(ImageIO.read(is), 0, 0, GamePanel.tileSize, GamePanel.tileSize, null);
            g2.dispose();
        } catch (Exception e) {
            System.out.println("Can't load Image: " + location);
        }

        return scaled;
    }

    public int getDiagonalSpeed() {
        return (int)Math.round(Math.sqrt((double) (normalSpeed * normalSpeed) / 2));
    }

    public abstract void loadImages() throws IOException;

    public abstract void update();

    public void kill() {
        int tx = Math.floorDiv(worldX, GamePanel.tileSize);
        int ty = Math.floorDiv(worldY, GamePanel.tileSize);
        world.getChunkIn(tx, ty).eManager.killEntity(this);
    }


    public abstract void draw(Graphics2D g2, int camX, int camY);

    public abstract BufferedImage getActualImageByState();

    public BufferedImage getActualImage() {
        return actualImage;
    }
}
