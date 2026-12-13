package entity;

import HUD.BossBar;
import HUD.BossBarManager;
import HUD.ItemStack;
import main.GamePanel;
import world.World;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;

public class ZombieKing extends LivingEntity {
    PathFinder pathFinder;
    public static BufferedImage up1O, up2O, down1O, down2O, left1O, left2O, right1O, right2O;
    ArrayList<Node> path = new ArrayList<>();
    int pathIndex;
    int pathCounter = 0;
    LivingEntity target = null;
    int viewRangePix;
    static Dimension size = new Dimension(96, 96);

    public ZombieKing(World world) {
        super(world, "zombie_king");

        this.pathFinder = new PathFinder(world);
        defaultSpeed = 1;
        direction = Direction.DOWN;
        colHitbox.setRelativePos(18, 36);
        colHitbox.setSize(60, 60);
        hitHitbox.setRelativePos(-24, -24);
        hitHitbox.setSize(96, 96);
        maxHealth = 40;
        health = 40;
        maxHit = 30;
        knockbackCapacity = 6;
        loadImages();
        setAngle(-Math.PI/2);
    }

    public void getPathTo(int goalWorldX, int goalWorldY) {
        int tileSize = GamePanel.tileSize;
        int startTileX = Math.floorDiv(worldX, tileSize);
        int startTileY = Math.floorDiv(worldY, tileSize);
        int goalTileX = Math.floorDiv(goalWorldX, tileSize);
        int goalTileY = Math.floorDiv(goalWorldY, tileSize);

        pathFinder.findPath(startTileX, startTileY, goalTileX, goalTileY);
        path = new ArrayList<>(pathFinder.path);
        pathIndex = 0;

    }

    private void moveTowards(int targetX, int targetY) {

        int dx = targetX - worldX;
        int dy = targetY - worldY;

        setAngle(Math.atan2(dy, dx));

        if (isOnWater() || isOnCobweb()) {
            normalSpeed = (int) ((double) defaultSpeed * 0.5);
        } else normalSpeed = defaultSpeed;


        if (Math.abs(dx) > 0) {
            if (Integer.signum(dx) == -1) xMove = Direction.LEFT;
            if (Integer.signum(dx) == 1) xMove = Direction.RIGHT;
        } else xMove = null;

        if (Math.abs(dy) > 0) {
            if (Integer.signum(dy) == -1) yMove = Direction.UP;
            if (Integer.signum(dy) == 1) yMove = Direction.DOWN;
        } else yMove = null;

        if (Math.abs(dx) > 0 && Math.abs(dy) > 0) {
            speed = getDiagonalSpeed();
        } else {
            speed = normalSpeed;
        }

        world.getGp().colChecker.moveEntWithCollision(this);
        xMove = null;
        yMove = null;
    }

    @Override
    public void kill() {
        super.kill();
        BossBarManager bossBarManager = world.player.bossBarManager;
        bossBarManager.removeBossBar(bossBarManager.get(this));
        Point pos = getTilePos();
        world.spawnItem(pos.x, pos.y, 0, 0, new ItemStack("zombie_king_skull", 1));
    }

    @Override
    public void update() {
        super.update();

        BossBarManager bossBarManager = world.player.bossBarManager;
        if (!bossBarManager.contains(this)) {
            bossBarManager.addBossBar(new BossBar(maxHealth, health, name, Color.green, this));
        }

        int tileSize = GamePanel.tileSize;
        int dx = world.getPlayer().worldX - worldX;
        int dy = world.getPlayer().worldY - worldY;
        double dist = dx * dx + dy * dy;
        if (pathCounter > 30 && world.getGp().colChecker.hasLineOfSight(this, world.getPlayer()) && dist < viewRangePix * viewRangePix) {
            pathCounter = 0;
            target = world.getPlayer();
            if (!world.getPlayer().creative && !world.getPlayer().dead) getPathTo(world.getPlayer().worldX+tileSize/2, world.getPlayer().worldY+tileSize/2);
            for (int i = 0; i < path.size(); i++) {
                System.out.println(i + ": " + path.get(i).worldX + ", " + path.get(i).worldY + ", " + path.get(i).solid);
            }
        }
        if (knockbackReceived > 0) {
            world.getGp().colChecker.knockbackEntWithCol(this, dxHit, dyHit, knockbackReceived);
            knockbackReceived--;
        } else if (path != null && pathIndex < path.size()) {

            Node target = path.get(pathIndex);
            int targetX = target.worldX * tileSize;
            int targetY = target.worldY * tileSize;

            moveTowards(targetX, targetY);

            if (Math.abs(worldX - targetX) < 4 &&
                    Math.abs(worldY - targetY) < 4) {
                pathIndex++;
            }

        }
        if (target != null) {
            dist = Math.sqrt((target.worldX - worldX) * (target.worldX - worldX) + (target.worldY - worldY) * (target.worldY - worldY));
            if (dist < 48) {
                target.damageEntity(this, 1);
            }
        }
        //---------- Counters ----------------
        pathCounter++;
        super.update();

    }

    @Override
    public ItemStack getItemOnHand() {
        return null;
    }

    @Override
    public BufferedImage getActualImageByState() {
        down1 = down1O;
        return down1;
    }

    public static void loadImages() {
        down1O = setupWithSize("entities/zombie.png", size);
    }

    @Override
    public void draw(Graphics2D g2, int camX, int camY) {
        BufferedImage image = getActualImageByState();

        if (damaging) {
            image = damageRecolor(image);
        }
        System.out.println("image: " + image.getWidth() + " " + image.getHeight());
        g2.drawImage(image, worldX - camX, worldY - camY, null);
    }

    @Override
    public ItemStack getProjectileForBow() {
        return new ItemStack();
    }
}
