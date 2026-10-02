package entity;

import HUD.BossBar;
import HUD.BossBarManager;
import HUD.ItemStack;
import items.UsableItem;
import main.GamePanel;
import util.Hitbox;
import util.Math2;
import util.Recolorable;
import world.World;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

public class SkeletonKing extends LivingEntity implements Recolorable {
    static BufferedImage idle;
    static BufferedImage shootingLeft0, shootingLeft1, shootingLeft2;
    static BufferedImage shootingRight0, shootingRight1, shootingRight2;
    static int IDLE = 0;
    static int CHASING = 1;
    static int SHOOTING = 2;
    int state;
    LivingEntity target = null;
    static int viewRange = 15;
    static int startShootingRange = 10;
    PathFinder pathFinder;
    List<Node> path = new ArrayList<>();
    int pathIndex = 0;
    Point targetLastSeenPlace;
    Point targetWorldLastSeen;
    int pathCounter = 0;
    static Dimension size = new Dimension(96, 96);


    public SkeletonKing(World world) {
        super(world, "skeleton_king");

        this.pathFinder = new PathFinder(world);
        defaultSpeed = 4;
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


    public static void loadImages() {
        idle = setupWithSize("entities/skeleton/skeleton_idle.png", size);
        shootingLeft0 = setupWithSize("entities/skeleton/skeleton_side_shooting_0.png", size);
        shootingLeft1 = setupWithSize("entities/skeleton/skeleton_side_shooting_1.png", size);
        shootingLeft2 = setupWithSize("entities/skeleton/skeleton_side_shooting_2.png", size);
        shootingRight0 = mirrorLRSetupWithSize("entities/skeleton/skeleton_side_shooting_0.png", size);
        shootingRight1 = mirrorLRSetupWithSize("entities/skeleton/skeleton_side_shooting_1.png", size);
        shootingRight2 = mirrorLRSetupWithSize("entities/skeleton/skeleton_side_shooting_2.png", size);
    }

    public void getPathTo(int goalWorldX, int goalWorldY) {
        int tileSize = GamePanel.tileSize;
        int startTileX = Math.floorDiv(worldX, tileSize);
        int startTileY = Math.floorDiv(worldY, tileSize);
        int goalTileX = Math.floorDiv(goalWorldX, tileSize);
        int goalTileY = Math.floorDiv(goalWorldY, tileSize);

        path = new ArrayList<>(pathFinder.findPath(startTileX, startTileY, goalTileX, goalTileY));
        pathIndex = 0;
    }


    private void moveTowards() {
        if (path != null && pathIndex < path.size()) {

            Node target = path.get(pathIndex);
            int targetX = target.worldX * GamePanel.tileSize;
            int targetY = target.worldY * GamePanel.tileSize;

            if (Math.abs(worldX - targetX) < 7 &&
                    Math.abs(worldY - targetY) < 7) {
                pathIndex++;
            }

            int dx = targetX - worldX;
            int dy = targetY - worldY;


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
    }

    @Override
    public void kill() {
        super.kill();
        BossBarManager bossBarManager = world.player.bossBarManager;
        bossBarManager.removeBossBar(bossBarManager.get(this));
        Point pos = getTilePos();
        world.spawnItem(pos.x, pos.y, 0, 0, new ItemStack("skeleton_king_skull", 1));
    }

    @Override
    public void update() {
        super.update();
        BossBarManager bossBarManager = world.player.bossBarManager;
        if (!bossBarManager.contains(this)) {
            bossBarManager.addBossBar(new BossBar(maxHealth, health, name, Color.red, this));
        }
        if (target == null) target = world.getPlayer();
        if (target.distanceToSq(getTilePos().x, getTilePos().y) > viewRange * viewRange) target = null;
        if (target == null) return;
        boolean flag = !target.getTilePos().equals(targetLastSeenPlace);
        if (flag && pathCounter >= 30) {
            getPathTo(target.getWorldPos().x, target.getWorldPos().y);
            pathCounter = 0;
        } else {
            pathCounter++;
        }

        double tileDist = Math.sqrt(target.distanceToSq(getTilePos().x, getTilePos().y));
        if (state == IDLE) {
            if (tileDist <= startShootingRange) {
                use();
                state = SHOOTING;

            } else if (tileDist < viewRange) {
                state = CHASING;
            } else {
                target = null;
                setAngle(-Math.PI/2);
            }
        }
        if (state == CHASING) {
            if (tileDist <= startShootingRange) {
                state = SHOOTING;
                use();
            } else if (tileDist > startShootingRange) {
                moveTowards();
            }
            if (tileDist > viewRange) {
                target = null;
                state = IDLE;
                setAngle(-Math.PI/2);
            }
        }
        if (state == SHOOTING) {
            setAngleToTarget();
            if (tileDist > viewRange) {
                target = null;
                state = IDLE;
                setAngle(-Math.PI/2);
                stopUsing();
            } else if (tileDist > startShootingRange || !world.getGp().colChecker.hasLineOfSight(this, target)) {
                moveTowards();
            }
            UsableItem bow = (UsableItem) getItemOnHand().getItem();
            if (usingTicks < bow.getMaxUseTime()) {
                whileUsing();
            } else if (world.getGp().colChecker.hasLineOfSight(this, target)) {
                setCorrectedAngleToTarget();
                releaseUsing();
            }
        }
        targetLastSeenPlace = target.getTilePos();
        targetWorldLastSeen = target.getWorldPos();
    }

    public void setCorrectedAngleToTarget() {
        int dx = target.worldX - worldX + target.hitHitbox.width/2;
        int dy = target.worldY - worldY + target.hitHitbox.height/2;
        int finalDx;
        int finalDy;
        int dxSpeed;
        int dySpeed;
        if (targetWorldLastSeen.equals(target.getWorldPos())) {
            finalDx = dx;
            finalDy = dy;
        } else {
            dxSpeed = target.worldX - targetWorldLastSeen.x;
            dySpeed = target.worldY - targetWorldLastSeen.y;
            int distX = dx;
            int distY = dy;
            double totalDist = Math.sqrt((double) distX * distX + distY * distY);
            double arrowDist = 0;
            int t = 1;
            while (totalDist > arrowDist) {
                arrowDist = Math2.ARROW_DISTANCES.get(t) == null ? -1 : Math2.ARROW_DISTANCES.get(t);
                if (arrowDist == -1) {
                    return;
                }
                distX += dxSpeed;
                distY += dySpeed;
                totalDist = Math.sqrt((double) distX * distX + distY * distY);
                t++;
            }
            finalDx = distX;
            finalDy = distY;


        }

        double angle = Math.atan2(finalDy, finalDx);

        setAngle(angle);
    }

    public void setAngleToTarget() {
        int dx = target.worldX - worldX;
        int dy = target.worldY - worldY;

        double angle = Math.atan2(dy, dx);

        setAngle(angle);
    }


    @Override
    public void draw(Graphics2D g2, int camX, int camY) {
        BufferedImage image = getActualImageByState();

        if (damaging) {
            image = damageRecolor(image);
        }

        g2.drawImage(image, worldX - camX, worldY - camY, null);
    }

    @Override
    public BufferedImage getActualImageByState() {
        UsableItem usableItem = (UsableItem) getItemOnHand().getItem();
        if (state == IDLE || state == CHASING) {
            return idle;
        } else if (getFacingAngle() >= Math.PI/2 && getFacingAngle() < 3 * Math.PI/2) {
            int index = (usingTicks*3 / usableItem.getMaxUseTime());
            return switch (index) {
                case 0 -> shootingLeft0;
                case 1 -> shootingLeft1;
                case 2, 3 -> shootingLeft2;
                default -> null;
            };
        } else {
            int index = (usingTicks*3 / usableItem.getMaxUseTime());
            return switch (index) {
                case 0 -> shootingRight0;
                case 1 -> shootingRight1;
                case 2, 3 -> shootingRight2;
                default -> null;
            };
        }
    }

    @Override
    public ItemStack getItemOnHand() {
        return new ItemStack("bow", 1);
    }
}
