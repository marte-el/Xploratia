package entity.player;

import HUD.*;
import HUD.crafting.CraftingPanel;
import HUD.crafting.CraftingResource;
import entity.Direction;
import entity.LivingEntity;
import entity.player.actions.PlayerActions;
import entity.player.actions.TileBreakOnContext;
import items.ArmorType;
import main.Main;
import tiles.Tiles;
import util.*;
import main.GamePanel;
import main.KeyHandler;
import tiles.Tile;
import tiles.TilePlaceContext;
import tiles.states.TileStateContext;
import world.WLDType;
import world.World;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class Player extends LivingEntity {
    public final int useRadius;
    public int screenX;
    public int screenY;
    public PlayerActions playerAct;
    public boolean creative = false;
    public final int mobCap = 15;
    public int mobCount;
    public boolean onChestInv = false;
    public ContainerInventory chestInv = null;
    public static BufferedImage up1O, up2O, down1O, down2O, left1O, left2O, right1O, right2O;
    public World world;
    public KeyHandler keyH;
    public HotbarPanel hotbarPanel;
    public Inventory inventory;
    public HealthPanel healthPanel;
    public InventoryPanel inventoryPanel;
    public CraftingPanel craftingPanel;
    public SpawnPointsPanel spawnPointsPanel;
    public BossBarManager bossBarManager;
    public boolean dead = false;
    public List<SpawnPoint> spawnPoints = new ArrayList<>();
    public int healingCooldown = 420; // 7 s
    public int timeSinceLastDamage = 100;

    public Player(World world) {
        super(world, "Borpanzz");
        this.hasToSave = true;
        this.world = world;
        this.keyH = new KeyHandler();
        this.colHitbox = new Hitbox();
        this.playerAct = new PlayerActions(Main.gamePanel, this);
        this.knockbackCapacity = 8;
        this.inventory = new Inventory(this);
        this.inventoryPanel = new InventoryPanel(this);
        this.bossBarManager = new BossBarManager();
        this.craftingPanel = new CraftingPanel(this);
        this.spawnPointsPanel = new SpawnPointsPanel(this);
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
        createModel();

    }

    public void dropItem() {
        Direction direction = this.direction;
        ItemStack stack = getItemOnHand();
        Point playerPos = getTilePos();
        switch (direction) {
            case UP -> world.spawnItem(playerPos.x, playerPos.y, 0, -5, stack.copy());
            case LEFT -> world.spawnItem(playerPos.x, playerPos.y, -5, 0, stack.copy());
            case DOWN -> world.spawnItem(playerPos.x, playerPos.y, 0, 5, stack.copy());
            case RIGHT -> world.spawnItem(playerPos.x, playerPos.y, 5, 0, stack.copy());
        }
        stack.setEmpty();
    }

    public static void loadImages() {
        up1O = setup("player/rodrigo_up_1.png");
        up2O = setup("player/rodrigo_up_2.png");
        down1O = setup("player/rodrigo_down_1.png");
        down2O = setup("player/rodrigo_down_2.png");
        left1O = setup("player/rodrigo_side_1.png");
        left2O = setup("player/rodrigo_side_2.png");
        right1O = mirrorLRSetup("player/rodrigo_side_1.png");
        right2O = mirrorLRSetup("player/rodrigo_side_2.png");
    }

    public void setDefaultValues() {
        worldX = GamePanel.tileSize * 2;
        worldY = GamePanel.tileSize * 2;
        defaultSpeed = 10;
        maxHealth = 10;
        health = 10;
        direction = Direction.DOWN;
    }

    public void respawn() {
        health = maxHealth;
        dead = false;
    }

    public void saveP(DataOutputStream dos) throws IOException {
        dos.writeUTF(name);
        dos.writeInt(worldX);
        dos.writeInt(worldY);
        dos.writeDouble(health);
        dos.writeInt(maxHealth);
        inventory.save(dos);
        dos.writeInt(spawnPoints.size());
        for (SpawnPoint sp : spawnPoints) {
            sp.save(dos);
        }
        dos.writeUTF(world.getType().name);

    }
    public void loadP(DataInputStream dis) throws IOException {
        name = dis.readUTF();
        worldX = dis.readInt();
        worldY = dis.readInt();
        health = dis.readDouble();
        maxHealth = dis.readInt();
        health = 10;
        maxHealth = 10;
        inventory.load(dis);
        int spawnPointsSize = dis.readInt();
        spawnPoints = new ArrayList<>();
        for (int i = 0; i < spawnPointsSize; i++) {
            spawnPoints.add(new SpawnPoint(0,0, this, ""));
            spawnPoints.get(i).load(dis);
        }
        createModel();
    }

    @Override
    public void kill() {
        dead = true;
        int tx = Math.floorDiv(worldX, GamePanel.tileSize);
        int ty = Math.floorDiv(worldY, GamePanel.tileSize);
        Tiles.GRAVE.place(this, tx, ty, 1, null, null, null);
        inventory.empty();

        inventory.rebindSlots();
        spawnPointsPanel.open();
        createModel();
    }

    public void createModel() {
        up1 = generateModel(EntityModelType.UP_1, up1O);
        up2 = generateModel(EntityModelType.UP_2, up2O);
        down1 = generateModel(EntityModelType.DOWN_1, down1O);
        down2 = generateModel(EntityModelType.DOWN_2, down2O);
        left1 = generateModel(EntityModelType.LEFT_1, left1O);
        left2 = generateModel(EntityModelType.LEFT_2, left2O);
        right1 = generateModel(EntityModelType.RIGHT_1, right1O);
        right2 = generateModel(EntityModelType.RIGHT_2, right2O);
    }

    private BufferedImage copyImage(BufferedImage src) {
        BufferedImage copy = new BufferedImage(src.getWidth(), src.getHeight(), BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = copy.createGraphics();
        g2.drawImage(src, 0, 0, null);
        g2.dispose();
        return copy;
    }

    private BufferedImage generateModel(EntityModelType modelType, BufferedImage image) {
        BufferedImage result = copyImage(image);
        Graphics2D g2 = result.createGraphics();
        ArmorModel helmetModel;
        ArmorModel chestPlateModel;
        ArmorModel legsModel;
        ArmorCombination combination = inventory.getArmorCombination();
        if (combination.hasHelmet()) {
            helmetModel = ArmorModels.models.stream().filter(m -> m.modelType.isCompatibleWith(modelType) && m.armorType == ArmorType.HELMET).findFirst().orElse(null);
            if (helmetModel != null) g2.drawImage(helmetModel.img, 0, 0, null);
        }
        if (combination.hasChestplate()) {
            chestPlateModel = ArmorModels.models.stream().filter(m -> m.modelType.isCompatibleWith(modelType) && m.armorType == ArmorType.CHESTPLATE).findFirst().orElse(null);
            if (chestPlateModel != null) g2.drawImage(chestPlateModel.img, 0, 0, null);
        }
        if (combination.hasLegs()) {
            legsModel = ArmorModels.models.stream().filter(m -> m.modelType.isCompatibleWith(modelType) && m.armorType == ArmorType.LEGS).findFirst().orElse(null);
            if (legsModel != null) g2.drawImage(legsModel.img, 0, 0, null);
        }
        return result;
    }

    @Override
    public void update() {
        long t1 = System.nanoTime();
        super.update();

        long t2 = System.nanoTime();
        if (creative) health = maxHealth;

        if (knockbackReceived > 0) {
            world.getGp().colChecker.knockbackEntWithCol(this, dxHit, dyHit, knockbackReceived);
            knockbackReceived--;
        }

        collisionXOn = false;
        collisionYOn = false;
        if (keyH.walkForward) {
            direction = Direction.UP;
        }
        if (keyH.walkBackward) {
            direction = Direction.DOWN;
        }
        if (keyH.walkRight) {
            direction = Direction.RIGHT;
        }
        if (keyH.walkLeft) {
            direction = Direction.LEFT;
        }


        keyH.horizontalOppositePressed = keyH.walkLeft && keyH.walkRight;
        keyH.verticalOppositePressed = keyH.walkForward && keyH.walkBackward;

        if ((isOnWater() || isOnCobweb()) && !creative) {
            normalSpeed = (int) ((double) defaultSpeed * 0.4);
        } else normalSpeed = defaultSpeed;
        if ((keyH.walkLeft && (keyH.walkForward || keyH.walkBackward)) || (keyH.walkRight && (keyH.walkForward || keyH.walkBackward))) {
            keyH.diagonalPressed = true;
            this.speed = getDiagonalSpeed();
        } else {
            keyH.diagonalPressed = false;
            this.speed = normalSpeed;
        }

        long t3 = System.nanoTime();
        if ((!collisionXOn && !collisionYOn) && ((keyH.walkForward || keyH.walkBackward || keyH.walkLeft || keyH.walkRight) && (!keyH.horizontalOppositePressed && !keyH.verticalOppositePressed))) {
            spriteCounter++;
            if (spriteCounter >= 12) {
                if (spriteNum == 1) {
                    spriteNum = 2;
                } else {
                    spriteNum = 1;
                }
                spriteCounter = 0;
            }
        } else if ((!collisionXOn && !collisionYOn) && keyH.horizontalOppositePressed && (keyH.walkForward || keyH.walkBackward)) {
            spriteCounter++;
            if (keyH.walkForward) {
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
        } else if ((!collisionXOn && !collisionYOn) && keyH.verticalOppositePressed && (keyH.walkLeft || keyH.walkRight)) {
            spriteCounter++;
            if (keyH.walkLeft) {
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

        long t4 = System.nanoTime();
        if (!damaging) this.actualImage = getActualImageByState();

        long t5 = System.nanoTime();
        if (!dead) world.getGp().colChecker.moveWithCollision(this);

        //----------Counters-------------------------

        long t6 = System.nanoTime();
        timeSinceLastDamage++;

        if (health >= maxHealth || damageInd != 0) {
            healingCooldown = 420;
        }
        else if (healingCooldown > 0) healingCooldown--;
        else if (health < maxHealth) {
            health += 0.02;
        }
        health = Math.min(health, maxHealth);
        //-------------------------------------------

        long t7 = System.nanoTime();

        if (keyH.inventoryToggle) {
            if (onChestInv) {
                chestInv.close();
                chestInv = null;
            }
            else inventoryPanel.toggleOpen();

            keyH.inventoryToggle = false;
        }

        //------------Player actions-----------------

        long t8 = System.nanoTime();
        if (inventoryPanel.open || onChestInv) return;
        playerAct.update();

        long tf = System.nanoTime() - t1;
        long f = System.nanoTime();
        if (tf > 20000000) {
            long tf0 = (t2-t1);
            System.out.println("t0: " + tf0 + "(" + tf0*100/tf + " %)");

            long tf2 = (t3-t2);
            System.out.println("t2: " + tf2 + "(" + tf2*100/tf + " %)");
            long tf3 = (t4-t3);
            System.out.println("t3: " + tf3 + "(" + tf3*100/tf + " %)");
            long tf4 = (t5-t4);
            System.out.println("t4: " + tf4 + "(" + tf4*100/tf + " %)");
            long tf5 = (t6-t5);
            System.out.println("t5: " + tf5 + "(" + tf5*100/tf + " %)");
            long tf6 = (t7-t6);
            System.out.println("t6: " + tf6 + "(" + tf6*100/tf + " %)");
            long tf7 = (t8-t7);
            System.out.println("t7: " + tf7 + "(" + tf7*100/tf + " %)");
            long tf8 = (f-t8);
            System.out.println("t8: " + tf8 + "(" + tf8*100/tf + " %)");

            System.out.println("Time: " + tf);
        }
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
        screenX = GamePanel.screenWidth /2 - (GamePanel.tileSize / 2);
        screenY = GamePanel.screenHeight /2 - (GamePanel.tileSize / 2);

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

    @Override
    public World getWorld() {
        return world;
    }

    @Override
    public ItemStack getItemOnHand() {
        return hotbarPanel.getItemInHand();
    }

    @Override
    public ItemStack getProjectileForBow() {
        return inventory.getProjectileForBow();
    }

    @Override
    public double getFacingAngle() {
        return -playerAct.setAngle();
    }
}