package items;

import tiles.Tile;

public class TileItem<T extends Tile> extends Item {

    public T tile;

    public TileItem(String nameId, T tile, Item.Properties properties) {
        super(nameId, properties);
        this.tile = tile;
    }
}
