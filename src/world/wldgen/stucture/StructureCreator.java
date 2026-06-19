package world.wldgen.stucture;

import main.GamePanel;
import main.Registry;
import tiles.Tile;
import tiles.tile_entities.TileEntity;
import world.ChunkStorage;
import world.World;

import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class StructureCreator {



    public static StructurePiece capture(World world, int startX, int startY, int endX, int endY, int layers) {
        endX++;
        endY++;

        int minX = Math.min(startX, endX);
        int minY = Math.min(startY, endY);
        int width = Math.abs(endX - startX);
        int height = Math.abs(endY - startY);
        StructurePiece s = new StructurePiece(width, height, layers);
        for (int layer = 0; layer < layers; layer++)
            for (int y = 0; y < height; y++)
                for (int x = 0; x < width; x++) {
                    Tile tile = world.getTile(minX + x, minY + y, layer);
                    s.tiles[layer][y][x] = Registry.getTileId(Registry.getTileName(tile));
                    s.metas[layer][y][x] = world.getTileMeta(minX + x, minY + y, layer);
                }
        s.tileEntities = world.getTileEntitiesIn(new Point(minX, minY), new Point(minX+width, minY+height)).stream().map(TileEntity::copy).toList();
        System.out.println(s.tileEntities.size());
        s.tileEntities.forEach(te -> {
            te.posX -= minX;
            te.posY -= minY;
        });
        return s;
    }

    public void place(StructurePiece structure, World world, int startX, int startY) {
        for (int layer = 0; layer < structure.layers; layer++)
            for (int y = 0; y < structure.height; y++)
                for (int x = 0; x < structure.width; x++) {
                    Tile tile = Registry.getTile(Registry.getTileName(structure.tiles[layer][y][x]));
                    world.setTile(startX + x, startY + y, layer, tile);
                    world.setMeta(startX + x, startY + y, layer, structure.metas[layer][y][x]);
                }
        List<TileEntity> teList = structure.tileEntities.stream().map(TileEntity::copy).toList();
        teList.forEach(te -> {
            te.posX += startX;
            te.posY += startY;
            te.world = world;
            te.chunk = world.getChunkIn(te.posX, te.posY);
        });
        world.addTileEntities(teList);

    }

    public static void save(StructurePiece structure, String path) throws IOException {
        try (DataOutputStream dos = new DataOutputStream(
                new FileOutputStream(path + ".str"))) {
            dos.writeInt(structure.width);
            dos.writeInt(structure.height);
            dos.writeInt(structure.layers);
            for (int layer = 0; layer < structure.layers; layer++)
                for (int y = 0; y < structure.height; y++)
                    for (int x = 0; x < structure.width; x++) {
                        dos.writeInt(structure.tiles[layer][y][x]);
                        dos.writeInt(structure.metas[layer][y][x]);
                    }
            var tileEntities = structure.tileEntities;
            dos.writeInt(tileEntities.size());
            for (TileEntity te : tileEntities) {
                dos.writeUTF(te.getType());
                te.save(dos);
            }
        }
    }

    public static StructurePiece load(String path) {
        try (DataInputStream dis = new DataInputStream(
                Objects.requireNonNull(StructurePiece.class.getClassLoader().getResourceAsStream(path + ".str")))) {
            int width  = dis.readInt();
            int height = dis.readInt();
            int layers = dis.readInt();
            StructurePiece s = new StructurePiece(width, height, layers);
            for (int layer = 0; layer < layers; layer++)
                for (int y = 0; y < height; y++)
                    for (int x = 0; x < width; x++) {
                        s.tiles[layer][y][x] = dis.readInt();
                        s.metas[layer][y][x] = dis.readInt();
                    }
            int tileEntitiesSize = dis.readInt();
            for (int i = 0; i < tileEntitiesSize; i++) {
                String type = dis.readUTF();
                TileEntity te = ChunkStorage.createTileEntity(type, new World(new GamePanel()));
                te.load(dis);
                s.tileEntities.add(te);
            }

            return s;
        } catch (IOException e) {
            System.out.println(e);
        }
        return null;
    }


}
