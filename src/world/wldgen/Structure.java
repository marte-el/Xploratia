package world.wldgen;

import main.Registry;
import tiles.Tile;
import world.World;

public class Structure {

    public final int width, height, layers;
    public final int[][][] tiles;
    public final int[][][] metas;

    public Structure(int width, int height, int layers) {
        this.width = width;
        this.height = height;
        this.layers = layers;
        this.tiles = new int[layers][height][width];
        this.metas = new int[layers][height][width];
    }

    public void place(World world, int startX, int startY) {
        for (int layer = 0; layer < layers; layer++)
            for (int y = 0; y < height; y++)
                for (int x = 0; x < width; x++) {
                    Tile tile = Registry.getTile(Registry.getTileName(tiles[layer][y][x]));
                    world.setTile(startX + x, startY + y, layer, tile);
                    world.setMeta(startX + x, startY + y, layer, metas[layer][y][x]);
                }
    }

}
