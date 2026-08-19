package entity.player;

import tiles.Tile;
import tiles.tags.TileTags;

import java.awt.*;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

public class SpawnPoint extends Point {
    Player player;
    String name;

    public SpawnPoint(int x, int y, Player player, String name) {
        super(x, y);
        this.player = player;
        this.name = name;

    }
    public Point getValidSpawnPoint() {
        int spawnX = x;
        int spawnY = y;
        int startX = spawnX-1;
        int startY = spawnY-1;
        for (int x = startX; x < startX+3; x++) {
            for (int y = startY; y < startY+3; y++) {
                Tile tile = player.getWorld().getTile(x, y, 1);
                if (tile.hasTag(TileTags.SPAWNABLE_IN)) {
                    System.out.println("can in " + x + y);
                    return new Point(x, y);
                }
            }
        }
        return null;
    }

    public void save(DataOutputStream dos) throws IOException {
        dos.writeUTF(name);
        dos.writeInt(x);
        dos.writeInt(y);
    }
    public void load(DataInputStream dis) throws IOException {
        name = dis.readUTF();
        x = dis.readInt();
        y = dis.readInt();
    }

    public String getName() {
        return name;
    }
}
