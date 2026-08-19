package tiles.states.models;

import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.List;

import com.google.gson.stream.JsonReader;
import main.GamePanel;
import main.Registry;
import tiles.Tile;
import tiles.states.property_enums.FacingDir;
import tiles.states.TileStateContext;
import util.BiMap;
import tiles.states.Property;
import tiles.states.TileStatesProperties;

import javax.imageio.ImageIO;

public class TileModel <T extends Tile> implements Model {


    public final BiMap<Integer, TileStateContext> stateByMeta = new BiMap<>();
    private final Map<TileStateContext, BufferedImage> imageByContext = new HashMap<>();
    public T tile;
    public String name;

    public TileModel(T tile, String name) {
        this.tile = tile;
        this.name = name;
        generateStatesByMeta();
        generateImagesByState();
    }
    @Override
    public TileStateContext getState(int meta) {
        return new TileStateContext(stateByMeta.get(meta & 0xFF));
    }
    @Override
    public BufferedImage getImage(TileStateContext ctx) {
        return imageByContext.get(ctx);
    }
    @Override
    public int getMeta(TileStateContext ctx) {
        for (Map.Entry<Integer, TileStateContext> e : stateByMeta.entrySet()) {
            TileStateContext candidate = e.getValue();
            boolean matches = true;
            for (Property<?> p : tile.possibleStates) {
                if (!candidate.getValue(p).equals(ctx.getValue(p))) {
                    matches = false;
                    break;
                }
            }
            if (matches) return e.getKey();
        }
        throw new IllegalArgumentException("State not found: " + ctx);
    }

    private Map<String, String> getJsonKeyAndValues() {
        Map<String, String> map = new HashMap<>();
        InputStream is = getClass()
                .getClassLoader()
                .getResourceAsStream("tiles/models/" + name + ".json");

        if (is == null) throw new IllegalStateException("File not found");

        try (JsonReader reader = new JsonReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
            reader.beginObject();
            while (reader.hasNext()) {
                String name = reader.nextName();
                String value = reader.nextString();
                map.put(name, value);
            }
            reader.endObject();
            return map;
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private Map<String, String> parseStateKey(String key) {
        Map<String, String> result = new LinkedHashMap<>();
        for (String pair : key.split(",")) {
            String[] kv = pair.split("=");
            result.put(kv[0].trim(), kv[1].trim());
        }
        return result;
    }

    public <V extends Comparable<V>> TileStateContext findState(Property<V> prop, V value, TileStateContext base) {
        for (TileStateContext ctx : stateByMeta.values()) {
            boolean matches = true;
            for (Property<?> p : tile.possibleStates) {
                if (p == prop) {
                    if (!ctx.getValue(p).equals(value)) { matches = false; break; }
                } else {
                    if (!ctx.getValue(p).equals(base.getValue(p))) { matches = false; break; }
                }
            }
            if (matches) return ctx;
        }
        throw new IllegalArgumentException("State not found");
    }

    public boolean hasFacing() {
        for (Property<?> prop : tile.possibleStates) {
            if (prop == TileStatesProperties.FACING) return true;
        }
        return false;
    }

    public boolean isOnlyFacing() {
        for (Property<?> prop : tile.possibleStates) {
            if (prop != TileStatesProperties.FACING) return false;
        }
        return true;
    }

    private String findImagePath(Map<String, String> jsonMap, TileStateContext ctx) {
        if (isOnlyFacing()) return Registry.getTileName(tile);
        for (Map.Entry<String, String> entry : jsonMap.entrySet()) {
            Map<String, String> jsonState = parseStateKey(entry.getKey()); // "open=false,hinge=left" → map

            if (matchesContext(jsonState, ctx)) {
                return entry.getValue();
            }
        }
        return null;
    }

    private boolean matchesContext(Map<String, String> jsonState, TileStateContext ctx) {
        for (Property<?> prop : tile.possibleStates) {
            if (prop != TileStatesProperties.FACING) {
                String jsonValue = jsonState.get(prop.getName());
                String ctxValue = ctx.getValue(prop).toString().toLowerCase();
                if (!ctxValue.equals(jsonValue)) return false;
            }
        }
        return true;
    }

    private void generateImagesByState() {
        List<Property<?>> differentStates = tile.possibleStates;

        for (Map.Entry<Integer, TileStateContext> entry : stateByMeta.entrySet()) {
            TileStateContext ctx = entry.getValue();
            double rotationInRad = 0;
            for (Property<?> prop : differentStates) {
                if (prop == TileStatesProperties.FACING) {
                    FacingDir facing = ctx.getValue(TileStatesProperties.FACING);
                    switch (facing) {
                        case NORTH: break;
                        case EAST: rotationInRad = Math.toRadians(90);  break;
                        case SOUTH: rotationInRad = Math.toRadians(180); break;
                        case WEST: rotationInRad = Math.toRadians(270); break;
                    }
                }
            }

            BufferedImage image = loadImage(findImagePath(getJsonKeyAndValues(), ctx), rotationInRad);
            imageByContext.put(ctx, image);
        }
    }

    private BufferedImage loadImage(String imageName, double rotationInRad) {
        if (imageName == null) {
            System.err.println("TileModel [" + name + "]: imageName es null");
            return null;
        }

        String path = "tiles/" + imageName + ".png";
        InputStream is = TileModel.class.getClassLoader().getResourceAsStream(path);

        if (is == null) {
            System.err.println("TileModel [" + name + "]: resource not found → " + path);
            return null;
        }

        try {
            BufferedImage raw = ImageIO.read(is);
            if (raw == null) return null;
            BufferedImage scaled = new BufferedImage(GamePanel.tileSize, GamePanel.tileSize, BufferedImage.TRANSLUCENT);
            Graphics2D g = scaled.createGraphics();
            AffineTransform at = new AffineTransform();
            if (rotationInRad == 180) {
                at.translate(scaled.getWidth(), scaled.getHeight());
                at.scale(-1, -1);
            }
            else at.rotate(rotationInRad, (double) GamePanel.tileSize /2, (double) GamePanel.tileSize /2);
            g.setTransform(at);
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
            g.drawImage(raw, 0, 0, GamePanel.tileSize, GamePanel.tileSize, null);
            g.dispose();
            return scaled;
        } catch (Exception e) {
            System.err.println("TileModel [" + name + "]: error reading → " + path);
            return null;
        }
    }

    private int getNumOfPossibilities() {
        int r = 1;
        for (Property<?> p : tile.possibleStates) {
            r *= p.getPossibleValues().size();
        }
        return r;
    }

    private void generateStatesByMeta() {
        List<TileStateContext> allStates = new ArrayList<>();
        allStates.add(new TileStateContext(tile));

        for (Property<?> prop : tile.possibleStates) {
            allStates = expandWildcard(allStates, prop);
        }

        for (int i = 0; i < allStates.size(); i++) {
            stateByMeta.put(i, allStates.get(i));
        }
    }
    @SuppressWarnings("unchecked")
    private <V extends Comparable<V>> List<TileStateContext> expandWildcard(
            List<TileStateContext> current, Property<?> prop) {
        return expand(current, (Property<V>) prop);
    }

    private <V extends Comparable<V>> List<TileStateContext> expand(
            List<TileStateContext> current, Property<V> prop) {

        List<TileStateContext> expanded = new ArrayList<>();
        for (TileStateContext existing : current) {
            for (V value : prop.getPossibleValues()) {
                TileStateContext newCtx = new TileStateContext(existing);
                newCtx.setValue(prop, value);
                expanded.add(newCtx);
            }
        }
        return expanded;
    }
}