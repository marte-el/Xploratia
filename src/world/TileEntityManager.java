package world;

import tiles.tile_entities.TileEntity;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class TileEntityManager {

    public Chunk chunk;
    public List<TileEntity> tileEntities = new ArrayList<>();

    public TileEntityManager(Chunk chunk) {
        this.chunk = chunk;
    }

    public void update() {
        tileEntities.forEach(TileEntity::update);
    }

    public <T extends TileEntity> void addTileEntity(T tileEntity) {
        tileEntities.add(tileEntity);
    }

    public <T extends TileEntity> void removeTileEntity(T tileEntity) {
        tileEntities.remove(tileEntity);
    }

    public void removeTileEntityAt(int tx, int ty, int layer) {
        tileEntities.removeIf(te -> te.posX == tx && te.posY == ty && te.layer == layer);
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
