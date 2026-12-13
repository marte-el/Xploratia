package world.wldgen.structure;


import main.CollisionChecker;
import util.Hitbox;
import world.Chunk;
import world.World;

import java.awt.*;
import java.util.*;
import java.util.List;

public class StructurePlacement {
    int tileX, tileY;
    GeneratedCompoundStructure structure;
    StructureGeneration generator;

    public StructureGeneration getGenerator() {
        return generator;
    }

    public String getName() {
        return generator.name;
    }

    public StructurePlacement(int tileX, int tileY, GeneratedCompoundStructure structure, StructureGeneration generator) {
        this.tileX = tileX;
        this.tileY = tileY;
        this.structure = structure;
        this.generator = generator;
    }

    void applyChunksAffected(World wld) {
        Set<Point> chunksAffected = new HashSet<>();
        chunksAffected.add(new Point(Chunk.getChunkPos(tileX), Chunk.getChunkPos(tileY)));
        for (Map.Entry<Point, ConnectedStructurePiece> piece : structure.pieces.entrySet()) {
            Hitbox boundingBox = piece.getValue().boundingBox;
            Hitbox copy = new Hitbox();
            copy.setRelativePos(boundingBox.x + tileX, boundingBox.y + tileY);
            copy.setSize(boundingBox.width, boundingBox.height);
            chunksAffected.addAll(CollisionChecker.getChunksIntersectingWithBoundingBox(copy));
        }
        for (Point p : chunksAffected) {
            if (wld.structuresToGenerate.get(p) != null) {
                wld.structuresToGenerate.get(p).add(this);
            } else {
                List<StructurePlacement> list = new ArrayList<>();
                list.add(this);
                wld.structuresToGenerate.put(p, list);
                System.out.println(generator.name + " " + p.x + " " + p.y);
            }
        }

    }

    public void postProcess(Chunk chunk) {
        Hitbox chunkBoundingBox = new Hitbox();
        chunkBoundingBox.setSize(Chunk.defaultSize, Chunk.defaultSize);
        chunkBoundingBox.setRelativePos(chunk.chunkX * Chunk.defaultSize, chunk.chunkY * Chunk.defaultSize);
        for (Map.Entry<Point, ConnectedStructurePiece> entry : structure.pieces.entrySet()) {
            Point structureOffset = entry.getKey();
            ConnectedStructurePiece piece = entry.getValue();

            int pieceWorldX = tileX + structureOffset.x;
            int pieceWorldY = tileY + structureOffset.y;

            Hitbox pieceWorldBox = new Hitbox();
            pieceWorldBox.setSize(piece.boundingBox.width, piece.boundingBox.height);
            pieceWorldBox.setRelativePos(pieceWorldX, pieceWorldY);
            /*System.out.println("piece x/y" + pieceWorldX + " " + pieceWorldY);
            System.out.println("chunk x/y" + chunk.chunkX + " " + chunk.chunkY);
            System.out.println(CollisionChecker.boundingBoxesIntersecting(chunkBoundingBox, pieceWorldBox));*/

            if (CollisionChecker.boundingBoxesIntersecting(chunkBoundingBox, pieceWorldBox)) {
                Point relativePos = new Point(
                        pieceWorldX - chunk.chunkX * Chunk.defaultSize,
                        pieceWorldY - chunk.chunkY * Chunk.defaultSize
                );
                piece.postProcess(chunk, relativePos);
            }

        }
    }

}
