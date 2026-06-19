package entity.player.actions;

import HUD.InventorySlot;
import entity.Entity;
import entity.player.Player;
import items.*;
import main.CollisionChecker;
import main.GamePanel;
import main.KeyHandler;
import main.Registry;
import tiles.TileTags;
import tiles.Tiles;
import tiles.TilePlaceContext;
import util.GameImages;
import world.Chunk;
import tiles.Tile;
import world.World;
import world.wldgen.stucture.StructureCreator;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

public class PlayerActions {

    GamePanel gp;
    KeyHandler keyH;
    World world;
    Player player;

    int worldClickX;
    int worldClickY;
    Point click;
    Point livePos;
    double mouseDirectionX, mouseDirectionY;
    double distance;
    public int lastClickTileX;
    public int lastClickTileY;
    Chunk chunk;
    Tile lastClickTileL0, lastClickTileL1;
    public int breakingProgress = 0;
    static final int stepsToBreak = 5;
    int breakingTicks = 0;
    Point breakingTileCoordinate = new Point();
    Point selectedCorner1, selectedCorner2 = new Point(0, 0);

    public PlayerActions(GamePanel gp, Player player) {
        this.gp = gp;
        this.keyH = player.keyH;
        this.world = gp.world;
        this.player = player;

    }

    public void loadPositionVariables() {
        click = keyH.lastClickPosition;
        livePos = MouseInfo.getPointerInfo().getLocation();

        worldClickX = gp.camX + click.x;
        worldClickY = gp.camY + click.y;

        mouseDirectionX = worldClickX - (player.worldX + (double) GamePanel.tileSize /2);
        mouseDirectionY = worldClickY - (player.worldY + (double) GamePanel.tileSize /2);
        distance = Math.sqrt(mouseDirectionX * mouseDirectionX + mouseDirectionY * mouseDirectionY);

        lastClickTileX = Math.floorDiv(worldClickX, GamePanel.tileSize);
        lastClickTileY = Math.floorDiv(worldClickY, GamePanel.tileSize);

        chunk = world.getChunkIn(lastClickTileX, lastClickTileY);

        lastClickTileL0 = world.getTile(lastClickTileX, lastClickTileY, 0);
        lastClickTileL1 = world.getTile(lastClickTileX, lastClickTileY, 1);


    }

    public boolean isDoingAction() {
        if (!player.creative && (!keyH.leftClickPressed || distance > player.useRadius)) {
            breakingTicks = 0;
            breakingProgress = 0;
        }
        if ((keyH.rightClickPressed && !keyH.leftClickPressed) || (!keyH.rightClickPressed && keyH.leftClickPressed)) return true;
        else {
            keyH.rightClickPressed = false;
            keyH.leftClickPressed = false;
            return false;
        }
    }
    @SuppressWarnings("unchecked")
    public <I extends Item, T extends Tile> void useAction() {
        if (keyH.rightClickPressed) {
            TileBreakOnContext ctx = new TileBreakOnContext(player);
            if (ctx.getItemType() == ItemTypes.SPECIAL) {
                selectedCorner2 = new Point(lastClickTileX, lastClickTileY);
                return;
            }

            if (chunk != null && distance <= player.useRadius) {
                I selectedItem = Registry.getItem(player.hotbarPanel.getSelectedItemStackInv().itemName);
                System.out.println("yes");
                TilePlaceContext placeContext = new TilePlaceContext(new Point(worldClickX, worldClickY), player);
                InventorySlot slot = player.hotbarPanel.getSelectedSlotInv();
                if (lastClickTileL1.usable) {
                    System.out.println("enter");
                    lastClickTileL1.use(world, lastClickTileX, lastClickTileY, 1);
                } else if (lastClickTileL0.usable) {
                    lastClickTileL0.use(world, lastClickTileX, lastClickTileY, 0);
                } else if (selectedItem instanceof TileItem<?>) {
                    T tile = ((TileItem<T>) selectedItem).tile;
                    if (lastClickTileL1 == Tiles.AIR && lastClickTileL0 != Tiles.AIR && !lastClickTileL0.hasTag(TileTags.REPLACEABLE) && selectedItem.L1Placeable) {
                        if (!CollisionChecker.intersects(player, lastClickTileX * GamePanel.tileSize, lastClickTileY * GamePanel.tileSize)) {
                            player.placeTile(lastClickTileX, lastClickTileY, 1, tile, null, placeContext);
                            if (!player.creative) {
                                slot.stack.amount--;
                                if (slot.stack.amount == 0)
                                    slot.stack.itemName = Items.nullIt;
                                player.hotbarPanel.dirty = true;
                            }
                        }
                    } else if (lastClickTileL1 == Tiles.AIR && selectedItem.L0Placeable) {
                        player.placeTile(lastClickTileX, lastClickTileY, 0, tile, null, placeContext);
                        if (!player.creative) {
                            slot.stack.amount--;
                            if (slot.stack.amount == 0)
                                slot.stack.itemName = Items.nullIt;

                            player.hotbarPanel.dirty = true;
                        }
                    }
                }
                player.hotbarPanel.dirty = true;
            } else {
                System.out.println("No chunk loaded in this position.");
            }

            player.keyH.rightClickPressed = false;
        }
    }

    public void performSpecialActions() {
        if (keyH.mPressed) {
            try {
                String fileName = JOptionPane.showInputDialog(null, "Insert the desired file name of the selected structure between " + selectedCorner1 + " and " + selectedCorner2 + ": ", "Structure File Name", JOptionPane.QUESTION_MESSAGE);
                StructureCreator.save(StructureCreator.capture(world, selectedCorner1.x, selectedCorner1.y, selectedCorner2.x, selectedCorner2.y, 2), fileName);
            } catch (Exception e) {
                System.err.println("Could NOT save the selected structure: " + e);
                e.printStackTrace();
            }
            keyH.mPressed = false;
        }
        if (keyH.cPressed) {
            try {
                String fileName = JOptionPane.showInputDialog(null, "Insert the file name of the desired structure to place: ", "Structure File Name", JOptionPane.QUESTION_MESSAGE);
                StructureCreator.load(fileName).place(world, selectedCorner1.x, selectedCorner1.y);
            } catch (Exception e) {
                System.err.println("Could NOT load the selected structure: " + e);
                e.printStackTrace();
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
        TileBreakOnContext ctx = new TileBreakOnContext(player);
        if (ctx.getItemType() == ItemTypes.SPECIAL) {
            selectedCorner1 = new Point(lastClickTileX, lastClickTileY);
            return;
        }

        Tile tile;
        if (lastClickTileL1 != Tiles.AIR && !lastClickTileL1.hasTag(TileTags.FLUID)) {
            tile = lastClickTileL1;
        } else if (lastClickTileL0 != Tiles.AIR) {
            tile = lastClickTileL0;
        } else {
            return;
        }
        if (tile == null) return;
        if (player.creative) {
            if (lastClickTileL1 != Tiles.AIR) player.breakTile(lastClickTileX, lastClickTileY, 1);
            else if (!lastClickTileL0.hasTag(TileTags.FLUID)) player.breakTile(lastClickTileX, lastClickTileY, 0);
            keyH.leftClickPressed = false;
            return;
        }

        if (!(lastClickTileL0.hasTag(TileTags.FLUID) && lastClickTileL1 == Tiles.AIR)) {
            breakingTicks++;
            // hardness 0 - 30 → ticksPerStep between 1 - 6
            float breakingTime = tile.getBreakingTime();
            if (player.hotbarPanel.getSelectedSlotInv().stack.item.type.isTool()) {
                Tool tool = (Tool) player.hotbarPanel.getSelectedSlotInv().stack.item;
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
                player.keyH.leftClickPressed = false;
            }
        }
    }

    public void attackAction() {
        if (keyH.leftClickPressed && !player.swordAttacking) {
            int attackRadius = (int)2.5* GamePanel.tileSize;
            double attackAngle = getReachAngle();

            double cosHalfAngle = Math.cos(attackAngle / 2);
            double cosHalfAngleSq = cosHalfAngle * cosHalfAngle;

            Chunk[] visibleChunks = world.getVisibleChunks().toArray(new Chunk[0]);
            player.swordAttacking = true;
            for (Chunk chunk : visibleChunks) {
                List<Entity> entitiesCopy = new ArrayList<>(chunk.eManager.entities);
                for (Entity e : entitiesCopy) {

                    double distX = e.worldX - player.worldX;
                    double distY = e.worldY - player.worldY;

                    double distSq = distX * distX + distY * distY;

                    if (distSq > attackRadius * attackRadius) continue;

                    double dot = mouseDirectionX * distX + mouseDirectionY * distY;

                    if (dot * dot >= distSq * cosHalfAngleSq && dot > 0 && gp.colChecker.hasLineOfSight(player, e)) {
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
        double worldClickX = gp.camX + MouseInfo.getPointerInfo().getLocation().x - gp.getLocationOnScreen().x;
        double worldClickY = gp.camY + MouseInfo.getPointerInfo().getLocation().y - gp.getLocationOnScreen().y;

        mouseDirectionX = worldClickX - (player.worldX + (double) GamePanel.tileSize /2);
        mouseDirectionY = worldClickY - (player.worldY + (double) GamePanel.tileSize /2);

        double angle = Math.atan(Math.abs(mouseDirectionY/mouseDirectionX));
        int cos = (int) Math.signum(mouseDirectionX);
        int sin = (int) Math.signum(-mouseDirectionY);
        if (cos == 1) {
            if (sin == 1) {
                return angle;
            } else if (sin == -1) {
                return -angle;
            } else return 0;
        } else if (cos == -1) {
            if (sin == 1) {
                return Math.toRadians(180) - angle;
            } else if (sin == -1) {
                return Math.toRadians(180) + angle;
            } else return Math.toRadians(180);
        } else {
            if (sin == 1) {
                return Math.toRadians(90);
            } else if (sin == -1) {
                return Math.toRadians(270);
            } else return 0;
        }

    }

    public void draw(int camX, int camY, Graphics2D g2) {
        if (player.playerAct.breakingProgress > 0) {
            int screenX = player.playerAct.lastClickTileX * GamePanel.tileSize - camX;
            int screenY = player.playerAct.lastClickTileY * GamePanel.tileSize - camY;

            BufferedImage img = GameImages.getBreakingImage(player.playerAct.breakingProgress - 1);
            g2.drawImage(img, screenX, screenY, GamePanel.tileSize, GamePanel.tileSize, null);
        }
    }

    public <I extends Item> double getReachAngle() {
        I item = Items.getItem(player.hotbarPanel.getSelectedSlot().itemName);
        if (item.type == null) {
            System.out.println(item.name);
            return 0;
        }
        if (item.type.isWeapon()) {
            Weapon weapon = (Weapon) item;
            return Math.toRadians(weapon.reachAngle);
        }
        return 0;
    }
}