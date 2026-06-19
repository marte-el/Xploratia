package tiles.tile_entities;

import world.Chunk;
import world.World;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.Serializable;

public abstract class TileEntity implements Serializable {

    public World world;
    public Chunk chunk;
    public int posX, posY, layer;

    public TileEntity(int posX, int posY, int layer, World world) {
        this.posX = posX;
        this.posY = posY;
        this.layer = layer;
        this.world = world;
        this.chunk = world.getChunkIn(posX, posY);
    }

    public void use(World world) {}

    public abstract void save(DataOutputStream dos) throws IOException;
    public abstract void load(DataInputStream dis) throws IOException;
    public abstract String getType();
    public abstract TileEntity copy();

    public abstract void update();

}
