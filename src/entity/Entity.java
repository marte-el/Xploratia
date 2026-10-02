package entity;

import entity.player.Player;
import main.GamePanel;
import tiles.Tiles;
import tiles.states.models.TileModel;
import util.Hitbox;
import util.Recolorable;
import world.World;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.InputStream;

public abstract class Entity implements Recolorable {
    public int worldX, worldY;
    public int speed;
    public BufferedImage up1O, up2O, down1O, down2O, left1O, left2O, right1O, right2O;
    public BufferedImage up1, up2, down1, down2, left1, left2, right1, right2;
    public BufferedImage actualImage;
    public Direction direction;
    public Hitbox colHitbox, hitHitbox;
    public boolean collisionYOn = false;
    public boolean collisionXOn = false;
    public Direction xMove, yMove;
    public boolean hasToSave = false;
    public int layer = 1;
    public int spriteCounter = 0;
    public int spriteNum = 1;
    public double health;
    public int maxHealth;
    public int hitCounter = 0;
    public int maxHit;
    public int attackCounter = 0;
    public int maxAttack;
    public int normalSpeed;
    public int defaultSpeed;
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

    public boolean isOnWater() {
        int tx = Math.floorDiv(worldX+GamePanel.tileSize/2, GamePanel.tileSize);
        int ty = Math.floorDiv(worldY+GamePanel.tileSize/2, GamePanel.tileSize);
        return world.getTile(tx, ty, 0) == Tiles.WATER;
    }
    public boolean isOnCobweb() {
        int tx = Math.floorDiv(worldX+GamePanel.tileSize/2, GamePanel.tileSize);
        int ty = Math.floorDiv(worldY+GamePanel.tileSize/2, GamePanel.tileSize);
        return world.getTile(tx, ty, 0) == Tiles.COBWEB || world.getTile(tx, ty, 1) == Tiles.COBWEB;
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

    protected static BufferedImage setupWithSize(String location, Dimension size) {
        BufferedImage scaled = new BufferedImage(size.width, size.height, Transparency.TRANSLUCENT);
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
            g2.drawImage(ImageIO.read(is), 0, 0, size.width, size.height, null);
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

    protected static BufferedImage mirrorLRSetupWithSize(String location, Dimension size) {
        BufferedImage scaled = new BufferedImage(size.width, size.height, Transparency.TRANSLUCENT);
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
            g2.drawImage(ImageIO.read(is), 0, 0, size.width, size.height, null);
            g2.dispose();
        } catch (Exception e) {
            System.out.println("Can't load Image: " + location);
        }

        return scaled;
    }

    public int getDiagonalSpeed() {
        return (int)Math.round(Math.sqrt((double) (normalSpeed * normalSpeed) / 2));
    }

    public static void loadImages() throws IOException{};

    public abstract void update();

    public void kill() {
        world.removeEntity(this);
    }

    public void save(DataOutputStream dos) {

    }

    public void load(DataInputStream dis) {

    }

    public void setPos(Point worldPos) {
        this.worldX = worldPos.x;
        this.worldY = worldPos.y;
    }

    public Point getTilePos() {
        return new Point(Math.floorDiv(worldX, GamePanel.tileSize), Math.floorDiv(worldY, GamePanel.tileSize));
    }

    public Point getWorldPos() {
        return new Point(worldX, worldY);
    }

    public abstract void draw(Graphics2D g2, int camX, int camY);

    public abstract BufferedImage getActualImageByState();

    public BufferedImage getActualImage() {
        return actualImage;
    }
}
