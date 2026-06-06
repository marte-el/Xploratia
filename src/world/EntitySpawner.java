package world;

import entity.EntityType;
import main.GamePanel;
import tiles.TileTags;

import java.util.List;

public class EntitySpawner {

    GamePanel gp;

    public EntitySpawner(GamePanel gp) {
        this.gp = gp;
    }

    public void updateMobCount() {
        gp.player.mobCount = 0;
        List<Chunk> visible = gp.world.getVisibleChunks();
        for (Chunk c : visible) {
            gp.player.mobCount += c.eManager.entities.size();
        }
    }

    public void spawnTry() {
        if (gp.player.mobCount < gp.player.mobCap && Math.random()*100 > 99) {
            int randomX = (int) Math.floor(GamePanel.maxScreenCol * Math.random()) + gp.camX/ GamePanel.tileSize;
            int randomY = (int) Math.floor(GamePanel.maxScreenRow * Math.random()) + gp.camY/ GamePanel.tileSize;
            int distX = Math.abs(randomX-gp.player.worldX/ GamePanel.tileSize);
            int distY = Math.abs(randomY-gp.player.worldY/ GamePanel.tileSize);
            int dist = (int) Math.floor(Math.sqrt(distX*distX + distY*distY));
            if (gp.world.getChunkIn(randomX, randomY) == null) return;
            if (dist >= 8 && !gp.world.getTile(randomX, randomY, 1).collision && gp.world.getTile(randomX, randomY, 0).hasTag(TileTags.SPAWNABLE_ON)) {
                gp.world.spawnEntity(randomX, randomY, EntityType.ZOMBIE);
            }
        }
    }

}
