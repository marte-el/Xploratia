package world.wldgen.structure;

import main.Registry;
import tiles.Tiles;
import tiles.states.property_enums.FacingDir;
import tiles.tile_entities.TileEntity;
import world.Chunk;

import java.awt.*;
import java.util.List;
import java.util.Objects;

public class ConnectedStructurePiece extends StructurePiece {
    List<PossibleStructureConnection> possibleConnections;

    public ConnectedStructurePiece(int width, int height, int layers, List<PossibleStructureConnection> possibleConnections) {
        super(width, height, layers);
        this.possibleConnections = possibleConnections;
    }

    public ConnectedStructurePiece copy() {
        ConnectedStructurePiece copy = new ConnectedStructurePiece(width, height, layers,
                this.possibleConnections.stream().map(PossibleStructureConnection::copy).toList());

        for (int layer = 0; layer < this.layers; layer++) {
            for (int y = 0; y < this.height; y++) {
                for (int x = 0; x < this.width; x++) {
                    copy.tiles[layer][y][x] = this.tiles[layer][y][x];
                    copy.metas[layer][y][x] = this.metas[layer][y][x];
                }
            }
        }

        copy.tileEntities = this.tileEntities.stream().map(TileEntity::copy).toList();

        return copy;
    }

    public ConnectedStructurePiece setPossibleConnections(PossibleStructureConnection... possibleConnections) {
        this.possibleConnections = List.of(possibleConnections);
        return this;
    }

    @Override
    public ConnectedStructurePiece rotate90() {
        int oldHeight = height;
        StructurePiece rotated = super.rotate90();
        List<PossibleStructureConnection> copiedConnections = this.possibleConnections.stream()
                .map(PossibleStructureConnection::copy)
                .toList();
        ConnectedStructurePiece connectedRotate = rotated.toConnected(copiedConnections);
        connectedRotate.rotateConnections90(oldHeight);
        return connectedRotate;
    }

    @Override
    public ConnectedStructurePiece rotate(int times) {
        ConnectedStructurePiece s = this.copy();
        for (int i = 0; i < times % 4; i++) s = s.rotate90();
        return s;
    }

    private void rotateConnections90(int oldHeight) {
        for (PossibleStructureConnection conn : possibleConnections) {
            int x1 = conn.offset.x;
            int y1 = conn.offset.y;

            int x2;
            int y2;
            if (FacingDir.areSameOrientation(conn.facing, FacingDir.NORTH)) {
                x2 = conn.offset.x + conn.getWidth()-1;
                y2 = conn.offset.y;
            } else {
                x2 = conn.offset.x;
                y2 = conn.offset.y + conn.getWidth()-1;
            }

            int x1R = (oldHeight - 1) - y1;
            int y1R = x1;
            int x2R = (oldHeight - 1) - y2;
            int y2R = x2;

            conn.offset.x = Math.min(x1R, x2R);
            conn.offset.y = Math.min(y1R, y2R);
            conn.facing = FacingDir.rotate90ClockWay(conn.facing);
        }
    }

    public void postProcess(Chunk chunk, Point relativePos) {
        /*System.out.println("relative pos: " + relativePos.x + ", " + relativePos.y);
        System.out.println("chunk pos: " + chunk.chunkX + ", " + chunk.chunkY);*/
        int startX = relativePos.x;
        int startY = relativePos.y;
        for (PossibleStructureConnection conn : possibleConnections) {
            if (conn.hasToFill()) {
                for (int i = 0; i < conn.getWidth(); i++) {
                    if (FacingDir.areSameOrientation(conn.facing, FacingDir.NORTH)) this.tiles[1][conn.offset.y][conn.offset.x + i] = Registry.getTileId(Registry.getTileName(conn.fillTile));
                    else this.tiles[1][conn.offset.y + i][conn.offset.x] = Registry.getTileId(Registry.getTileName(conn.fillTile));
                }
            }
        }

        for (int layer = 0; layer < this.layers; layer++) {
            for (int py = 0; py < this.height; py++) {
                int localY = startY + py;
                if (localY < 0 || localY >= Chunk.defaultSize) continue;

                for (int px = 0; px < this.width; px++) {
                    int localX = startX + px;
                    if (localX < 0 || localX >= Chunk.defaultSize) continue;

                    String tileName = Registry.getTileName(this.tiles[layer][py][px]);
                    if (Objects.equals(tileName, Registry.getTileName(Tiles.AIR))) continue;
                    tileName = Objects.equals(tileName, Registry.getTileName(Tiles.STRUCTURE_VOID)) ? Registry.getTileName(Tiles.AIR) : tileName;
                    chunk.setGenerateTile(localX, localY, layer, tileName);
                    chunk.setGenerateMeta(localX, localY, layer, this.metas[layer][py][px]);
                    //System.out.println("set generated: " + tileName);
                }
            }
        }

        List<TileEntity> teList = this.tileEntities.stream().map(TileEntity::copy).toList();
        teList.forEach(te -> {
            int localTeX = startX + te.posX;
            int localTeY = startY + te.posY;

            if (localTeX >= 0 && localTeX < Chunk.defaultSize && localTeY >= 0 && localTeY < Chunk.defaultSize) {
                te.posX = chunk.chunkX * Chunk.defaultSize + localTeX;
                te.posY = chunk.chunkY * Chunk.defaultSize + localTeY;
                te.world = chunk.getWorld();
                te.chunk = chunk;
                chunk.tileEntityManager.addTileEntity(te);
            }
        }
        );
    }
}
