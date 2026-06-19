package tiles.states.models;

import main.GamePanel;
import main.Registry;
import tiles.Tile;
import tiles.states.property_enums.FluidsNeighbors;
import tiles.states.property_enums.SideOrCorner;
import tiles.states.*;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.util.*;
import java.util.List;

public class FluidModel <T extends Tile> implements Model {

    public T fluid;
    public String name;
    public BufferedImage image, grass_side, grass_corner;
    private final Map<TileStateContext, BufferedImage> imageCache = new HashMap<>();


    public FluidModel(T fluid, String name) {
        this.fluid = fluid;
        this.name = name;
        this.image = loadImage(Registry.getTileName(fluid));
        this.grass_side = loadImage("grass_side");
        this.grass_corner = loadImage("grass_corner");
    }

    @Override
    public int getMeta(TileStateContext ctx) {
        int meta = 0;
        int shift = 0;
        for (Property<?> property : fluid.possibleStates) {
            FluidsNeighbors value = ctx.getValue(property);
            meta |= (value.ordinal() << shift);
            shift += bitsNeeded(property);
        }
        return meta;
    }

    @Override
    public boolean hasFacing() {
        return false;
    }

    @Override
    @SuppressWarnings("unchecked")
    public TileStateContext getState(int meta) {
        TileStateContext ctx = new TileStateContext(fluid);
        int shift = 0;
        for (Property<?> property : fluid.possibleStates) {
            int bits = bitsNeeded(property);
            int mask = (1 << bits) - 1;
            int ordinal = (meta >> shift) & mask;
            ctx.setValue((Property<FluidsNeighbors>) property, FluidsNeighbors.values()[ordinal]);
            shift += bits;
        }
        return ctx;
    }

    private int bitsNeeded(Property<?> property) {
        int size = property.getPossibleValues().size();
        return Integer.SIZE - Integer.numberOfLeadingZeros(size - 1);
    }

    @Override
    public BufferedImage getImage(TileStateContext ctx) {
        return imageCache.computeIfAbsent(ctx, this::buildImage);
    }

    @SuppressWarnings("unchecked")
    public BufferedImage buildImage(TileStateContext ctx) {
        List<EnumProperty<FluidsNeighbors>> sides = new ArrayList<>();
        for (Property<?> property : fluid.possibleStates) {
            if (property.getClazz() != FluidsNeighbors.class) continue;
            if (ctx.getValue(property) != FluidsNeighbors.NULL) sides.add((EnumProperty<FluidsNeighbors>) property);
        }
        if (sides.isEmpty()) return this.image;
        Map<Integer, BufferedImage> imageByRotation = new HashMap<>();
        BufferedImage image = new BufferedImage(GamePanel.tileSize, GamePanel.tileSize, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = image.createGraphics();
        g2.drawImage(this.image, 0, 0, null);
        for (EnumProperty<FluidsNeighbors> property : sides) {
            AffineTransform at = new AffineTransform();
            int rotationInRad = 0;
            BufferedImage sideOrCorner;
            SideOrCorner sideOrCornerEnum;
            switch (property.getName()) {
                case "north": {
                    sideOrCornerEnum = SideOrCorner.SIDE;
                    break;
                }
                case "east": {
                    rotationInRad = 90;
                    sideOrCornerEnum = SideOrCorner.SIDE;
                    break;
                }
                case "south": {
                    rotationInRad = 180;
                    sideOrCornerEnum = SideOrCorner.SIDE;
                    break;
                }
                case "west": {
                    rotationInRad = 270;
                    sideOrCornerEnum = SideOrCorner.SIDE;
                    break;
                }
                case "north_east": {
                    sideOrCornerEnum = SideOrCorner.CORNER;
                    break;
                }
                case "south_east": {
                    rotationInRad = 90;
                    sideOrCornerEnum = SideOrCorner.CORNER;
                    break;
                }
                case "south_west": {
                    rotationInRad = 180;
                    sideOrCornerEnum = SideOrCorner.CORNER;
                    break;
                }
                case "north_west": {
                    rotationInRad = 270;
                    sideOrCornerEnum = SideOrCorner.CORNER;
                    break;
                }
                default: throw new IllegalStateException("Unexpected value: " + property.getName());
            }
            FluidsNeighbors neighbor = ctx.getValue(property);
            switch (neighbor) {
                case FluidsNeighbors.GRASS: {
                    sideOrCorner = SideOrCorner.CORNER == sideOrCornerEnum ? grass_corner: grass_side;
                    break;
                }
                case FluidsNeighbors.NULL: throw new IllegalStateException("Property: " + property.getName() + ", NULL value leaked");

                default: throw new IllegalStateException("Unexpected value: " + ctx.getValue(property));
            }
            if (sideOrCornerEnum == SideOrCorner.CORNER) imageByRotation.put(rotationInRad, sideOrCorner);
            else {
                if (rotationInRad == 180) {
                    at.translate(sideOrCorner.getWidth(), sideOrCorner.getHeight());
                    at.scale(-1, -1);
                } else
                    at.rotate(Math.toRadians(rotationInRad), (double) GamePanel.tileSize / 2, (double) GamePanel.tileSize / 2);
                g2.setTransform(at);
                g2.drawImage(sideOrCorner, 0, 0, null);
                g2.setTransform(new AffineTransform());
            }
        }
        for (Map.Entry<Integer, BufferedImage> entry : imageByRotation.entrySet()) {
            AffineTransform at = new AffineTransform();
            if (entry.getKey() == 180) {
                at.translate(entry.getValue().getWidth(), entry.getValue().getHeight());
                at.scale(-1, -1);
            } else
                at.rotate(Math.toRadians(entry.getKey()), (double) GamePanel.tileSize / 2, (double) GamePanel.tileSize / 2);
            g2.setTransform(at);
            g2.drawImage(entry.getValue(), 0, 0, null);
            g2.setTransform(new AffineTransform());
        }

        g2.dispose();
        return image;
    }

    private BufferedImage loadImage(String name) {
        if (Objects.equals(name, "air")) {
            return null;
        }
        String tileName = Registry.getTileName(fluid);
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
