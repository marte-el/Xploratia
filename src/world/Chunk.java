package world;

import entity.Entity;
import entity.EntityType;
import entity.Node;
import entity.Skeleton;
import main.GamePanel;
import main.Registry;
import tiles.*;
import tiles.states.TileStatesProperties;
import tiles.states.models.TileModels;
import tiles.tags.TileTags;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.Serializable;
import java.util.Arrays;

public class Chunk implements Serializable {
    public int chunkX;
    public int chunkY;
    public static final int defaultSize = 32;
    public int width;
    public int height;
    int layers;
    GamePanel gp;
    public int[] palette;
    public int[] blockData;
    public BufferedImage buffer, backBuffer;
    public boolean dirty = false;
    public boolean dirtySave = false;
    public int[] blockMeta;
    public EntityManager eManager;
    public TileEntityManager tileEntityManager;
    public Node[] node;
    World world;

    public World getWorld() {
        return world;
    }

    public void setDirty() {
        if (!this.dirty) {
            this.dirty = true;
            //world.addChunkTask(this::rebuildChunksThread);
        }
    }

    public Chunk(int chunkX, int chunkY, int width, int height, int layers, int[] palette, int[] blockData, int[] blockMeta, GamePanel gp) {
        this.gp = gp;
        this.world = gp.world;
        this.chunkX = chunkX;
        this.chunkY = chunkY;
        this.width = width;
        this.height = height;
        this.layers = layers;
        this.palette = palette;
        this.blockData = blockData;
        this.buffer = new BufferedImage(width * GamePanel.tileSize, height * GamePanel.tileSize, BufferedImage.TYPE_INT_ARGB);
        this.backBuffer = null;
        this.blockMeta = blockMeta;
        node = new Node[width*height];
        createNodes();
        this.eManager = new EntityManager(world, this);
        this.tileEntityManager = new TileEntityManager(this);
    }

    public void draw(Graphics2D g2, int camX, int camY) {
        int screenX = chunkX * width * GamePanel.tileSize - camX;
        int screenY = chunkY * height * GamePanel.tileSize - camY;
        g2.drawImage(buffer, screenX, screenY, null);

        if (buffer == null) return;
        // Si el chunk está visible
        if (screenX + buffer.getWidth() < 0 || screenY + buffer.getHeight() < 0 ||
                screenX > GamePanel.screenWidth || screenY > GamePanel.screenHeight) return;
        g2.drawImage(buffer, screenX, screenY, null);

    }


    public void addEntity(Entity e) {
        this.eManager.addEntity(e);
    }

    public void rebuild() {
        updateNodes();
        if (backBuffer == null) {
            backBuffer = new BufferedImage(
                    width * GamePanel.tileSize,
                    height * GamePanel.tileSize,
                    BufferedImage.TYPE_INT_ARGB
            );
        }
        Graphics2D bg2 = backBuffer.createGraphics();
        if (buffer == null) buffer = new BufferedImage(width * GamePanel.tileSize, height * GamePanel.tileSize, BufferedImage.TYPE_INT_ARGB);

        bg2.setComposite(AlphaComposite.Clear);
        bg2.fillRect(0, 0, buffer.getWidth(), buffer.getHeight());
        bg2.setComposite(AlphaComposite.SrcOver);

        for (int l = 0; l < layers; l++) {
            if (l == 1) {
                bg2.setColor(new Color(40, 40, 40, 45));
                bg2.fillRect(0, 0, defaultSize*GamePanel.tileSize, defaultSize*GamePanel.tileSize);
            }
            for (int y = 0; y < height; y++) {
                for (int x = 0; x < width; x++) {
                    int id = getTileId(x,y,l);
                    int meta = getBlockMeta(x,y,l);
                    BufferedImage img = TileModels.getImage(id, meta);
                    bg2.drawImage(img, x* GamePanel.tileSize, y* GamePanel.tileSize, null);

                }
            }
        }

        bg2.dispose();


        // Swap atòmic
        BufferedImage temp = buffer;
        buffer = backBuffer;
        backBuffer = temp;

        dirtySave = true;
        dirty = false;
    }



    public int getTileId(int x, int y, int layer) {
        int index = getIndex(x, y, layer);
        return palette[blockData[index]];
    }

    public String getTileName(int x, int y, int layer) {
        return Registry.getTileName(getTileId(x, y, layer));
    }

    public <T extends Tile> T getTile(int x, int y, int layer) {
        return Registry.getTile(getTileName(x, y, layer));
    }

    public int getBlockMeta(int x, int y, int layer) {
        int index = layer * (width * height) + y * width + x;
        return blockMeta[index];
    }

    public void setTile(int x, int y, int layer, String name) {
        int index = getIndex(x, y, layer);
        int tileId = Registry.getTileId(name);
        for (int i = 0; i < palette.length; i++) {
            if (palette[i] == tileId) {
                blockData[index] = i;
                setDirty();
                dirtySave = true;
                return;
            }
        }

        int[] newPalette = Arrays.copyOf(palette, palette.length + 1);
        newPalette[palette.length] = tileId;
        palette = newPalette;
        blockData[index] = palette.length - 1;
        dirtySave = true;
        if (layer == 1) {
            updateNodeAt(x + chunkX*defaultSize, y + chunkY*defaultSize);
        }
        setDirty();
    }
    public void setGenerateTile(int x, int y, int layer, String name) {
        int index = getIndex(x, y, layer);
        int tileId = Registry.getTileId(name);
        for (int i = 0; i < palette.length; i++) {
            if (palette[i] == tileId) {
                blockData[index] = i;
                return;
            }
        }

        int[] newPalette = Arrays.copyOf(palette, palette.length + 1);
        newPalette[palette.length] = tileId;
        palette = newPalette;
        blockData[index] = palette.length - 1;
    }
    public void setGenerateMeta(int x, int y, int layer, int meta) {
        int index = getIndex(x, y, layer);
        blockMeta[index] = meta;
    }

    public void setMeta(int x, int y, int layer, int meta) {
        int index = getIndex(x, y, layer);
        blockMeta[index] = meta;
        setDirty();
        this.dirtySave = true;
        if (layer == 1) {
            updateNodeAt(x + chunkX*defaultSize, y + chunkY*defaultSize);
        }
    }

    public int getIndex(int x, int y, int layer) {
        return layer * (width * height) + y * width + x;
    }

    public void removeTile(int x, int y, int layer) {
        setTile(x, y, layer, "air");
    }

    public void update() {
        eManager.update();
        tileEntityManager.update();
    }
    public  <T extends Tile> void updateGenerated() {
        for (int l = 0; l<layers; l++){
            for (int y = 0; y<height; y++) {
                for (int x = 0; x<width; x++) {
                    T t = getTile(x, y, l);
                    if (null != t) {
                        if (!t.hasTag(TileTags.NEEDS_UPDATE_ON_GENERATE)) continue;
                        int newX = chunkX*width+x;
                        int newY = chunkY*height+y;
                        t.update(world, newX, newY, l);
                    }
                }
            }
        }
        updateNodes();
    }

    public boolean isVisible() {
        return world.loadedChunks.contains(this);
    }

    private void createNodes() {
        for (int i = 0; i < node.length; i++) {
            node[i] = new Node(gp);
            node[i].worldX = chunkX * width + i % width;
            node[i].worldY = chunkY * height + Math.floorDiv(i, height);
        }
    }

    public <T extends Tile> void updateNodes() {
        for (Node n : node) {
            T tile = gp.world.getTile(n.worldX, n.worldY, 1);
            int meta = gp.world.getTileMeta(n.worldX, n.worldY, 1);
            boolean collision = tile.collision;
            if (tile.dynamic) {
                collision = !((Boolean) TileModels.getModel(tile).getState(meta).getValue(TileStatesProperties.OPEN));
            }
            n.solid = collision;
        }
    }

    public Node getNodeAt(int x, int y) {
        int localX = x - chunkX * width;
        int localY = y - chunkY * height;
        if (localX < 0 || localX >= width || localY < 0 || localY >= height) return null;
        return node[localY * width + localX];
    }

    public <T extends Tile> void updateNodeAt(int x, int y) {
        Node n = getNodeAt(x, y);
        T tile = gp.world.getTile(n.worldX, n.worldY, 1);
        int meta = gp.world.getTileMeta(n.worldX, n.worldY, 1);
        boolean collision = tile.collision;
        if (tile.dynamic) {
            collision = !((Boolean) TileModels.getModel(tile).getState(meta).getValue(TileStatesProperties.OPEN));
        }
        n.solid = collision;
    }

    public static int getLocalCoordinate(int coordinate) {
        return ((coordinate % 32) + 32) % 32;
    }
    public static int getChunkPos(int coordinate) {
        return Math.floorDiv(coordinate, defaultSize);
    }
}


