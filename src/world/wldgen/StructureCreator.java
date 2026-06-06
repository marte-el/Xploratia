package world.wldgen;

import main.Registry;
import tiles.Tile;
import world.World;

import java.io.*;

public class StructureCreator {



    public static Structure capture(World world, int startX, int startY, int endX, int endY, int layers) {
        endX++;
        endY++;
        int minX = Math.min(startX, endX);
        int minY = Math.min(startY, endY);
        int width = Math.abs(endX - startX);
        int height = Math.abs(endY - startY);
        Structure s = new Structure(width, height, layers);
        for (int layer = 0; layer < layers; layer++)
            for (int y = 0; y < height; y++)
                for (int x = 0; x < width; x++) {
                    Tile tile = world.getTile(minX + x, minY + y, layer);
                    s.tiles[layer][y][x] = Registry.getTileId(Registry.getTileName(tile));
                    s.metas[layer][y][x] = world.getTileMeta(minX + x, minY + y, layer);
                }
        return s;
    }

    public void place(Structure structure, World world, int startX, int startY) {
        for (int layer = 0; layer < structure.layers; layer++)
            for (int y = 0; y < structure.height; y++)
                for (int x = 0; x < structure.width; x++) {
                    Tile tile = Registry.getTile(Registry.getTileName(structure.tiles[layer][y][x]));
                    world.setTile(startX + x, startY + y, layer, tile);
                    world.setMeta(startX + x, startY + y, layer, structure.metas[layer][y][x]);
                }
    }

    public static void save(Structure structure, String path) throws IOException {
        try (DataOutputStream dos = new DataOutputStream(
                new FileOutputStream(path))) {
            dos.writeInt(structure.width);
            dos.writeInt(structure.height);
            dos.writeInt(structure.layers);
            for (int layer = 0; layer < structure.layers; layer++)
                for (int y = 0; y < structure.height; y++)
                    for (int x = 0; x < structure.width; x++) {
                        dos.writeInt(structure.tiles[layer][y][x]);
                        dos.writeInt(structure.metas[layer][y][x]);
                    }
            System.out.println("saved successfully");
        }
    }

    public static Structure load(String path) throws IOException {
        try (DataInputStream dis = new DataInputStream(
                new FileInputStream(path))) {
            int width  = dis.readInt();
            int height = dis.readInt();
            int layers = dis.readInt();
            Structure s = new Structure(width, height, layers);
            for (int layer = 0; layer < layers; layer++)
                for (int y = 0; y < height; y++)
                    for (int x = 0; x < width; x++) {
                        s.tiles[layer][y][x] = dis.readInt();
                        s.metas[layer][y][x] = dis.readInt();
                    }
            return s;
        }
    }


}
