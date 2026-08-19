package tiles.tags;

import tiles.Tile;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class TileTag {

    public List<Tile> tiles = new ArrayList<>();

    public TileTag() {

    }

    public void addTile(Tile... tile) {
        tiles.addAll(Arrays.asList(tile));
    }

    public boolean hasTile(Tile tile) {
        for (Tile t : tiles) {
            if (t == tile) return true;
        }
        return false;
    }

}
