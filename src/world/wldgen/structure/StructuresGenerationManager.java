package world.wldgen.structure;

import world.Chunk;

import java.awt.*;
import java.util.*;
import java.util.List;
import java.util.function.Function;

public class StructuresGenerationManager {
    static List<StructureGeneration> structures = new ArrayList<>();

    public static StructureGeneration FORTRESS = register(20, 5, Fortress::generateCompoundStructure, 5, "fortress");
    public static StructureGeneration SHACK = register(12, 2, Shack::generateCompoundStructure, 1, "shack");
    public static StructureGeneration RED_FORTRESS = register(22, 6, RedFortress::generateCompoundStructure, 6, "red_fortress");

    public static StructureGeneration register(int spacing, int separation, Function<Random, GeneratedCompoundStructure> action, int chunkRadiusToCheck, String name) {
        StructureGeneration gen = new StructureGeneration(spacing, separation, action, chunkRadiusToCheck, name);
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
                //System.out.println("list size: " + list.size() + ", " + list.getFirst().getName());
                for (StructurePlacement placement : list) {
                    placement.postProcess(chunk);
                    //System.out.println("post process");
                }
            }
        }

        chunk.getWorld().structuresToGenerate.remove(chunkPos);
    }
}
