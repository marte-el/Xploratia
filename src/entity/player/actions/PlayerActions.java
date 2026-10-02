package entity.player.actions;

import HUD.InventorySlot;
import HUD.ItemStack;
import entity.Direction;
import entity.LivingEntity;
import entity.player.Player;
import items.*;
import main.CollisionChecker;
import main.GamePanel;
import main.KeyHandler;
import tiles.tags.TileTags;
import tiles.Tiles;
import tiles.TilePlaceContext;
import util.GameImages;
import world.Chunk;
import tiles.Tile;
import world.World;
import world.wldgen.structure.StructureCreator;
import world.wldgen.structure.StructurePiece;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionListener;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

public class PlayerActions implements MouseMotionListener {

    GamePanel gp;
    KeyHandler keyH;
    World world;
    Player player;

    private volatile int lastMouseScreenX, lastMouseScreenY;
    private volatile boolean mousePosKnown = false;
    double mouseDirectionX, mouseDirectionY;
    double distance;
    public int lastClickTileX;
    public int lastClickTileY;
    Chunk chunk;
    Tile lastClickTileL0, lastClickTileL1;
    public int breakingProgress = 0;
    static final int stepsToBreak = 5;
    int breakingTicks = 0;
    Point worldPos, tilePos;
    Point breakingTileCoordinate = new Point();
    Point selectedCorner1, selectedCorner2 = new Point(0, 0);
    public double angle;
    public int useDelayCount = 0;
    public int breakDelayCount = 0;
    public static final int USE_DELAY = 20; //0.3 s
    public static final int CREATIVE_BREAK_DELAY = 20; //0.3 s
    Point mouseScreen, panelScreen;

    public PlayerActions(GamePanel gp, Player player) {
        this.gp = gp;
        this.keyH = player.keyH;
        this.world = gp.world;
        this.player = player;
        gp.addMouseMotionListener(this);
    }

    @Override
    public void mouseMoved(MouseEvent e) {
        lastMouseScreenX = e.getX(); // ya viene en coordenadas relativas al panel!
        lastMouseScreenY = e.getY();
        mousePosKnown = true;
    }

    @Override
    public void mouseDragged(MouseEvent e) {
        mouseMoved(e);
    }

    public void loadPositionVariables() {
        if (world == null) this.world = gp.world;
        if (!mousePosKnown) return;
        long a = System.nanoTime();
        int logicalX = (int) (lastMouseScreenX / GamePanel.scaleX);
        int logicalY = (int) (lastMouseScreenY / GamePanel.scaleY);

        long b = System.nanoTime();
        int worldX = logicalX + gp.camX;
        int worldY = logicalY + gp.camY;

        tilePos = new Point(Math.floorDiv(worldX, GamePanel.tileSize), Math.floorDiv(worldY, GamePanel.tileSize));
        lastClickTileX = tilePos.x;
        lastClickTileY = tilePos.y;
        long c = System.nanoTime();

        worldPos = new Point(worldX, worldY);
        mouseDirectionX = worldPos.x - (player.worldX + (double) GamePanel.tileSize / 2);
        mouseDirectionY = worldPos.y - (player.worldY + (double) GamePanel.tileSize / 2);
        distance = Math.sqrt(mouseDirectionX * mouseDirectionX + mouseDirectionY * mouseDirectionY);
        long d = System.nanoTime();

        chunk = world.getChunkIn(tilePos.x, tilePos.y);
        long e = System.nanoTime();
        lastClickTileL0 = world.getTile(tilePos.x, tilePos.y, 0);
        lastClickTileL1 = world.getTile(tilePos.x, tilePos.y, 1);


        long f = System.nanoTime();
        long total = f - a;
        if (total > 15_000_000) {
            System.out.println(
                    "b:" + (b-a)/1000000 + "ms " +
                            "c:" + (c-b)/1000000 + "ms " +
                            "d:" + (d-c)/1000000 + "ms " +
                            "e:" + (e-d)/1000000 + "ms " +
                            "f:" + (f-e)/1000000 + "ms "
            );
        }
    }

    public void dropAction() {
        if (keyH.dropPressed) {
            if (!player.onChestInv && !player.inventoryPanel.open) {
                player.dropItem();
            }
        }
    }

    public boolean isDoingAction() {
        if (!player.creative && (!keyH.leftClickPressed || distance > player.useRadius)) {
            breakingTicks = 0;
            breakingProgress = 0;
        }
        return (keyH.rightClickPressed && !keyH.leftClickPressed) || (!keyH.rightClickPressed && keyH.leftClickPressed) || keyH.dropPressed;
    }

    @SuppressWarnings("unchecked")
    public <I extends Item, T extends Tile> void useAction() {
        Item selectedItem = player.hotbarPanel.getItemInHand().getItem();
        if (!keyH.rightClickPressed && useDelayCount > 0) {
            useDelayCount = 0;
            if (selectedItem == player.usingItem.getItem()) player.releaseUsing();
        } else if (keyH.rightClickPressed && selectedItem instanceof UsableItem) {
            if (useDelayCount == 0) player.use();
            else if (selectedItem == player.usingItem.getItem()) {
                player.whileUsing();
            } else {
                player.stopUsing();
            }
        } else
            if (keyH.rightClickPressed && useDelayCount % USE_DELAY == 0) {
                System.out.println("used: " + lastClickTileL0 + " " + lastMouseScreenX + " " + lastMouseScreenY);
                if (lastClickTileL1 == null || lastClickTileL0 == null) return;
                TileBreakOnContext ctx = new TileBreakOnContext(player);
                if (ctx.getItemType() == ItemTypes.SPECIAL) {
                    selectedCorner2 = new Point(lastClickTileX, lastClickTileY);
                    return;
                }
                if (!gp.colChecker.hasLineOfSight(player, lastClickTileX, lastClickTileY) && !player.creative) return;

                if (chunk != null && distance <= player.useRadius) {
                    TilePlaceContext placeContext = new TilePlaceContext(new Point(worldPos.x, worldPos.y), player);
                    InventorySlot slot = player.hotbarPanel.getSelectedSlotInv();
                    if (lastClickTileL1.usable) {
                        lastClickTileL1.use(player, lastClickTileX, lastClickTileY, 1);
                    } else if (lastClickTileL0.usable) {
                        lastClickTileL0.use(player, lastClickTileX, lastClickTileY, 0);
                    } else if (selectedItem instanceof TileItem<?>) {
                        T tile = ((TileItem<T>) selectedItem).tile;
                        if (lastClickTileL1 == Tiles.AIR && lastClickTileL0 != Tiles.AIR && !lastClickTileL0.hasTag(TileTags.REPLACEABLE) && selectedItem.L1Placeable) {
                            if (!CollisionChecker.intersects(player, lastClickTileX * GamePanel.tileSize, lastClickTileY * GamePanel.tileSize)) {
                                player.placeTile(lastClickTileX, lastClickTileY, 1, tile, null, placeContext);
                                if (!player.creative) {
                                    slot.stack.shrink(1);
                                    player.hotbarPanel.dirty = true;
                                }
                            }
                        } else if (lastClickTileL1 == Tiles.AIR && selectedItem.L0Placeable) {
                            player.placeTile(lastClickTileX, lastClickTileY, 0, tile, null, placeContext);
                            if (!player.creative) {
                                slot.stack.shrink(1);
                                player.hotbarPanel.dirty = true;
                            }
                        }
                    }
                    player.hotbarPanel.dirty = true;
                } else {
                    System.out.println("No chunk loaded in this position.");
                }
            }
    }

    public void performSpecialActions() {
        if (keyH.mPressed) {
            try {
                String fileName = JOptionPane.showInputDialog(null, "Insert the desired file name of the selected structure between " + selectedCorner1 + " and " + selectedCorner2 + ": ", "Structure File Name", JOptionPane.QUESTION_MESSAGE);
                StructureCreator.save(StructureCreator.capture(world, selectedCorner1.x, selectedCorner1.y, selectedCorner2.x, selectedCorner2.y, 2), fileName);
            } catch (Exception e) {
                System.err.println("Could NOT save the selected structure: " + e);
            }
            keyH.mPressed = false;
        }
        if (keyH.cPressed) {
            try {
                String fileName = JOptionPane.showInputDialog(null, "Insert the file name of the desired structure to place: ", "Structure File Name", JOptionPane.QUESTION_MESSAGE);
                StructurePiece piece = StructureCreator.load(fileName);
                if (piece != null) piece.place(world, selectedCorner1.x, selectedCorner1.y);
            } catch (Exception e) {
                System.err.println("Could NOT load the selected structure: " + e);
            }
            keyH.cPressed = false;
        }
    }

    public void breakAction() {

        if (lastClickTileX != breakingTileCoordinate.x || lastClickTileY != breakingTileCoordinate.y) {
            breakingTicks = 0;
            breakingProgress = 0;
        }
        if (!keyH.leftClickPressed || distance > player.useRadius) {
            breakingTicks = 0;
            breakingProgress = 0;
            return;
        }
        if (lastClickTileL1 == null || lastClickTileL0 == null) return;
        TileBreakOnContext ctx = new TileBreakOnContext(player);
        if (ctx.getItemType() == ItemTypes.SPECIAL) {
            selectedCorner1 = new Point(lastClickTileX, lastClickTileY);
            return;
        }
        if (!gp.colChecker.hasLineOfSight(player, lastClickTileX, lastClickTileY) && !player.creative) return;

        Tile tile;
        if (lastClickTileL1 != Tiles.AIR && !lastClickTileL1.hasTag(TileTags.FLUID)) {
            tile = lastClickTileL1;
        } else if (lastClickTileL0 != Tiles.AIR) {
            tile = lastClickTileL0;
        } else {
            return;
        }
        if (tile == null) return;
        if (player.creative && breakDelayCount % CREATIVE_BREAK_DELAY == 0) {
            if (lastClickTileL1 != Tiles.AIR) player.breakTile(lastClickTileX, lastClickTileY, 1);
            else if (!lastClickTileL0.hasTag(TileTags.FLUID)) player.breakTile(lastClickTileX, lastClickTileY, 0);
            keyH.leftClickPressed = false;
            return;
        }

        if (!(tile.hasTag(TileTags.FLUID) && !(tile.hasTag(TileTags.UNBREAKABLE)) && lastClickTileL1 == Tiles.AIR)) {
            breakingTicks++;
            // hardness 0 - 30 → ticksPerStep between 1 - 6
            float breakingTime = tile.getBreakingTime();
            if (player.hotbarPanel.getSelectedSlotInv().stack.getItem().type.isTool()) {
                Tool tool = (Tool) player.hotbarPanel.getSelectedSlotInv().stack.getItem();
                if (tool.type == tile.correctTool) breakingTime /= tool.getBreakingBoost();
            }
            float ticksPerStep = Math.max(1, breakingTime / stepsToBreak);
            breakingProgress = Math.min((int)(breakingTicks / ticksPerStep), stepsToBreak);
            breakingTileCoordinate.x = lastClickTileX;
            breakingTileCoordinate.y = lastClickTileY;

            if (breakingProgress == stepsToBreak) {
                if (lastClickTileL1 != Tiles.AIR) {
                    player.breakDropTile(lastClickTileX, lastClickTileY, 1);
                } else if (!lastClickTileL0.hasTag(TileTags.FLUID)) {
                    player.breakDropTile(lastClickTileX, lastClickTileY, 0);
                }
                breakingTicks = 0;
                breakingProgress = 0;
            }
        }
    }

    public void attackAction() {
        if (keyH.leftClickPressed && player.hotbarPanel.canAttack()) {
            int attackRadius = getReachDistance() * GamePanel.tileSize;
            double attackAngle = getReachAngle();

            double cosHalfAngle = Math.cos(attackAngle / 2);
            double cosHalfAngleSq = cosHalfAngle * cosHalfAngle;

            Chunk[] visibleChunks = world.getVisibleChunks().toArray(new Chunk[0]);
            player.hotbarPanel.startCooldown();
            for (Chunk chunk : visibleChunks) {
                List<LivingEntity> entitiesCopy = new ArrayList<>(chunk.eManager.getLivingEntities());
                for (LivingEntity e : entitiesCopy) {

                    double distX = e.worldX - player.worldX;
                    double distY = e.worldY - player.worldY;

                    double distSq = distX * distX + distY * distY;

                    if (distSq > attackRadius * attackRadius) continue;

                    double dot = mouseDirectionX * distX + mouseDirectionY * distY;

                    if (dot * dot >= distSq * cosHalfAngleSq && dot > 0 && (gp.colChecker.hasLineOfSight(player, e) || player.creative)) {
                        e.damageEntity(player, 2);
                    }
                }
            }
            keyH.leftClickPressed = false;
        }
    }

    public void breakAttackAct() {
        if (Items.getItem(player.hotbarPanel.getSelectedSlot().itemName) == null) return; // Protection for possible crash
        if (Items.getItem(player.hotbarPanel.getSelectedSlot().itemName).type == ItemTypes.SWORD) {
            attackAction();
        } else breakAction();
    }
    public double getAngle() {
        return angle;
    }

    public double setAngle() {
        double mouseX = lastMouseScreenX / GamePanel.scaleX;
        double mouseY = lastMouseScreenY / GamePanel.scaleY;

        double worldMouseX = gp.camX + mouseX;
        double worldMouseY = gp.camY + mouseY;

        double centerX = player.worldX + GamePanel.tileSize / 2.0;
        double centerY = player.worldY + GamePanel.tileSize / 2.0;
        double newAngle = Math.atan2(centerY - worldMouseY, worldMouseX - centerX);
        angle = newAngle;
        return newAngle;
    }

    public void draw(int camX, int camY, Graphics2D g2) {
        Point pos = getTilePosOnMouse();
        int screenX = pos.x * GamePanel.tileSize - camX;
        int screenY = pos.y * GamePanel.tileSize - camY;
        if (player.playerAct.breakingProgress > 0) {

            BufferedImage img = GameImages.getBreakingImage(player.playerAct.breakingProgress - 1);
            g2.drawImage(img, screenX, screenY, GamePanel.tileSize, GamePanel.tileSize, null);
        }
        g2.setColor(Color.BLACK);
        g2.drawRect(screenX, screenY, GamePanel.tileSize, GamePanel.tileSize);
    }
    public void drawDebug(Graphics2D g2, int camX, int camY) {
        g2.setColor(Color.RED);
        g2.setStroke(new BasicStroke(2));
        int reachDist = getReachDistance();
        if (reachDist == 0) reachDist = 2;
        double reachAngle = getReachAngle();
        g2.drawArc(player.worldX + (GamePanel.tileSize/2) - reachDist*GamePanel.tileSize - camX, player.worldY + (GamePanel.tileSize/2) - reachDist*GamePanel.tileSize - camY, reachDist*2*GamePanel.tileSize, reachDist*2*GamePanel.tileSize, (int) Math.toDegrees(setAngle() - reachAngle/2), (int) Math.toDegrees(reachAngle));
        g2.drawLine(GamePanel.screenWidth/2, GamePanel.screenHeight /2, player.worldX + (GamePanel.tileSize/2) - camX + (int) (reachDist*GamePanel.tileSize* Math.cos((getAngle() + reachAngle/2))), player.worldY + (GamePanel.tileSize/2) - camY - (int) (reachDist*GamePanel.tileSize* Math.sin((getAngle() + reachAngle/2))));
        g2.drawLine(GamePanel.screenWidth/2, GamePanel.screenHeight /2, player.worldX + (GamePanel.tileSize/2) - camX + (int) (reachDist*GamePanel.tileSize* Math.cos((getAngle() - reachAngle/2))), player.worldY + (GamePanel.tileSize/2) - camY - (int) (reachDist*GamePanel.tileSize* Math.sin((getAngle() - reachAngle/2))));
    }

    public <I extends Item> double getReachAngle() {
        I item = Items.getItem(player.hotbarPanel.getSelectedSlot().itemName);
        if (item.type == null) {
            return 0;
        }
        if (item.type.isWeapon()) {
            Weapon weapon = (Weapon) item;
            return Math.toRadians(weapon.reachAngle);
        }
        return 0;
    }
    public <I extends Item> int getReachDistance() {
        I item = Items.getItem(player.hotbarPanel.getSelectedSlot().itemName);
        if (item.type == null) {
            return 0;
        }
        if (item.type.isWeapon()) {
            Weapon weapon = (Weapon) item;
            return weapon.reachDistance;
        }
        return 0;
    }

    public Point getTilePosOnMouse() {
        return tilePos != null ? tilePos : new Point(0, 0);
    }
    public Point getWorldPosOnMouse() {
        return worldPos != null ? worldPos : new Point(0, 0);
    }

    public void update() {
        //long a = System.nanoTime();
        performSpecialActions();
        //long b = System.nanoTime();
        loadPositionVariables();
        //long c = System.nanoTime();
        useAction();
        //long d = System.nanoTime();
        breakAttackAct();
        //long e = System.nanoTime();
        dropAction();
        //long f = System.nanoTime();

        if (keyH.leftClickPressed) breakDelayCount++;
        else breakDelayCount = 0;
        if (keyH.rightClickPressed) useDelayCount++;
        else useDelayCount = 0;

        /*long total = f - a;
        if (total > 15_000_000) {
            System.out.println(
                    "special:" + (b-a)/1000000 + "ms " +
                            "loadPos:" + (c-b)/1000000 + "ms " +
                            "use:" + (d-c)/1000000 + "ms " +
                            "breakAttack:" + (e-d)/1000000 + "ms " +
                            "drop:" + (f-e)/1000000 + "ms"
            );
        }*/
    }

}