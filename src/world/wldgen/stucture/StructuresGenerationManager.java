package world.wldgen.stucture;

import world.Chunk;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.function.Function;

public class StructuresGenerationManager {
    static List<StructureGeneration> structures = new ArrayList<>();

    public static StructureGeneration FORTRESS = register(5, 2, Fortress::generateCompoundStructure, 5);

    public static StructureGeneration register(int spacing, int separation, Function<Random, GeneratedCompoundStructure> action, int chunkRadiusToCheck) {
        StructureGeneration gen = new StructureGeneration(spacing, separation, action, chunkRadiusToCheck);
        structures.add(gen);
        return gen;
    }
    public static void generateStructuresInChunk(Chunk chunk) {
        Point chunkPos = new Point(chunk.chunkX, chunk.chunkY);
        for (StructureGeneration generator : structures) {
            StructurePlacement placement;
            boolean wasGenerated = generator.isRegionOfChunkAlreadyGenerated(chunk);
            placement = !wasGenerated ? generator.generatePlacement(chunkPos, chunk.getWorld().seed) : chunk.getWorld().getPlacementOfGeneratorInChunk(generator, chunk);
            if (placement != null && !wasGenerated) {
                placement.applyChunksAffected(chunk.getWorld());
                System.out.println("size" + placement.structure.pieces.size());
            }

            int startChX = chunk.chunkX - generator.chunksRadiusToCheck;
            int startChY = chunk.chunkY - generator.chunksRadiusToCheck;
            for (int x = startChX; x < startChX + generator.chunksRadiusToCheck*2; x++) {
                for (int y = startChY; y < startChY + generator.chunksRadiusToCheck*2; y++) {
                    Point ch1Pos = new Point(x, y);
                    if (generator.areChunksInSameRegion(chunkPos, ch1Pos)) continue;
                    boolean wasGenerated1 = generator.isRegionOfChunkAlreadyGenerated(ch1Pos);
                    StructurePlacement placement1 = !wasGenerated1 ? generator.generatePlacement(ch1Pos, chunk.getWorld().seed) : chunk.getWorld().getPlacementOfGeneratorInChunk(generator, ch1Pos);
                    if (placement1 == null) continue;
                    if (!wasGenerated1) placement1.applyChunksAffected(chunk.getWorld());
                }
            }
        }
        List<StructurePlacement> list = chunk.getWorld().structuresToGenerate.get(chunkPos);
        if (list != null) {
            if (!list.isEmpty()) {
                for (StructurePlacement placement : list) {
                    placement.postProcess(chunk);
                }
            }
        }
        chunk.getWorld().structuresToGenerate.remove(chunkPos);
    }
}
