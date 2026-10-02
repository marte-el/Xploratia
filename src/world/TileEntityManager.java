package world;

import tiles.tile_entities.TileEntity;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.stream.Collectors;

public class TileEntityManager {

    public Chunk chunk;
    public List<TileEntity> tileEntities = new CopyOnWriteArrayList<>();

    public TileEntityManager(Chunk chunk) {
        this.chunk = chunk;
    }

    public void update() {
        tileEntities.forEach(TileEntity::update);
    }

    public <T extends TileEntity> void addTileEntity(T tileEntity) {
        tileEntities.add(tileEntity);
    }

    public <T extends TileEntity> void addTileEntities(List<T> list) {
        tileEntities.addAll(list);
    }

    public <T extends TileEntity> void removeTileEntity(T tileEntity) {
        tileEntities.remove(tileEntity);
    }

    public void removeTileEntityAt(int tx, int ty, int layer) {
        tileEntities.removeIf(te -> te.posX == tx && te.posY == ty && te.layer == layer);
    }

    public List<TileEntity> getTileEntitiesIn(Point p1, Point p2) {
        int leftBorder = Math.min(p1.x, p2.x);
        int rightBorder = Math.max(p1.x, p2.x);
        int topBorder = Math.min(p1.y, p2.y);
        int bottomBorder = Math.max(p1.y, p2.y);

        return tileEntities.stream().filter(te -> te.posX >= leftBorder && te.posY >= topBorder && te.posX <= rightBorder && te.posY <= bottomBorder).toList();
    }

    public List<TileEntity> getTileEntities() {
        return tileEntities;
    }

    public <T extends TileEntity> List<T> getTileEntitiesOfType(Class<T> type) {
        return tileEntities.stream()
                .filter(type::isInstance)
                .map(type::cast)
                .collect(Collectors.toList());
    }
    @SuppressWarnings("unchecked")
    public <T extends TileEntity> T getTileEntityAt(int tx, int ty, int layer) {
        return (T) tileEntities.stream()
                .filter(te -> te.posX == tx && te.posY == ty && te.layer == layer)
                .findFirst()
                .orElse(null);
    }
}
