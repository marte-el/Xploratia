package world;

import HUD.ItemStack;
import entity.*;
import main.GamePanel;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class EntityManager {
    World world;
    public List<Entity> entities = new ArrayList<>();
    public Chunk chunk;

    public EntityManager(World world, Chunk chunk) {
        this.chunk = chunk;
        this.world = world;

    }

    public Entity getEntityAt(int worldX, int worldY) {
        for (Entity e : entities) {

            if (e.worldX + e.hitHitbox.x < worldX && e.worldX + e.hitHitbox.x + e.hitHitbox.getSize().width > worldX && e.worldY + e.hitHitbox.y < worldY && e.worldY + e.hitHitbox.y + e.hitHitbox.getSize().height > worldY) {

                return e;
            }
        }
        return null;
    }
    @Deprecated
    public void damageEntityAt(int worldX, int worldY) {
        Entity e = getEntityAt(worldX, worldY);

        if (e != null) {
            e.health -= 2;
            if (e.health <= 0) {
                killEntity(e);
            }
        }
    }

    public List<LivingEntity> getLivingEntities() {
        return entities.stream()
                .filter(e -> e instanceof LivingEntity)
                .map(e -> (LivingEntity) e)
                .collect(Collectors.toCollection(ArrayList::new));    }

    public void killEntity(Entity e) {
        entities.remove(e);
    }
    public void draw(Graphics2D g2, int camX, int camY) {
            for (Entity e : new ArrayList<>(entities)) {

                e.draw(g2, camX, camY);

                // DEBUG HITBOX
                // g2.setColor(Color.RED);
                // g2.draw(e.hitbox.getBounds(screenX, screenY));
            }
    }

    public void update() {
        List<Entity> entities = List.copyOf(this.entities);
        for (Entity e : entities) {
            e.update();
        }
        if (!entities.isEmpty()) {
            for (Entity e : entities) {
                int localX = Math.floorDiv(e.worldX, GamePanel.tileSize) - chunk.chunkX * chunk.width;
                int localY = Math.floorDiv(e.worldY, GamePanel.tileSize) - chunk.chunkY * chunk.height;
                boolean hasToRemove = false;
                if (localX < 0 || localX > 31 || localY < 0 || localY > 31) {
                    if (localX < 0) {
                        world.getChunkAt(chunk.chunkX - 1, chunk.chunkY).addEntity(e);
                        hasToRemove = true;
                    } else if (localX > 31) {
                        world.getChunkAt(chunk.chunkX + 1, chunk.chunkY).addEntity(e);
                        hasToRemove = true;
                    } else if (localY < 0) {
                        world.getChunkAt(chunk.chunkX, chunk.chunkY - 1).addEntity(e);
                        hasToRemove = true;
                    } else {
                        world.getChunkAt(chunk.chunkX, chunk.chunkY + 1).addEntity(e);
                        hasToRemove = true;
                    }
                }
                if (hasToRemove) removeEntity(e);
            }
        }
    }

    public void addEntity(Entity e) {
        entities.add(e);
    }

    public boolean removeEntity(Entity e) {
        return entities.remove(e);
    }

    public void spawn(EntityType eType, int worldX, int worldY) {
        System.out.println("spawn: " + eType.name);
        Entity e = EntityType.getEntity(eType.name, world);
        if (e == null) return;
        e.worldX = worldX;
        e.worldY = worldY;
        entities.add(e);
    }

    public void spawnItem(int worldX, int worldY, ItemStack stack) {
        ItemEntity itemEnt = new ItemEntity(world, stack);

        itemEnt.worldX = worldX;
        itemEnt.worldY = worldY;
        itemEnt.layer = 1;
        itemEnt.colHitbox.setDefaultHitHitbox();
        itemEnt.hitHitbox.setDefaultHitHitbox();

        entities.add(itemEnt);
    }
    public void spawnItem(int worldX, int worldY, double vx, double vy, ItemStack stack) {
        ItemEntity itemEnt = new ItemEntity(world, stack);

        itemEnt.worldX = worldX;
        itemEnt.worldY = worldY;
        itemEnt.layer = 1;
        itemEnt.colHitbox.setDefaultHitHitbox();
        itemEnt.hitHitbox.setDefaultHitHitbox();
        itemEnt.setVelocity(vx, vy);
        itemEnt.setCooldown(60);

        entities.add(itemEnt);
    }



}
