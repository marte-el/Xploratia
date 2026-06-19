package entity.player;

import HUD.*;
import HUD.crafting.CraftingPanel;
import HUD.crafting.CraftingResource;
import entity.Direction;
import entity.Entity;
import entity.player.actions.PlayerActions;
import entity.player.actions.TileBreakOnContext;
import util.Hitbox;
import main.GamePanel;
import main.KeyHandler;
import tiles.Tile;
import tiles.TilePlaceContext;
import tiles.states.TileStateContext;
import world.World;

import java.awt.*;
import java.awt.image.BufferedImage;

public class Player extends Entity {
    public final int useRadius;
    public final int screenX;
    public final int screenY;
    public PlayerActions playerAct;
    public boolean creative = true;
    public final int mobCap = 15;
    public int mobCount;
    public boolean swordAttacking;
    public int swordAttackCounting = 0;
    public boolean onChestInv = false;
    public ContainerInventory chestInv = null;
    public World world;
    public KeyHandler keyH;
    public HotbarPanel hotbarPanel;
    public Inventory inventory;
    public HealthPanel healthPanel;
    public InventoryPanel inventoryPanel;
    public CraftingPanel craftingPanel;

    public Player(World world) {
        super(world, "Borpanzz");
        this.world = world;
        this.keyH = new KeyHandler();
        this.colHitbox = new Hitbox();
        this.playerAct = new PlayerActions(world.getGp(), this);
        this.knockbackCapacity = 8;
        this.inventory = new Inventory(this);
        this.inventoryPanel = new InventoryPanel(this);
        this.craftingPanel = new CraftingPanel(this);
        this.hotbarPanel = new HotbarPanel(this);
        this.healthPanel = new HealthPanel(this);
        colHitbox.setDefaultColHitbox();
        hitHitbox.setDefaultHitHitbox();
        screenX = GamePanel.screenWidth /2 - (GamePanel.tileSize / 2);
        screenY = GamePanel.screenHeight /2 - (GamePanel.tileSize / 2);
        useRadius = 10 * GamePanel.tileSize;
        maxAttack = 30;
        maxHit = 50;
        setDefaultValues();
        this.actualImage = getActualImageByState();
        loadImages();


    }

    @Override
    public void loadImages() {
        up1 = setup("player/rodrigo_up_1.png");
        up2 = setup("player/rodrigo_up_2.png");
        down1 = setup("player/rodrigo_down_1.png");
        down2 = setup("player/rodrigo_down_2.png");
        left1 = setup("player/rodrigo_side_1.png");
        left2 = setup("player/rodrigo_side_2.png");
        right1 = mirrorLRSetup("player/rodrigo_side_1.png");
        right2 = mirrorLRSetup("player/rodrigo_side_2.png");
    }

    public void setDefaultValues() {
        worldX = GamePanel.tileSize * 2;
        worldY = GamePanel.tileSize * 2;
        normalSpeed = 10;
        maxHealth = 6;
        health = 6;
        direction = Direction.DOWN;
    }

    @Override
    public void update() {
        if (creative) health = 6;

        if (knockbackReceived > 0) {
            world.getGp().colChecker.knockbackEntWithCol(this, dxHit, dyHit, knockbackReceived);
            knockbackReceived--;
        }

        collisionXOn = false;
        collisionYOn = false;
        if (keyH.upPressed) {
            direction = Direction.UP;
        }
        if (keyH.downPressed) {
            direction = Direction.DOWN;
        }
        if (keyH.rightPressed) {
            direction = Direction.RIGHT;
        }
        if (keyH.leftPressed) {
            direction = Direction.LEFT;
        }


        keyH.horizontalOppositePressed = keyH.leftPressed && keyH.rightPressed;
        keyH.verticalOppositePressed = keyH.upPressed && keyH.downPressed;

        if ((keyH.leftPressed && (keyH.upPressed || keyH.downPressed)) || (keyH.rightPressed && (keyH.upPressed || keyH.downPressed))) {
            keyH.diagonalPressed = true;
            this.speed = getDiagonalSpeed();
        } else {
            keyH.diagonalPressed = false;
            this.speed = normalSpeed;
        }
        if ((!collisionXOn && !collisionYOn) && ((keyH.upPressed || keyH.downPressed || keyH.leftPressed || keyH.rightPressed) && (!keyH.horizontalOppositePressed && !keyH.verticalOppositePressed))) {
            spriteCounter++;
            if (spriteCounter >= 12) {
                if (spriteNum == 1) {
                    spriteNum = 2;
                } else {
                    spriteNum = 1;
                }
                spriteCounter = 0;
            }
        } else if ((!collisionXOn && !collisionYOn) && keyH.horizontalOppositePressed && (keyH.upPressed || keyH.downPressed)) {
            spriteCounter++;
            if (keyH.upPressed) {
                direction = Direction.UP;
            } else {
                direction = Direction.DOWN;
            }
            if (spriteCounter >= 12) {
                if (spriteNum == 1) {
                    spriteNum = 2;
                } else {
                    spriteNum = 1;
                }
                spriteCounter = 0;
            }
        } else if ((!collisionXOn && !collisionYOn) && keyH.verticalOppositePressed && (keyH.leftPressed || keyH.rightPressed)) {
            spriteCounter++;
            if (keyH.leftPressed) {
                direction = Direction.LEFT;
            } else {
                direction = Direction.RIGHT;
            }
            if (spriteCounter >= 12) {
                if (spriteNum == 1) {
                    spriteNum = 2;
                } else {
                    spriteNum = 1;
                }
                spriteCounter = 0;
            } else {
                spriteNum = 1;
            }

        }

        if (!damaging) this.actualImage = getActualImageByState();

        world.getGp().colChecker.moveWithCollision(this);
        if (health == 0) {
            worldX = 0;
            worldY = 0;
            health = maxHealth;
        }
        //----------Counters-------------------------
        hitCounter++;
        attackCounter++;
        if (damageInd > 30) {
            damaging = false;
            damageInd = 0;
        }
        if (damaging) {
            damageInd++;
        }
        if (swordAttacking) swordAttackCounting++;
        if (swordAttackCounting >= 30) {
            swordAttackCounting = 0;
            swordAttacking = false;
        }
        //-------------------------------------------


        if (keyH.ePressed) {
            if (onChestInv) {
                chestInv.close();
                chestInv = null;
            }
            else inventoryPanel.toggleOpen();

            keyH.ePressed = false;
        }

        //------------Player actions-----------------
        if (inventoryPanel.open || onChestInv) return;
        playerAct.performSpecialActions();
        if (playerAct.isDoingAction()) {
            playerAct.loadPositionVariables();
            playerAct.useAction();
            playerAct.breakAttackAct();
        }

    }

    public int distanceToSq(int tileX, int tileY) {
        int dx = (int) Math.abs(tileX-Math.floor((double) this.worldX /GamePanel.tileSize));
        int dy = (int) Math.abs(tileY-Math.floor((double) this.worldY /GamePanel.tileSize));
        return dx*dx + dy*dy;
    }

    public void give(ItemStack itemStack) {
        inventory.addItemStack(itemStack);
        inventoryPanel.update();
        hotbarPanel.dirty = true;
    }

    public void removeCraftRes(CraftingResource resource) {
        inventory.removeCraftingResource(resource);
        inventoryPanel.update();
        hotbarPanel.dirty = true;
    }


    @Override
    public void draw(Graphics2D g2, int camX, int camY) {
        BufferedImage image = getActualImageByState();

        if (damaging && (damageInd <= 10 || damageInd > 20)) {
            image = damageRecolor(image);
        }

        g2.drawImage(image, screenX, screenY, null);
    }

    public <T extends Tile> void placeTile(int tileX, int tileY, int layer, T tile, TileStateContext stateContext, TilePlaceContext placeContext) {
        tile.place(this, tileX, tileY, layer, stateContext, placeContext, null);
        world.updateNeighbors(tileX, tileY, layer);
    }

    @Override
    public BufferedImage getActualImageByState() {
        BufferedImage image = null;
        switch (direction) {
            case UP: {
                if (spriteNum == 1) image = up1;
                else image = up2;
                break;
            }
            case DOWN: {
                if (spriteNum == 1) image = down1;
                else image = down2;
                break;
            }
            case LEFT: {
                if (spriteNum == 1) image = left1;
                else image = left2;
                break;
            }
            case RIGHT: {
                if (spriteNum == 1) image = right1;
                else image = right2;
                break;
            }
        }
        return image;
    }

    public void breakTile(int tileX, int tileY, int layer) {
        world.getTile(tileX, tileY, layer).breakT(this, tileX, tileY, layer);
        world.updateTile(tileX, tileY, layer);
        world.updateNeighbors(tileX, tileY, layer);
    }
    public void breakDropTile(int tileX, int tileY, int layer) {
        world.getTile(tileX, tileY, layer).breakDropT(this, tileX, tileY, layer, new TileBreakOnContext(this));
        world.updateTile(tileX, tileY, layer);
        world.updateNeighbors(tileX, tileY, layer);
    }

    public World getWorld() {
        return world;
    }
}
