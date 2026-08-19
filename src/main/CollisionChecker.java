package main;

import entity.Direction;
import entity.Entity;
import entity.LivingEntity;
import entity.ProjectileEntity;
import entity.player.Player;
import tiles.*;
import tiles.states.TileStateContext;
import tiles.states.TileStatesProperties;
import tiles.states.models.TileModels;
import util.Hitbox;
import world.Chunk;
import world.World;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class CollisionChecker {
    World world;
    public CollisionChecker(World world) {
        this.world = world;
    }
    @SuppressWarnings("UnnecessaryLocalVariable")
    public static boolean intersects(Entity entity, int worldX, int worldY) {
        int entityLeftAbsX = entity.worldX + entity.colHitbox.x;
        int entityRightAbsX = entityLeftAbsX + entity.colHitbox.width;
        int entityUpAbsY = entity.worldY + entity.colHitbox.y;
        int entityDownAbsY = entityUpAbsY + entity.colHitbox.height;

        int tileLeft = worldX;
        int tileRight = worldX + GamePanel.tileSize;
        int tileTop = worldY;
        int tileBottom = worldY + GamePanel.tileSize;

        return entityRightAbsX > tileLeft &&
                entityLeftAbsX < tileRight &&
                entityDownAbsY > tileTop &&
                entityUpAbsY < tileBottom;
    }

    public static boolean boundingBoxesIntersecting(Hitbox h1, Hitbox h2) {
        int h1Left = h1.x;
        int h1Right = h1Left + h1.width;
        int h1Top = h1.y;
        int h1Bottom = h1Top + h1.height;

        int h2Left = h2.x;
        int h2Right = h2Left + h2.width;
        int h2Top = h2.y;
        int h2Bottom = h2Top + h2.height;

        return h1Right > h2Left &&
                h1Left < h2Right &&
                h1Bottom > h2Top &&
                h1Top < h2Bottom;
    }

    public static List<Point> getChunksIntersectingWithBoundingBox(Hitbox boundingBox) {
        int cSize = Chunk.defaultSize;

        Point p1 = new Point(boundingBox.x, boundingBox.y);
        Point p2 = new Point(boundingBox.x + boundingBox.width, boundingBox.y + boundingBox.height);

        int leftBorder = Math.min(p1.x, p2.x);
        int rightBorder = Math.max(p1.x, p2.x);
        int topBorder = Math.min(p1.y, p2.y);
        int bottomBorder = Math.max(p1.y, p2.y);

        int startChunkX = Math.floorDiv(leftBorder, cSize);
        int endChunkX   = Math.floorDiv(rightBorder, cSize);
        int startChunkY = Math.floorDiv(topBorder, cSize);
        int endChunkY   = Math.floorDiv(bottomBorder, cSize);

        List<Point> result = new ArrayList<>();
        for (int cy = startChunkY; cy <= endChunkY; cy++) {
            for (int cx = startChunkX; cx <= endChunkX; cx++) {
                result.add(new Point(cx, cy));
            }
        }
        return result;
    }

    public static boolean intersects(Entity entity, Entity entity2) {
        int entityLeftAbsX = entity.worldX + entity.colHitbox.x;
        int entityRightAbsX = entityLeftAbsX + entity.colHitbox.width;
        int entityUpAbsY = entity.worldY + entity.colHitbox.y;
        int entityDownAbsY = entityUpAbsY + entity.colHitbox.height;

        int entity2LeftAbsX = entity2.worldX + entity2.colHitbox.x;
        int entity2RightAbsX = entity2LeftAbsX + entity2.colHitbox.width;
        int entity2UpAbsY = entity2.worldY + entity2.colHitbox.y;
        int entity2DownAbsY = entity2UpAbsY + entity2.colHitbox.height;

        return entityRightAbsX > entity2LeftAbsX &&
                entityLeftAbsX < entity2RightAbsX &&
                entityDownAbsY > entity2UpAbsY &&
                entityUpAbsY < entity2DownAbsY;
    }

    public static boolean intersectsWithHitHitbox(Entity entity, Entity entity2) {
        int entityLeftAbsX = entity.worldX + entity.hitHitbox.x;
        int entityRightAbsX = entityLeftAbsX + entity.hitHitbox.width;
        int entityUpAbsY = entity.worldY + entity.hitHitbox.y;
        int entityDownAbsY = entityUpAbsY + entity.hitHitbox.height;

        int entity2LeftAbsX = entity2.worldX + entity2.hitHitbox.x;
        int entity2RightAbsX = entity2LeftAbsX + entity2.hitHitbox.width;
        int entity2UpAbsY = entity2.worldY + entity2.hitHitbox.y;
        int entity2DownAbsY = entity2UpAbsY + entity2.hitHitbox.height;

        return entityRightAbsX > entity2LeftAbsX &&
                entityLeftAbsX < entity2RightAbsX &&
                entityDownAbsY > entity2UpAbsY &&
                entityUpAbsY < entity2DownAbsY;
    }

    private <T extends Tile> boolean checkCollision(Entity entity) {
        int entityLeftAbsX = entity.worldX + entity.colHitbox.x;
        int entityRightAbsX = entityLeftAbsX + entity.colHitbox.width;
        int entityUpAbsY = entity.worldY + entity.colHitbox.y;
        int entityDownAbsY = entityUpAbsY + entity.colHitbox.height;
        List<Chunk> chunks = world.getVisibleChunks();
        for (Chunk chunk : chunks) {
            int chunkPixelX = chunk.chunkX * chunk.width * GamePanel.tileSize;
            int chunkPixelY = chunk.chunkY * chunk.height * GamePanel.tileSize;

            if (entityRightAbsX < chunkPixelX || entityLeftAbsX >= chunkPixelX + chunk.width * GamePanel.tileSize ||
                    entityDownAbsY < chunkPixelY || entityUpAbsY >= chunkPixelY + chunk.height * GamePanel.tileSize) {
                continue;
            }

            int startX = Math.max(0, Math.floorDiv(entityLeftAbsX - chunkPixelX, GamePanel.tileSize));
            int endX = Math.min(chunk.width - 1, Math.floorDiv(entityRightAbsX - chunkPixelX, GamePanel.tileSize));
            int startY = Math.max(0, Math.floorDiv(entityUpAbsY - chunkPixelY, GamePanel.tileSize));
            int endY = Math.min(chunk.height - 1, Math.floorDiv(entityDownAbsY - chunkPixelY, GamePanel.tileSize));

            for (int x = startX; x <= endX; x++) {
                for (int y = startY; y <= endY; y++) {
                    T tile = chunk.getTile(x, y, entity.layer);

                    int tileWorldX = chunkPixelX + x * GamePanel.tileSize;
                    int tileWorldY = chunkPixelY + y * GamePanel.tileSize;
                    boolean collision;
                    if (tile.dynamic) {
                        int meta = chunk.getBlockMeta(x, y, entity.layer);
                        TileStateContext ctx = TileModels.createContext(tile, meta);
                        boolean open = ctx.getValue(TileStatesProperties.OPEN);
                        collision = !open;
                    } else {
                        collision = tile.collision;
                    }

                    if (collision && intersects(entity, tileWorldX, tileWorldY)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }


    private int getXY(int w) {
        return Math.floorDiv(w, GamePanel.tileSize)+1;
    }
    private <T extends Tile> boolean getTileCollision(int wX, int wY) {
        int x = Math.floorDiv(wX, GamePanel.tileSize);
        int y = Math.floorDiv(wY, GamePanel.tileSize);
        T tile = world.getTile(x, y, 1);
        int meta = world.getTileMeta(x, y, 1);
        boolean collision = tile.collision;

        if (tile.dynamic) {
            collision = !((Boolean) TileModels.getModel(tile).getState(meta).getValue(TileStatesProperties.OPEN));
        }
        return collision;
    }

    public void moveWithCollision(Player player) {
        if (player.dead) return;
        int entityLeftAbsX = player.worldX + player.colHitbox.x+1;
        int entityRightAbsX = player.worldX + player.colHitbox.x + player.colHitbox.width-1;
        int entityUpAbsY = player.worldY + player.colHitbox.y+1;
        int entityDownAbsY = player.worldY + player.colHitbox.y + player.colHitbox.height-1;


        if (player.keyH.walkRight) {
            if (checkCollision(player)) {
                if (getXY(entityRightAbsX + player.speed+1) != getXY(entityRightAbsX)) {
                    if (getTileCollision(entityRightAbsX + player.speed+1, player.worldY + GamePanel.tileSize -1)) {
                        return;
                    } else player.worldX += player.speed;
                } else player.worldX += player.speed;
            } else {
                player.worldX += player.speed;


                for (int i = 0; i < player.speed; i++) {
                    if (checkCollision(player)) {
                        player.worldX -= 1;
                    }
                }
            }
        }
        if (player.keyH.walkLeft) {
            if (checkCollision(player)) {
                if (getXY(entityLeftAbsX + player.speed+1) != getXY(entityLeftAbsX)) {
                    if (getTileCollision(entityLeftAbsX - player.speed - 1, player.worldY + GamePanel.tileSize -1)) {
                        return;
                    } else player.worldX -= player.speed;
                } else player.worldX -= player.speed;
            } else {
                player.worldX -= player.speed;

                for (int i = 0; i < player.speed; i++) {
                    if (checkCollision(player)) {
                        player.worldX += 1;
                    }
                }
            }
        }
        if (player.keyH.walkBackward) {
            if (checkCollision(player)) {
                if (getXY(entityDownAbsY + player.speed+1) != getXY(entityDownAbsY)) {
                    if (getTileCollision(player.worldX+24, entityDownAbsY + player.speed+1)) {
                        return;
                    } else player.worldY += player.speed;
                } else player.worldY += player.speed;
            } else {
                player.worldY += player.speed;


                for (int i = 0; i < player.speed; i++) {
                    if (checkCollision(player)) {
                        player.worldY -= 1;
                    }
                }
            }
        }
        if (player.keyH.walkForward) {
            if (checkCollision(player)) {
                if (getXY(entityUpAbsY - player.speed - 1) != getXY(entityUpAbsY)) {
                    if (!getTileCollision(player.worldX+24, entityUpAbsY - player.speed - 1)) {
                        player.worldY -= player.speed;
                    }
                } else player.worldY -= player.speed;
            } else {
                player.worldY -= player.speed;


                for (int i = 0; i < player.speed; i++) {
                    if (checkCollision(player)) {
                        player.worldY += 1;
                    }
                }
            }
        }
    }

    public void moveEntWithCollision(Entity entity) {
        int entityLeftAbsX = entity.worldX + entity.colHitbox.x+1;
        int entityRightAbsX = entity.worldX + entity.colHitbox.x + entity.colHitbox.width-1;
        int entityUpAbsY = entity.worldY + entity.colHitbox.y+1;
        int entityDownAbsY = entity.worldY + entity.colHitbox.y + entity.colHitbox.height-1;


        if (entity.xMove != null) {
            if (entity.xMove == Direction.RIGHT) {
                if (checkCollision(entity)) {
                    if (getXY(entityRightAbsX + entity.speed + 1) != getXY(entityRightAbsX)) {
                        if (getTileCollision(entityRightAbsX + entity.speed + 1, entity.worldY + GamePanel.tileSize - 1)) {
                            return;
                        } else entity.worldX += entity.speed;
                    } else entity.worldX += entity.speed;
                } else {
                    entity.worldX += entity.speed;

                    for (int i = 0; i < entity.speed; i++) {
                        if (checkCollision(entity)) {
                            entity.worldX -= 1;
                        }
                    }
                }
            }

            if (entity.xMove == Direction.LEFT) {
                if (checkCollision(entity)) {
                    if (getXY(entityLeftAbsX + entity.speed + 1) != getXY(entityLeftAbsX)) {
                        if (getTileCollision(entityLeftAbsX - entity.speed - 1, entity.worldY + GamePanel.tileSize - 1)) {
                            return;
                        } else entity.worldX -= entity.speed;
                    } else entity.worldX -= entity.speed;
                } else {
                    entity.worldX -= entity.speed;


                    for (int i = 0; i < entity.speed; i++) {
                        if (checkCollision(entity)) {
                            entity.worldX += 1;
                        }
                    }
                }
            }
        }
        if (entity.yMove != null) {
            if (entity.yMove == Direction.DOWN) {
                if (checkCollision(entity)) {
                    if (getXY(entityDownAbsY + entity.speed + 1) != getXY(entityDownAbsY)) {
                        if (getTileCollision(entity.worldX + 24, entityDownAbsY + entity.speed + 1)) {
                            return;
                        } else entity.worldY += entity.speed;
                    } else entity.worldY += entity.speed;
                } else {
                    entity.worldY += entity.speed;


                    for (int i = 0; i < entity.speed; i++) {
                        if (checkCollision(entity)) {
                            entity.worldY -= 1;
                        }
                    }
                }
            }
            if (entity.yMove == Direction.UP) {
                if (checkCollision(entity)) {
                    if (getXY(entityUpAbsY - entity.speed - 1) != getXY(entityUpAbsY)) {
                        if (!getTileCollision(entity.worldX + 24, entityUpAbsY - entity.speed - 1)) {
                            entity.worldY -= entity.speed;
                        }
                    } else entity.worldY -= entity.speed;
                } else {
                    entity.worldY -= entity.speed;


                    for (int i = 0; i < entity.speed; i++) {
                        if (checkCollision(entity)) {
                            entity.worldY += 1;
                        }
                    }
                }
            }
        }
    }

    public LivingEntity projectileHasCollided(ProjectileEntity projectile) {
        Rectangle rangeOfProjectile = new Rectangle(projectile.getTilePos().x - 1, projectile.getTilePos().y - 1, 3, 3);
        for (LivingEntity e : world.getLivingEntitiesIn(rangeOfProjectile)) {
            if (intersectsWithHitHitbox(e, projectile) && e != projectile.getThrower()) {
                return e;
            }
        }
        return null;
    }

    public void moveProjectileWithCol(ProjectileEntity entity) {
        int dxToMove = entity.speedX;
        int dyToMove = entity.speedY;

        int maxStep = GamePanel.tileSize / 6;
        int steps = Math.max(1, (int) Math.ceil(Math.max(Math.abs(dxToMove), Math.abs(dyToMove)) / (double) maxStep));

        double stepX = dxToMove / (double) steps;
        double stepY = dyToMove / (double) steps;

        double accX = 0, accY = 0;
        boolean collidedX = false, collidedY = false;

        for (int i = 0; i < steps; i++) {
            accX += stepX;
            int moveX = (int) accX;
            accX -= moveX;

            if (moveX != 0 && !collidedX) {
                entity.worldX += moveX;
                if (checkCollision(entity)) {
                    entity.worldX -= moveX;
                    collidedX = true;
                }
            }

            accY += stepY;
            int moveY = (int) accY;
            accY -= moveY;

            if (moveY != 0 && !collidedY) {
                entity.worldY += moveY;
                if (checkCollision(entity)) {
                    entity.worldY -= moveY;
                    collidedY = true;
                }
            }

            if (collidedX && collidedY) break;
        }

        if (collidedX || collidedY) entity.setSpeed(0);
    }

    public void knockbackEntWithCol(Entity entity, int dx, int dy, int speed) {
        double slope = (double) dy / dx;
        double angle = Math.atan(slope);
        int dxToMove = Math.toIntExact((int) Math.signum(dx) * Math.abs(Math.round(speed * Math.cos(angle))));
        int dyToMove = Math.toIntExact((int) Math.signum(dy) * Math.abs(Math.round(speed * Math.sin(angle))));

        entity.worldX += dxToMove;
        if (checkCollision(entity)) {
            entity.worldX -= dxToMove;
        }

        entity.worldY += dyToMove;
        if (checkCollision(entity)) {
            entity.worldY -= dyToMove;
        }
    }

    public <T extends Tile> boolean hasLineOfSight(Entity entity1, Entity entity2) {

        int x0 = Math.floorDiv(entity1.worldX + GamePanel.tileSize /2, GamePanel.tileSize);
        int y0 = Math.floorDiv(entity1.worldY + GamePanel.tileSize /2, GamePanel.tileSize);
        int x1 = Math.floorDiv(entity2.worldX + GamePanel.tileSize /2, GamePanel.tileSize);
        int y1 = Math.floorDiv(entity2.worldY + GamePanel.tileSize /2, GamePanel.tileSize);

        int dx = Math.abs(x1 - x0);
        int dy = Math.abs(y1 - y0);

        int sx = x0 < x1 ? 1 : -1;
        int sy = y0 < y1 ? 1 : -1;

        int err = dx - dy;

        while (true) {
            T tile = world.getTile(x0, y0, 1);
            int meta = world.getTileMeta(x0, y0, 1);
            boolean collision = tile.collision;

            if (tile.dynamic) {
                collision = !((Boolean) TileModels.getModel(tile).getState(meta).getValue(TileStatesProperties.OPEN));
            }
            if (collision) {
                return false;
            }

            if (x0 == x1 && y0 == y1) break;

            int e2 = 2 * err;
            if (e2 > -dy) {
                err -= dy;
                x0 += sx;
            }
            if (e2 < dx) {
                err += dx;
                y0 += sy;
            }
        }
        return true;
    }

    public <T extends Tile> boolean hasLineOfSight(Entity entity1, int tileX, int tileY) {

        int x0 = Math.floorDiv(entity1.worldX + GamePanel.tileSize /2, GamePanel.tileSize);
        int y0 = Math.floorDiv(entity1.worldY + GamePanel.tileSize /2, GamePanel.tileSize);
        int x1 = Math.floorDiv(tileX*GamePanel.tileSize + GamePanel.tileSize /2, GamePanel.tileSize);
        int y1 = Math.floorDiv(tileY*GamePanel.tileSize + GamePanel.tileSize /2, GamePanel.tileSize);

        int dx = Math.abs(x1 - x0);
        int dy = Math.abs(y1 - y0);

        int sx = x0 < x1 ? 1 : -1;
        int sy = y0 < y1 ? 1 : -1;

        int err = dx - dy;
        T finalTile = world.getTile(x1, y1, 1);

        while (true) {
            if ((x0 == x1 && y0 == y1) && finalTile.collision) break;
            T tile = world.getTile(x0, y0, 1);
            int meta = world.getTileMeta(x0, y0, 1);
            boolean collision = tile.collision;

            if (tile.dynamic) {
                collision = !((Boolean) TileModels.getModel(tile).getState(meta).getValue(TileStatesProperties.OPEN));
            }
            if (collision) {
                return false;
            }

            if (x0 == x1 && y0 == y1) break;

            int e2 = 2 * err;
            if (e2 > -dy) {
                err -= dy;
                x0 += sx;
            }
            if (e2 < dx) {
                err += dx;
                y0 += sy;
            }
        }
        return true;
    }



/*
    public void checkTile(Entity entity) {



        int tileNum1, tileNum2, tileNum3;

        if (gp.keyH.walkForward && !gp.keyH.walkBackward && !gp.keyH.walkRight && !gp.keyH.walkLeft) {
                entityUpRow = (entityUpAbsY - entity.speed) / gp.tileSize;
                tileNum1 = gp.world.mapTileNum[entityLeftCol][entityUpRow];
                tileNum2 = gp.world.mapTileNum[entityRightCol][entityUpRow];

                if (gp.world.tile[tileNum1].collision || gp.world.tile[tileNum2].collision) {
                    entity.collisionYOn = true;
                    entity.worldY -= entity.speed;
                }
            }
        if (!gp.keyH.walkForward && gp.keyH.walkBackward && !gp.keyH.walkRight && !gp.keyH.walkLeft) {
            entityDownRow = (entityDownAbsY + entity.speed) / gp.tileSize;
            tileNum1 = gp.world.mapTileNum[entityLeftCol][entityDownRow];
            tileNum2 = gp.world.mapTileNum[entityRightCol][entityDownRow];

            if (gp.world.tile[tileNum1].collision || gp.world.tile[tileNum2].collision) {
                entity.collisionYOn = true;
                entity.worldY += entity.speed;
            }
        }
        if (!gp.keyH.walkForward && !gp.keyH.walkBackward && !gp.keyH.walkRight && gp.keyH.walkLeft) {
            entityLeftCol = (entityLeftAbsX - entity.speed) / gp.tileSize;
            tileNum1 = gp.world.mapTileNum[entityLeftCol][entityUpRow];
            tileNum2 = gp.world.mapTileNum[entityLeftCol][entityDownRow];

            if (gp.world.tile[tileNum1].collision || gp.world.tile[tileNum2].collision) {
                entity.collisionXOn = true;
                entity.worldX += entity.speed;
            }
        }
        if (!gp.keyH.walkForward && !gp.keyH.walkBackward && gp.keyH.walkRight && !gp.keyH.walkLeft) {
            entityRightCol = (entityRightAbsX + entity.speed) / gp.tileSize;
            tileNum1 = gp.world.mapTileNum[entityRightCol][entityUpRow];
            tileNum2 = gp.world.mapTileNum[entityRightCol][entityDownRow];

            if (gp.world.tile[tileNum1].collision || gp.world.tile[tileNum2].collision) {
                entity.collisionXOn = true;
                entity.worldX -= entity.speed;
            }
        }
    } else {
            if (gp.keyH.walkForward && (gp.keyH.walkLeft || gp.keyH.walkRight)) {
                if (gp.keyH.walkRight) {
                    entityRightCol = (entityRightAbsX + entity.speed) / gp.tileSize;
                    tileNum1 = gp.world.mapTileNum[entityRightCol][entityUpRow];
                    tileNum2 = gp.world.mapTileNum[entityRightCol][entityUpRow];
                    tileNum3 = gp.world.mapTileNum[entityRightCol][entityUpRow];

                    if (gp.world.tile[tileNum1].collision || gp.world.tile[tileNum2].collision || gp.world.tile[tileNum3].collision) {
                        entity.collisionOn = true;
                    }
                } else if (gp.keyH.walkLeft) {
                    entityLeftCol = (entityLeftAbsX - entity.speed) / gp.tileSize;
                    tileNum1 = gp.world.mapTileNum[entityLeftCol][entityUpRow];
                    tileNum2 = gp.world.mapTileNum[entityLeftCol][entityUpRow];
                    tileNum3 = gp.world.mapTileNum[entityLeftCol][entityUpRow];

                    if (gp.world.tile[tileNum1].collision || gp.world.tile[tileNum2].collision || gp.world.tile[tileNum3].collision) {
                        entity.collisionOn = true;
                    }
                }
            }
            if (gp.keyH.walkBackward && (gp.keyH.walkLeft || gp.keyH.walkRight)) {
                if (gp.keyH.walkRight) {
                    entityRightCol = (entityRightAbsX + entity.speed) / gp.tileSize;
                    tileNum1 = gp.world.mapTileNum[entityRightCol][entityDownRow];
                    tileNum2 = gp.world.mapTileNum[entityRightCol][entityDownRow];
                    tileNum3 = gp.world.mapTileNum[entityRightCol][entityDownRow];

                    if (gp.world.tile[tileNum1].collision || gp.world.tile[tileNum2].collision || gp.world.tile[tileNum3].collision) {
                        entity.collisionOn = true;
                    }
                } else if (gp.keyH.walkLeft) {
                    entityLeftCol = (entityLeftAbsX - entity.speed) / gp.tileSize;
                    tileNum1 = gp.world.mapTileNum[entityLeftCol][entityDownRow];
                    tileNum2 = gp.world.mapTileNum[entityLeftCol][entityDownRow];
                    tileNum3 = gp.world.mapTileNum[entityLeftCol][entityDownRow];

                    if (gp.world.tile[tileNum1].collision || gp.world.tile[tileNum2].collision || gp.world.tile[tileNum3].collision) {
                        entity.collisionOn = true;
                    }
                }
            }
        }

    }*/
}
