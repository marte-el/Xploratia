package tiles.tile_entities;

import entity.EntityType;
import main.GamePanel;
import tiles.Tiles;
import tiles.tags.TileTags;
import util.Hitbox;
import world.World;

import javax.swing.*;
import java.awt.*;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

public class LimitedSpawnerTileEntity extends TileEntity {

    public int cooldown = 0;
    public int spawned = 0;
    public int maxSpawn;
    public static final int cooldownInTicks = 120; //5s
    public static final int activationRadius = 8;
    public boolean activated = false;
    public EntityType mob;
    public Hitbox spawnArea = new Hitbox();
    public int spawnAreaRadius;
    public boolean toRemove = false;

    public LimitedSpawnerTileEntity(int posX, int posY, int layer, EntityType entityType, World world) {
        super(posX, posY, layer, world);
        String mobName = JOptionPane.showInputDialog(null, "Insert the name of the mob to spawn: ", "Spawner", JOptionPane.QUESTION_MESSAGE);
        String radStr = JOptionPane.showInputDialog(null, "Insert the radius of the spawner: ", "Spawner", JOptionPane.QUESTION_MESSAGE);
        String maxSpawnStr = JOptionPane.showInputDialog(null, "Insert the max spawn of the spawner: ", "Spawner", JOptionPane.QUESTION_MESSAGE);
        if (radStr == null || maxSpawnStr == null || mobName == null) {
            world.removeTile(posX, posY, layer);
            toRemove = true;
        } else {
            int radius = Integer.parseInt(radStr);
            int maxSpawn = Integer.parseInt(maxSpawnStr);
            if (entityType == null) this.mob = EntityType.getEntityType(mobName);
            else this.mob = entityType;
            this.maxSpawn = maxSpawn;
            if (radius == -1) {
                spawnArea.setRelativePos(-4 * GamePanel.tileSize, -4 * GamePanel.tileSize);
                spawnArea.setSize(8 * GamePanel.tileSize, 8 * GamePanel.tileSize);
            } else {
                spawnArea.setRelativePos(-radius * GamePanel.tileSize, -radius * GamePanel.tileSize);
                spawnArea.setSize(radius * 2 * GamePanel.tileSize, radius * 2 * GamePanel.tileSize);
            }
            this.spawnAreaRadius = radius;
        }

    }

    public LimitedSpawnerTileEntity(int posX, int posY, int layer, int maxSpawn, EntityType entityType, World world, int radius, int spawned) {
        super(posX, posY, layer, world);
        this.maxSpawn = maxSpawn;
        this.spawned = spawned;
        this.mob = entityType;
        if (radius == -1) {
            spawnArea.setRelativePos(-4 * GamePanel.tileSize, -4 * GamePanel.tileSize);
            spawnArea.setSize(8 * GamePanel.tileSize, 8 * GamePanel.tileSize);
        } else {
            spawnArea.setRelativePos(-radius * GamePanel.tileSize, -radius * GamePanel.tileSize);
            spawnArea.setSize(radius*2 * GamePanel.tileSize, radius*2 * GamePanel.tileSize);
        }
        this.spawnAreaRadius = radius;

    }



    public Point getRandomSpawnPos() {
        return spawnArea.getWorldValueThatContains();
    }

    public void spawnEntityPack() {
        int num = (int) Math.floor(Math.random()*5);
        for (int i = 0; i < num; i++) {
            Point pos = getRandomSpawnPos();
            int x = posX + Math.floorDiv(pos.x, GamePanel.tileSize);
            int y = posY + Math.floorDiv(pos.y, GamePanel.tileSize);
            if (!world.getTile(x, y, 0).hasTag(TileTags.SPAWNABLE_ON) || !world.getTile(x, y, 1).hasTag(TileTags.SPAWNABLE_IN)) continue;
            world.spawnEntity(x, y, this.mob);
        }
        spawned += num;
    }

    @Override
    public void save(DataOutputStream dos) throws IOException {
        dos.writeInt(posX);
        dos.writeInt(posY);
        dos.writeInt(layer);
        dos.writeInt(spawned);
        dos.writeInt(maxSpawn);
        dos.writeInt(EntityType.getIntEntityType(mob));
        dos.writeInt(spawnAreaRadius);
    }

    @Override
    public void load(DataInputStream dis) throws IOException {
        posX = dis.readInt();
        posY = dis.readInt();
        layer = dis.readInt();
        spawned = dis.readInt();
        maxSpawn = dis.readInt();
        mob = EntityType.getEntityType(dis.readInt());
        setSpawnAreaRadius(dis.readInt());

    }

    @Override
    public String getType() {
        return "limited_spawner";
    }

    private void setSpawnAreaRadius(int radius) {
        if (radius == -1) {
            spawnArea.setRelativePos(-4 * GamePanel.tileSize, -4 * GamePanel.tileSize);
            spawnArea.setSize(8 * GamePanel.tileSize, 8 * GamePanel.tileSize);
        } else {
            spawnArea.setRelativePos(-radius * GamePanel.tileSize, -radius * GamePanel.tileSize);
            spawnArea.setSize(radius*2 * GamePanel.tileSize, radius*2 * GamePanel.tileSize);
        }
    }

    @Override
    public TileEntity copy() {
        return new LimitedSpawnerTileEntity(posX, posY, layer, maxSpawn, mob, world, spawnAreaRadius, spawned);
    }

    @Override
    public void update() {
        boolean temp = activated;
        activated = isPlayerNearby(world, posX, posY) && maxSpawn > spawned;
        if (activated) {
            if (cooldown <= 0) {
                spawnEntityPack();
                cooldown = cooldownInTicks;
            }
        }
        cooldown--;
        if (temp != activated) Tiles.LIMITED_SPAWNER.update(world, posX, posY, layer);
    }

    public static boolean isPlayerNearby(World wld, int tileX, int tileY) {
        return wld.getPlayer().distanceToSq(tileX, tileY) <= LimitedSpawnerTileEntity.activationRadius * LimitedSpawnerTileEntity.activationRadius;
    }

}
