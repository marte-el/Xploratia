package entity;

import main.GamePanel;
import world.World;

import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;

public class ArrowEntity extends ProjectileEntity {

    public static final Dimension hitHitboxSize = new Dimension(GamePanel.tileSize, GamePanel.tileSize);
    public static final Dimension colHitboxSize = new Dimension(10, 10);
    public static BufferedImage movingImage;
    public static BufferedImage floorImage;
    public static final int MAX_TIME_ALIVE = 3600; // 1 min
    public int timeAlive = 0;
    static {
        loadImages();
    }

    public ArrowEntity(World world, LivingEntity thrower) {
        super(world, "arrow", thrower, hitHitboxSize, colHitboxSize);
    }

    public static ArrowEntity create(World world, double speed, double angleInRad, Point worldPos, LivingEntity thrower, double baseDamage) {
        ArrowEntity arrow = new ArrowEntity(world, thrower);
        arrow.setSpeed(speed, angleInRad);
        arrow.setPos(worldPos);
        arrow.setImagesByAngle();
        arrow.setBaseDamage(baseDamage);
        return arrow;
    }



    @Override
    public void setImagesByAngle() {
        int x = movingImage.getWidth();
        int y = movingImage.getHeight();
        AffineTransform at = new AffineTransform();
        at.rotate(angleInRad, (double) x /2, (double) y /2);
        BufferedImage movingRotated = new BufferedImage(x, y, Transparency.TRANSLUCENT);
        Graphics2D g2 = movingRotated.createGraphics();
        g2.setTransform(at);
        g2.drawImage(movingImage, 0, 0, null);
        if (floorImage == null) return;
        int x1 = floorImage.getWidth();
        int y1 = floorImage.getHeight();
        AffineTransform at1 = new AffineTransform();
        at1.rotate(angleInRad, (double) x1 /2, (double) y1 /2);
        BufferedImage floorRotated = new BufferedImage(x1, y1, Transparency.TRANSLUCENT);
        Graphics2D g21 = floorRotated.createGraphics();
        g21.setTransform(at1);
        g21.drawImage(floorImage, 0, 0, null);

        rotatedMovingImage = movingRotated;
        rotatedFloorImage = floorRotated;
        g2.dispose();
        g21.dispose();
    }

    public static void loadImages() {
        movingImage = setupWithSize("entities/moving_arrow.png", hitHitboxSize);
        floorImage = setupWithSize("entities/floor_arrow.png", hitHitboxSize);
    }

    @Override
    public void onHit(LivingEntity objective) {
        objective.damageEntity(thrower, baseDamage * speed/5);
        kill();
    }

    @Override
    public void update() {
        if (!moving) {
            timeAlive++;
            if (timeAlive >= MAX_TIME_ALIVE) kill();
            return;
        }
        if (speed < 4) {
            speed *= 0.60;
        } else if (speed < 6) {
            speed *= 0.7;
        } else if (speed < 8) {
            speed *= 0.8;
        } else if (speed < 10) {
            speed *= 0.8;
        } else {
            speed *= 0.99;
        }
        super.update();
    }

    @Override
    public void draw(Graphics2D g2, int camX, int camY) {
        BufferedImage image = getActualImageByState();

        g2.drawImage(image, worldX - camX - hitHitboxSize.width/2, worldY - camY - hitHitboxSize.height/2, null);
    }

    @Override
    public BufferedImage getActualImageByState() {
        return moving ? rotatedMovingImage : rotatedFloorImage;
    }
}
