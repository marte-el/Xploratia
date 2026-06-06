package tiles.tile_entities;

import entity.EntityType;
import util.Hitbox;
import main.GamePanel;
import tiles.TileTags;
import tiles.Tiles;
import world.World;

import java.awt.*;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

public class SpawnerTileEntity extends TileEntity {

    public int cooldown = 0;
    public static final int cooldownInTicks = 600; //10s
    public static final int activationRadius = 8;
    public boolean activated = false;
    public EntityType mob;
    public Hitbox spawnArea = new Hitbox();

    public SpawnerTileEntity(int posX, int posY, int layer, EntityType entityType, World world) {
        super(posX, posY, layer, world);
        if (entityType == null) this.mob = EntityType.ZOMBIE;
        else this.mob = entityType;
        spawnArea.setRelativePos(-4*GamePanel.tileSize, -4*GamePanel.tileSize);
        spawnArea.setSize(8* GamePanel.tileSize, 8*GamePanel.tileSize);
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
    }

    @Override
    public void save(DataOutputStream dos) throws IOException {
        dos.writeInt(posX);
        dos.writeInt(posY);
        dos.writeInt(layer);
        dos.writeInt(EntityType.getIntEntityType(mob));
    }

    @Override
    public void load(DataInputStream dis) throws IOException {
        posX = dis.readInt();
        posY = dis.readInt();
        layer = dis.readInt();
        mob = EntityType.getEntityType(dis.readInt());
    }

    @Override
    public String getType() {
        return "spawner";
    }

    @Override
    public void update() {
        boolean temp = activated;
        activated = isPlayerNearby(world, posX, posY);
        if (activated) {
            cooldown--;
            if (cooldown <= 0) {
                spawnEntityPack();
                cooldown = cooldownInTicks;
            }
        }
        if (temp != activated) Tiles.SPAWNER.update(world, posX, posY, layer);
    }

    public static boolean isPlayerNearby(World wld, int tileX, int tileY) {
        return wld.getPlayer().distanceToSq(tileX, tileY) <= SpawnerTileEntity.activationRadius * SpawnerTileEntity.activationRadius;
    }

}
