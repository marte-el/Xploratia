package world.wldgen.structure;

import main.Registry;
import tiles.Tile;
import tiles.states.TileStateContext;
import tiles.states.TileStatesProperties;
import tiles.states.models.Model;
import tiles.states.models.TileModels;
import tiles.states.property_enums.FacingDir;
import tiles.tile_entities.TileEntity;
import util.Hitbox;
import world.World;

import java.util.ArrayList;
import java.util.List;

public class StructurePiece {
    public final int width, height, layers;
    public final int[][][] tiles;
    public final int[][][] metas;
    public List<TileEntity> tileEntities = new ArrayList<>();
    public Hitbox boundingBox = new Hitbox();

    public StructurePiece(int width, int height, int layers) {
        this.width = width;
        this.height = height;
        this.layers = layers;
        this.tiles = new int[layers][height][width];
        this.metas = new int[layers][height][width];
        boundingBox.setSize(width, height);
    }


    public void place(World world, int startX, int startY) {
        StructurePiece newStr = this;
        for (int layer = 0; layer < newStr.layers; layer++)
            for (int y = 0; y < newStr.height; y++)
                for (int x = 0; x < newStr.width; x++) {
                    Tile tile = Registry.getTile(Registry.getTileName(newStr.tiles[layer][y][x]));
                    world.setTile(startX + x, startY + y, layer, tile);
                    world.setMeta(startX + x, startY + y, layer, newStr.metas[layer][y][x]);
                }
        List<TileEntity> teList = newStr.tileEntities.stream().map(TileEntity::copy).toList();
        teList.forEach(te -> {
            te.posX += startX;
            te.posY += startY;
            te.world = world;
            te.chunk = world.getChunkIn(te.posX, te.posY);
        });
        world.addTileEntities(teList);
    }

    public StructurePiece rotate90() {
        StructurePiece rotated = new StructurePiece(height, width, layers);
        for (int layer = 0; layer < layers; layer++)
            for (int y = 0; y < height; y++)
                for (int x = 0; x < width; x++) {
                    rotated.tiles[layer][x][height - 1 - y] = tiles[layer][y][x];
                    Model model = TileModels.getModel(Registry.getTile(Registry.getTileName(tiles[layer][y][x])));
                    if (!model.hasFacing()){
                        rotated.metas[layer][x][height - 1 - y] = metas[layer][y][x];
                    } else {
                        int meta = metas[layer][y][x];
                        TileStateContext ctx = model.getState(meta);
                        FacingDir facing = ctx.getValue(TileStatesProperties.FACING);
                        FacingDir newFacing = FacingDir.rotate90ClockWay(facing);
                        ctx.setValue(TileStatesProperties.FACING, newFacing);
                        rotated.metas[layer][x][height - 1 - y] = model.getMeta(ctx);
                    }
                }
        for (TileEntity te : tileEntities) {
            TileEntity teCopy = te.copy();
            int newX = height - 1 - te.posY;
            int newY = te.posX;
            teCopy.posX = newX;
            teCopy.posY = newY;
            rotated.tileEntities.add(teCopy);
        }
        return rotated;
    }
    public StructurePiece rotate(int times) {
        StructurePiece s = this;
        for (int i = 0; i < times % 4; i++) s = s.rotate90();
        return s;
    }

    public ConnectedStructurePiece toConnected(List<PossibleStructureConnection> list) {
        ConnectedStructurePiece connected = new ConnectedStructurePiece(width, height, layers, list);

        // Copiar tiles y metas (copiar fila por fila)
        for (int layer = 0; layer < this.layers; layer++) {
            for (int y = 0; y < this.height; y++) {
                System.arraycopy(this.tiles[layer][y], 0, connected.tiles[layer][y], 0, this.width);
                System.arraycopy(this.metas[layer][y], 0, connected.metas[layer][y], 0, this.width);
            }
        }

        // Copiar tile entities
        connected.tileEntities = this.tileEntities.stream().map(TileEntity::copy).toList();

        return connected;
    }


}
