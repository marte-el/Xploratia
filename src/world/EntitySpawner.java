package world;

import entity.Skeleton;
import main.GamePanel;
import tiles.tags.TileTags;

import java.util.List;

public class EntitySpawner {

    World world;

    public EntitySpawner(World world) {
        this.world = world;
    }

    public void updateMobCount() {
        world.player.mobCount = 0;
        List<Chunk> visible = world.getVisibleChunks();
        for (Chunk c : visible) {
            world.player.mobCount += c.eManager.entities.size();
        }
    }

    public void spawnTry(GamePanel gp) {
        if (world.player.mobCount < world.player.mobCap && Math.random()*100 > 99) {
            int randomX = (int) Math.floor(GamePanel.maxScreenCol * Math.random()) + gp.camX/ GamePanel.tileSize;
            int randomY = (int) Math.floor(GamePanel.maxScreenRow * Math.random()) + gp.camY/ GamePanel.tileSize;
            int distX = Math.abs(randomX-world.player.worldX/ GamePanel.tileSize);
            int distY = Math.abs(randomY-world.player.worldY/ GamePanel.tileSize);
            int dist = (int) Math.floor(Math.sqrt(distX*distX + distY*distY));
            if (gp.world.getChunkIn(randomX, randomY) == null) return;
            if (dist >= 8 && !gp.world.getTile(randomX, randomY, 1).collision && gp.world.getTile(randomX, randomY, 0).hasTag(TileTags.SPAWNABLE_ON)) {
                //gp.world.spawnEntity(randomX, randomY, EntityType.ZOMBIE);
            }
        }
    }

}
