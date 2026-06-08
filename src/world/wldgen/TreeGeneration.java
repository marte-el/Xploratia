package world.wldgen;

import tiles.Tiles;
import tiles.Tree;
import tiles.states.property_enums.TreeTypes;
import world.Chunk;
import world.World;

import java.awt.*;
import java.util.Random;

public class TreeGeneration {

    private static final int REGION_CHUNK_SIZE = 1;
    private static final int REGION_SIZE = Chunk.defaultSize * REGION_CHUNK_SIZE;
    private static final int GROUP_SIZE_MAX = 10;
    private static final int GROUP_SIZE_MIN = 4;
    private static final double SIZE_JUMP_PROBABILITY = 0.7;
    private static final double MIN_JUMP_PROBABILITY = 0.5;


    public static void generateTrees(Chunk chunk, World world) {
        int regionX = Math.floorDiv(chunk.chunkX, REGION_CHUNK_SIZE);
        int regionY = Math.floorDiv(chunk.chunkY, REGION_CHUNK_SIZE);
        int regionTileX = regionX * REGION_SIZE;
        int regionTileY = regionY * REGION_SIZE;
        int chunkStartX = chunk.chunkX * Chunk.defaultSize;
        int chunkStartY = chunk.chunkY * Chunk.defaultSize;
        int chunkEndX = chunkStartX + Chunk.defaultSize;
        int chunkEndY = chunkStartY + Chunk.defaultSize;


        Random random = new Random((long) regionX * 341873128712L ^ (long) regionY * 132897987541L ^ world.seed);

        int radius = random.nextInt((GROUP_SIZE_MAX - GROUP_SIZE_MIN) + GROUP_SIZE_MIN);
        Point groupCenter = new Point(regionTileX + random.nextInt(REGION_SIZE), regionTileY + random.nextInt(REGION_SIZE));
        int startTileX = groupCenter.x - radius;
        int startTileY = groupCenter.y - radius;

        if (groupCenter.x - radius > chunkEndX || groupCenter.y - radius > chunkEndY || groupCenter.x + radius < chunkStartX || groupCenter.y + radius < chunkStartY) return;
        TreeTypes treeType = TreeTypes.values()[random.nextInt(TreeTypes.values().length)];
        System.out.println(treeType);

        for (int y = 0; y < radius*2; y++) {
            for (int x = 0; x < radius * 2; x++) {
                Point posVector = new Point(x - radius, y - radius);
                double jumpProbability =  SIZE_JUMP_PROBABILITY * (double) (posVector.x * posVector.x + posVector.y * posVector.y) / (radius * radius + radius * radius) + MIN_JUMP_PROBABILITY;
                if (random.nextDouble() > jumpProbability) {
                    int tileX = startTileX + x;
                    int tileY = startTileY + y;
                    if (tileX < chunkStartX || tileX >= chunkEndX) continue;
                    if (tileY < chunkStartY || tileY >= chunkEndY) continue;
                    if (chunk.getTile(tileX - chunk.chunkX * Chunk.defaultSize, tileY - chunk.chunkY * Chunk.defaultSize, 0) == Tiles.GRASS && chunk.getTile(tileX - chunk.chunkX * Chunk.defaultSize, tileY - chunk.chunkY * Chunk.defaultSize, 1) == Tiles.AIR) {
                        Tree.generate(chunk, tileX, tileY, 1, treeType);

                    }
                }
            }
        }
    }

}
