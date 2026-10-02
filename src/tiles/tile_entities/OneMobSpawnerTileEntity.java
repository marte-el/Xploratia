package tiles.tile_entities;

import entity.EntityType;
import tiles.Tiles;
import tiles.tags.TileTags;
import world.World;

import javax.swing.*;
import java.awt.*;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

public class OneMobSpawnerTileEntity extends TileEntity {

    public int activationRadius = 0;
    public boolean activated = false;
    public EntityType mob;
    public boolean toRemove = false;

    public OneMobSpawnerTileEntity(int posX, int posY, int layer, EntityType entityType, World world) {
        super(posX, posY, layer, world);
        String mobName = JOptionPane.showInputDialog(null, "Insert the name of the mob to spawn: ", "Spawner", JOptionPane.QUESTION_MESSAGE);
        if (mobName == null) {
            world.removeTile(posX, posY, layer);
            toRemove = true;
        }
        if (entityType == null && mobName != null) this.mob = EntityType.getEntityType(mobName);
        else this.mob = entityType;

    }
    public OneMobSpawnerTileEntity(int posX, int posY, int layer, EntityType entityType, World world, boolean b) {
        super(posX, posY, layer, world);
        this.mob = entityType;
    }

    public OneMobSpawnerTileEntity(int posX, int posY, int layer, World world) {
        super(posX, posY, layer, world);
    }

    public void spawnEntityPack() {
        int x = posX;
        int y = posY;
        if (!world.getTile(x, y, 0).hasTag(TileTags.SPAWNABLE_ON)) return;
        world.spawnEntity(x, y, this.mob);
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
        activationRadius = 10;
        mob = EntityType.getEntityType(dis.readInt());

    }

    @Override
    public String getType() {
        return "one_mob_spawner";
    }


    @Override
    public TileEntity copy() {
        return new OneMobSpawnerTileEntity(posX, posY, layer, mob, world, true);
    }

    @Override
    public void update() {
        boolean temp = activated;
        activated = isPlayerNearby(world, posX, posY);
        if (activated) {
            world.removeTile(posX, posY, layer);
            world.removeTileEntity(this);
            spawnEntityPack();
            return;
        }
        if (temp != activated) Tiles.ONE_MOB_SPAWNER.update(world, posX, posY, layer);
    }

    public boolean isPlayerNearby(World wld, int tileX, int tileY) {
        return wld.getPlayer().distanceToSq(tileX, tileY) <= activationRadius * activationRadius;
    }

}
