package tiles.states.models;

import tiles.states.TileStateContext;

import java.awt.image.BufferedImage;

public interface Model {
    BufferedImage getImage(TileStateContext ctx);
    TileStateContext getState(int meta);
    int getMeta(TileStateContext ctx);
    boolean hasFacing();
}
