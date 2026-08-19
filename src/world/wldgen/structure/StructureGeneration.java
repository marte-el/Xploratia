package world.wldgen.structure;

import world.Chunk;

import java.awt.*;
import java.util.*;
import java.util.function.Function;

public class StructureGeneration {

    String name;
    int spacing, separation;
    Function<Random, GeneratedCompoundStructure> generateAction;
    Set<Point> generatedRegions = new HashSet<>();
    int chunksRadiusToCheck;

    public StructureGeneration(int spacing, int separation, Function<Random, GeneratedCompoundStructure> action, int radiusToCheck, String name) {
        this.separation = separation;
        this.spacing = spacing;
        this.generateAction = action;
        this.chunksRadiusToCheck = radiusToCheck;
        this.name = name;
    }

    public boolean areChunksInSameRegion(Point chunk1, Point chunk2) {
        int regX1 = Math.floorDiv(chunk1.x, spacing);
        int regY1 = Math.floorDiv(chunk1.y, spacing);
        int regX2 = Math.floorDiv(chunk2.x, spacing);
        int regY2 = Math.floorDiv(chunk2.y, spacing);
        return regX1 == regX2 && regY2 == regY1;
    }

    public Point getRandomChunkPos(Point chunkLoc, long seed) {
        int regionX = Math.floorDiv(chunkLoc.x, spacing);
        int regionY = Math.floorDiv(chunkLoc.y, spacing);
        Random random = new Random((seed ^ (regionX * 876731234669L)) + (seed ^ (48375237167L * regionY)));

        return new Point(random.nextInt(spacing - separation) + regionX * spacing, random.nextInt(spacing - separation) + regionY * spacing);
    }

    public StructurePlacement generatePlacement(Point chunkLoc, long seed) {
        int regionX = Math.floorDiv(chunkLoc.x, spacing);
        int regionY = Math.floorDiv(chunkLoc.y, spacing);
        Random random = new Random((seed ^ (regionX * 876731234669L)) + (seed ^ (48375237167L * regionY)));
        generatedRegions.add(new Point(regionX, regionY));
        long timeO = System.currentTimeMillis();
        GeneratedCompoundStructure structure = generateAction.apply(random);
        long tf = System.currentTimeMillis() - timeO;
        Point randomChunk = getRandomChunkPos(chunkLoc, seed);

        //System.out.println("time to gen placement: " + tf);
        return new StructurePlacement(randomChunk.x * Chunk.defaultSize + 4, randomChunk.y * Chunk.defaultSize + 4, structure, this);
    }
    public boolean isRegionOfChunkAlreadyGenerated(Chunk chunk) {
        int regionX = Math.floorDiv(chunk.chunkX, spacing);
        int regionY = Math.floorDiv(chunk.chunkY, spacing);
        return generatedRegions.contains(new Point(regionX, regionY));
    }
    public boolean isRegionOfChunkAlreadyGenerated(Point chunkPos) {
        int regionX = Math.floorDiv(chunkPos.x, spacing);
        int regionY = Math.floorDiv(chunkPos.y, spacing);
        return generatedRegions.contains(new Point(regionX, regionY));
    }

}
