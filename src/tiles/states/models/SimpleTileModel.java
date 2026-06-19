package tiles.states.models;

import main.GamePanel;
import main.Registry;
import tiles.Tile;
import tiles.states.TileStateContext;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class SimpleTileModel implements Model {

    private final Map<Integer, TileStateContext> stateByMeta;
    private final BufferedImage image;
    private final Tile tile;

    public SimpleTileModel(Tile tile, String name) {
        this.tile = tile;
        this.image = loadImage(name);
        stateByMeta = new HashMap<>();
        TileStateContext ctx = new TileStateContext(tile);
        stateByMeta.put(0, ctx);
    }

    @Override
    public TileStateContext getState(int meta) {
        return stateByMeta.get(0);
    }

    @Override
    public int getMeta(TileStateContext ctx) {
        return 0;
    }

    @Override
    public boolean hasFacing() {
        return false;
    }

    @Override
    public BufferedImage getImage(TileStateContext ctx) {
        return image;
    }

    public Tile getTile() {
        return tile;
    }

    private BufferedImage loadImage(String name) {
        if (Objects.equals(name, "air")) {
            return null;
        }
        String tileName = Registry.getTileName(tile);
        if (name == null) {
            System.err.println("TileModel [" + tileName + "]: imageName es null");
            return null;
        }

        String path = "tiles/" + name + ".png";
        InputStream is = TileModel.class.getClassLoader().getResourceAsStream(path);

        if (is == null) {
            System.err.println("TileModel [" + tileName + "]: resource not found → " + path);
            return null;
        }
        BufferedImage raw;
        try {
            raw = ImageIO.read(is);
            if (raw == null) return null;

        } catch (Exception e) {
            System.out.println("Can't find model");
            return null;
        }
        BufferedImage scaled = new BufferedImage(GamePanel.tileSize, GamePanel.tileSize, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = scaled.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        g.drawImage(raw, 0, 0, GamePanel.tileSize, GamePanel.tileSize, null);
        g.dispose();
        return scaled;
    }
}