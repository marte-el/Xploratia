package world;

import HUD.ItemStack;
import entity.Entity;
import entity.EntityType;
import entity.LivingEntity;
import entity.player.Player;
import items.Items;
import main.GamePanel;
import main.Registry;
import tiles.Tile;
import tiles.tile_entities.TileEntity;
import util.Math2;
import world.wldgen.PerlinNoise;
import world.wldgen.TreeGeneration;
import world.wldgen.structure.StructureGeneration;
import world.wldgen.structure.StructurePlacement;
import world.wldgen.structure.StructuresGenerationManager;

import java.awt.*;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.*;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.LinkedBlockingQueue;

public class World {
    GamePanel gp;
    public List<Chunk> chunks = new CopyOnWriteArrayList<>();
    public List<Chunk> loadedChunks = new CopyOnWriteArrayList<>();
    public Map<Point, Chunk> loadedChunksMap = new ConcurrentHashMap<>();
    public long seed;
    public long chestLootTablesSeed;
    int[] defaultPalette = {0, 1, 2, 3, 4};
    public EntitySpawner eSpawner;
    public Thread drawChunksThread;
    public PerlinNoise tileGen;
    public PerlinNoise stoneGen;
    public Player player = new Player(this);
    public ChunkStorage chunkStorage;
    BlockingQueue<Runnable> chunksQueue = new LinkedBlockingQueue<>();
    public Map<Point, List<StructurePlacement>> structuresToGenerate = new HashMap<>();
    public List<Chunk> visibleChunks = new ArrayList<>();
    public Path pathToChunks;
    public String name;

    public String getName() {
        return name;
    }

    public StructurePlacement getPlacementOfGeneratorInChunk(StructureGeneration generator, Chunk chunk) {
        List<StructurePlacement> list = structuresToGenerate.get(new Point(chunk.chunkX, chunk.chunkY));
        if (list == null) return null;
        for (StructurePlacement placement : list) {
            if (placement.getGenerator() == generator) return placement;
        }
        return null;
    }
    public StructurePlacement getPlacementOfGeneratorInChunk(StructureGeneration generator, Point chunkPos) {
        List<StructurePlacement> list = structuresToGenerate.get(chunkPos);
        if (list == null) return null;
        for (StructurePlacement placement : list) {
            if (placement.getGenerator() == generator) return placement;
        }
        return null;
    }

    public World(GamePanel gp, long seed, String dbPath, String name) {
        this.name = name;
        this.gp = gp;
        this.seed = seed;
        this.chestLootTablesSeed = seed * (43939164263L ^ seed);
        tileGen = new PerlinNoise(24, seed ^ 85321104679L);
        stoneGen = new PerlinNoise(12, seed ^ 10715008859L);
        pathToChunks = Path.of(dbPath);
        chunkStorage = new ChunkStorage(dbPath);
        eSpawner = new EntitySpawner(this);
    }
    public World(GamePanel gp) {
        this.gp = gp;
    }

    /*public Chunk generateChunk(int chunkX, int chunkY) {
        int[] data = new int[32 * 32 * 2];
        int[] meta = new int[32 * 32 * 2];
        Chunk chunk = new Chunk(chunkX, chunkY, 32, 32, 2, defaultPalette, data, meta, gp);

        for (int y = 0; y < 32; y++) {
            for (int x = 0; x < 32; x++) {

                chunk.setGenerateTile(x, y, 0, "blue_grass");
            }
        }
        return chunk;
    }*/
    public Chunk generateChunk(int chunkX, int chunkY) {
        int[] data = new int[32 * 32 * 2];
        int[] meta = new int[32 * 32 * 2];
        Chunk chunk = new Chunk(chunkX, chunkY, 32, 32, 2, defaultPalette, data, meta, gp);

        for (int y = 0; y < 32; y++) {
            for (int x = 0; x < 32; x++) {
                int tileX = chunkX * 32 + x;
                int tileY = chunkY * 32 + y;

                double n = tileGen.noise(tileX, tileY);
                double t = stoneGen.noise(tileX, tileY);

                if (n >= -0.2)
                    chunk.setGenerateTile(x, y, 0, "grass");
                else
                    chunk.setGenerateTile(x, y, 0, "water");

                if (n >= -0.2 && t > 0.3)
                    chunk.setGenerateTile(x, y, 1, "stone");
            }
        }
        TreeGeneration.generateTrees(chunk, this);
        StructuresGenerationManager.generateStructuresInChunk(chunk);


        return chunk;
    }



    public void setChunksThread() {
        drawChunksThread = new Thread(() -> {
            ensureLoadedChunksNearby();
            generateOrLoadChunkNearby();
            try {
                while (true) {
                    //setVisibleChunks();
                    Runnable action = chunksQueue.take();
                    long timeMillis = System.currentTimeMillis();
                    action.run();
                    long time = System.currentTimeMillis() - timeMillis;
                    //System.out.println("operation " + time);
                    /*long start = System.currentTimeMillis();

                    ensureLoadedChunksNearby();
                    for (Chunk c : getVisibleChunks()) {
                        if (c.dirty) c.rebuild();
                    }
                    List<Chunk> toRemove = new ArrayList<>();
                    for (Chunk c : chunks) {
                        if (!c.isVisible() && c.dirtySave) {
                            chunkStorage.saveChunk(c);
                            toRemove.add(c);
                        }
                    }
                    chunks.removeAll(toRemove);

                    long elapsed = System.currentTimeMillis() - start;
                    long remaining = 30 - elapsed;

                    if (remaining > 0) {
                        try {
                            Thread.sleep(remaining);
                        } catch (InterruptedException e) {
                            break;
                        }
                    }*/
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
        );
        drawChunksThread.setDaemon(true);
    }

    public <T extends TileEntity> void addTileEntity(T te) {
        Chunk chunk = getChunkIn(te.posX, te.posY);

        if (chunk != null) chunk.tileEntityManager.addTileEntity(te);
    }

    public <T extends TileEntity> void removeTileEntity(T te) {
        Chunk chunk = getChunkIn(te.posX, te.posY);

        if (chunk != null) chunk.tileEntityManager.removeTileEntity(te);
    }

    public List<LivingEntity> getLivingEntitiesIn(Point p1, Point p2) {
        int leftBorder = Math.min(p1.x, p2.x);
        int rightBorder = Math.max(p1.x, p2.x);
        int topBorder = Math.min(p1.y, p2.y);
        int bottomBorder = Math.max(p1.y, p2.y);

        return getLivingEntitiesIn(new Rectangle(leftBorder, topBorder, rightBorder - leftBorder, bottomBorder - topBorder));
    }


    public List<LivingEntity> getLivingEntitiesIn(Rectangle area) {
        int cSize = Chunk.defaultSize;

        int leftBorder = area.x;
        int rightBorder = area.x + area.width;
        int topBorder = area.y;
        int bottomBorder = area.y + area.height;

        int startChunkX = Math.floorDiv(leftBorder, cSize);
        int endChunkX   = Math.floorDiv(rightBorder, cSize);
        int startChunkY = Math.floorDiv(topBorder, cSize);
        int endChunkY   = Math.floorDiv(bottomBorder, cSize);

        List<LivingEntity> result = new ArrayList<>();
        for (int cy = startChunkY; cy <= endChunkY; cy++) {
            for (int cx = startChunkX; cx <= endChunkX; cx++) {
                Chunk chunk = getChunkAt(cx, cy);
                if (chunk != null) {
                    result.addAll(chunk.eManager.getLivingEntities());
                    result.add(player);
                }
            }
        }

        return result.stream()
                .filter(le -> {
                    Point pos = le.getTilePos();
                    return area.contains(pos);
                })
                .toList();
    }


    public List<TileEntity> getTileEntitiesIn(Point p1, Point p2) {
        int cSize = Chunk.defaultSize;

        int leftBorder = Math.min(p1.x, p2.x);
        int rightBorder = Math.max(p1.x, p2.x);
        int topBorder = Math.min(p1.y, p2.y);
        int bottomBorder = Math.max(p1.y, p2.y);

        int startChunkX = Math.floorDiv(leftBorder, cSize);
        int endChunkX   = Math.floorDiv(rightBorder, cSize);
        int startChunkY = Math.floorDiv(topBorder, cSize);
        int endChunkY   = Math.floorDiv(bottomBorder, cSize);

        List<TileEntity> result = new ArrayList<>();
        for (int cy = startChunkY; cy <= endChunkY; cy++) {
            for (int cx = startChunkX; cx <= endChunkX; cx++) {
                Chunk chunk = getChunkAt(cx, cy);
                if (chunk != null) {
                    result.addAll(chunk.tileEntityManager.getTileEntities());
                }
            }
        }

        return result.stream()
                .filter(te -> te.posX >= leftBorder && te.posX <= rightBorder
                        && te.posY >= topBorder  && te.posY <= bottomBorder)
                .toList();
    }

    public void addTileEntities(List<TileEntity> root) {
        for (TileEntity te : root) {
            Chunk chunk = getChunkIn(te.posX, te.posY);
            if (chunk != null) {
                chunk.tileEntityManager.addTileEntity(te);
            }
        }
    }

    public Player getPlayer() {
        return player;
    }

    public void drawChunks(int camX, int camY, Graphics2D g2) {
        for (Chunk c : getVisibleChunks()) {
            if (c.dirty) c.rebuild();
            c.draw(g2, camX, camY);
        }
    }

    public void setMeta(int tileX, int tileY, int layer, int meta) {
        int localX = getLocalCoordinate(tileX);
        int localY = getLocalCoordinate(tileY);

        getChunkIn(tileX, tileY).setMeta(localX, localY, layer, meta);
    }

    public void setTile(int tileX, int tileY, int layer, String name) {
        int localX = getLocalCoordinate(tileX);
        int localY = getLocalCoordinate(tileY);

        getChunkIn(tileX, tileY).setTile(localX, localY, layer, name);
    }

    public void setTile(int tileX, int tileY, int layer, Tile tile) {
        int localX = getLocalCoordinate(tileX);
        int localY = getLocalCoordinate(tileY);

        getChunkIn(tileX, tileY).setTile(localX, localY, layer, Registry.getTileName(tile));
    }

    public void removeTile(int tileX, int tileY, int layer) {
        setTile(tileX, tileY, layer, "air");
    }

    public void spawnEntity(int tileX, int tileY, EntityType type) {
        int worldX = tileX * GamePanel.tileSize;
        int worldY = tileY * GamePanel.tileSize;

        if (gp.world.getChunkIn(tileX, tileY) != null) getChunkIn(tileX, tileY).eManager.spawn(type, worldX, worldY);

    }
    public void spawnItem(int tileX, int tileY, double vx, double vy, ItemStack stack) {
        int worldX = tileX * GamePanel.tileSize;
        int worldY = tileY * GamePanel.tileSize;

        if (gp.world.getChunkIn(tileX, tileY) != null) getChunkIn(tileX, tileY).eManager.spawnItem(worldX, worldY, vx, vy, stack);

    }

    public void removeEntity(Entity entity) {
        for (Chunk c : getVisibleChunks()) {
            if (c.eManager.removeEntity(entity)) return;
        }
    }

    public void addEntity(Entity entity) {
        if (entity == null) return;
        Point tilePos = entity.getTilePos();
        Chunk chunk = getChunkIn(tilePos.x, tilePos.y);
        chunk.addEntity(entity);
    }

    public int getTileId(int tileX, int tileY, int layer) {
        int localX = getLocalCoordinate(tileX);
        int localY = getLocalCoordinate(tileY);
        Chunk ch = getChunkIn(tileX, tileY);
        if (ch == null) return -1;
        return ch.getTileId(localX, localY, layer);
    }

    public String getTileName(int tileX, int tileY, int layer) {
        return Registry.getTileName(getTileId(tileX, tileY, layer));
    }

    public <T extends Tile> T getTile(int tileX, int tileY, int layer) {
        return Registry.getTileById(getTileId(tileX, tileY, layer));
    }

    public <T extends TileEntity> T getTileEntity(int tileX, int tileY, int layer) {
        Chunk chunk = getChunkIn(tileX, tileY);
        return chunk.tileEntityManager.getTileEntityAt(tileX, tileY, layer);
    }

    public int getTileMeta(int tileX, int tileY, int layer) {
        int localX = getLocalCoordinate(tileX);
        int localY = getLocalCoordinate(tileY);

        return getChunkIn(tileX, tileY).getBlockMeta(localX, localY, layer);
    }

    public void updateTile(int tileX, int tileY, int layer) {
        if (getChunkIn(tileX, tileY) == null) return;
        getTile(tileX, tileY, layer).update(this,tileX, tileY, layer);
    }

    public void updateNeighbors(int tileX, int tileY, int layer) {
        int firstX = tileX-1;
        int firstY = tileY-1;
        for (int i = 0; i < 9; i++) {
            if (i == 4) i++;
            int x = firstX + (i % 3);
            int y = firstY + (int) (double) (i / 3);
            if (getChunkIn(x, y) == null) continue;
            getTile(x, y, layer).update(this, x, y, layer);
        }
    }

    public static int getLocalCoordinate(int coordinate) {
        return ((coordinate % 32) + 32) % 32;
    }

    public void saveWorld() {
        chunkStorage.saveChunks(chunks);
        chunks.forEach(c -> c.dirtySave = false);
    }

    public WLDType getType() {
        return WLDType.NORMAL;
    }


    /*public void loadChunks(String filepath) {
        try {
            DataInputStream in = new DataInputStream(new FileInputStream(filepath));

            version = in.readInt();
            int chunkCount = in.readInt();

            for (int c = 0; c < chunkCount; c++) {
                int chunkX = in.readInt();
                int chunkY = in.readInt();
                int width = in.readInt();
                int height = in.readInt();
                int layers = in.readInt();

                int paletteSize = in.readInt();
                int[] palette = new int[paletteSize];
                for (int i = 0; i < paletteSize; i++) {
                    palette[i] = in.readInt();
                }

                int[] blockData = new int[width * height * layers];
                for (int i = 0; i < blockData.length; i++) {
                    blockData[i] = in.readInt();
                }

                int[] blockMeta = new int[width * height * layers];
                for (int i = 0; i < blockMeta.length; i++) {
                    blockMeta[i] = in.readInt();
                }

                Chunk chunk = new Chunk(chunkX, chunkY, width, height, layers, palette, blockData, blockMeta, gp);
                chunk.buffer = null;
                chunk.backBuffer = null;
                chunks.add(chunk);
                addChunk(chunk);
            }
        } catch (Exception e) {
            System.err.println("Something went wrong" + e);
        }
    }*/




    /*public void getTileImage() {
        try {
            tile[0] = new Tile();
            tile[0].image = null;
            tile[1] = new Tile();
            tile[1].image = textLoad.get(1);
            tile[2] = new Tile();
            tile[2].image = textLoad.get(2);
            tile[2].collision = true;
            tile[3] = new Tile();
            tile[3].image = textLoad.get(3);
            tile[3].collision = true;
            BufferedImage closed1 = textLoad.get(4, 0);
            BufferedImage closed2 = textLoad.get(4, 1);
            BufferedImage open = textLoad.get(4, 2);
            tile[4] = new door(gp, closed1, closed2, open);
            tile[4].dynamic = true;
            tile[5] = new Tile();
            tile[5].L0Placeable = false;
            tile[5].L1Placeable = false;
        } catch (Exception e) {
            e.printStackTrace();
        }
    }*/

    protected void addChunkTask(Runnable action) {
        chunksQueue.add(action);
    }

    protected void removeChunkTask(Runnable action) {
        chunksQueue.remove(action);
    }

    public List<Chunk> setVisibleChunks() {
        List<Chunk> visible = new ArrayList<>();

        int chunkPixelSize = Chunk.defaultSize * GamePanel.tileSize;

        int startChunkX = (int)Math.floor((double)gp.camX / chunkPixelSize) - 1;
        int endChunkX   = (int)Math.floor((double)(gp.camX + GamePanel.screenWidth) / chunkPixelSize) + 1;
        int startChunkY = (int)Math.floor((double)gp.camY / chunkPixelSize) - 1;
        int endChunkY   = (int)Math.floor((double)(gp.camY + GamePanel.screenHeight) / chunkPixelSize) + 1;

        for (int x = startChunkX; x <= endChunkX; x++) {
            for (int y = startChunkY; y <= endChunkY; y++) {
                Chunk c = getChunkAt(x, y);
                if (c!=null) visible.add(c);
            }
        }
        loadedChunks.removeIf(c -> {
            boolean outOfRange = c.chunkX < startChunkX - 2 || c.chunkX > endChunkX + 2 ||
                    c.chunkY < startChunkY - 2 || c.chunkY > endChunkY + 2;
            if (outOfRange) {
                loadedChunksMap.remove(new Point(c.chunkX, c.chunkY));
                c.buffer = null;
                if (c.dirtySave) {
                    addChunkTask(() -> chunkStorage.saveChunk(c));
                }
                c.dirtySave = false;
            }
            return outOfRange;
        });
        visibleChunks = visible;
        return visible;
    }
    public List<Chunk> getVisibleChunks() {
        return visibleChunks;
    }


    private int lastEnsureChunkX = Integer.MIN_VALUE;
    private int lastEnsureChunkY = Integer.MIN_VALUE;

    public void startEnsureLoadedChunksNearby() {
        int playerChunkX = Math.floorDiv(Math2.getTileBased(player.worldX), 32);
        int playerChunkY = Math.floorDiv(Math2.getTileBased(player.worldY), 32);

        // Only executed if changed chunk position
        if (playerChunkX == lastEnsureChunkX && playerChunkY == lastEnsureChunkY && getChunkAt(playerChunkX, playerChunkY) != null) return;
        System.out.println("ENQUEUING chunk task, moved to " + playerChunkX + "," + playerChunkY);

        generateOrLoadChunkNearby();
    }

    public void ensureLoadedChunksNearby() {
        int playerChunkX = Math.floorDiv(Math2.getTileBased(player.worldX), 32);
        int playerChunkY = Math.floorDiv(Math2.getTileBased(player.worldY), 32);

        // Only executed if changed chunk position
        if (playerChunkX == lastEnsureChunkX && playerChunkY == lastEnsureChunkY && getChunkAt(playerChunkX, playerChunkY) != null) return;
        System.out.println("ENQUEUING chunk task, moved to " + playerChunkX + "," + playerChunkY);

        addChunkTask(this::generateOrLoadChunkNearby);
    }

    public void generateOrLoadChunkNearby() {

        int playerChunkX = Math.floorDiv(Math.floorDiv(player.worldX, GamePanel.tileSize), 32);
        int playerChunkY = Math.floorDiv(Math.floorDiv(player.worldY, GamePanel.tileSize), 32);
        lastEnsureChunkX = playerChunkX;
        lastEnsureChunkY = playerChunkY;

        int chunkPixelSize = Chunk.defaultSize * GamePanel.tileSize;

        int startChunkX = (int)Math.floor((double)gp.camX / chunkPixelSize) - 1;
        int endChunkX   = (int)Math.floor((double)(gp.camX + GamePanel.screenWidth) / chunkPixelSize) + 1;
        int startChunkY = (int)Math.floor((double)gp.camY / chunkPixelSize) - 1;
        int endChunkY   = (int)Math.floor((double)(gp.camY + GamePanel.screenHeight) / chunkPixelSize) + 1;

        List<int[]> toGenerate = new ArrayList<>();
        for (int x = startChunkX; x <= endChunkX; x++) {
            for (int y = startChunkY; y <= endChunkY; y++) {
               if (getChunkAt(x, y) == null) {
                    Chunk c = chunkStorage.loadChunk(x,y, gp);
                    if (c != null) {
                        addChunk(c);
                        chunks.add(c);
                        c.updateNodes();
                    }
                }
                if (getChunkAt(x, y) == null) {
                    toGenerate.add(new int[]{x, y});
                }
            }
        }

        List<Chunk> toSave = chunks.stream().filter(c -> !c.isVisible()).toList();
        chunkStorage.saveChunks(toSave);
        chunks.removeAll(toSave);
        if (toGenerate.isEmpty()) return;

        for (int x = startChunkX; x <= endChunkX; x++) {
            for (int y = startChunkY; y <= endChunkY; y++) {
                //if (x > 1 || x < -1 || y > 1 || y < -1) continue;
                Chunk c = getChunkAt(x, y);
                if (c == null) {
                    c = generateChunk(x, y);
                    if (c == null) return;
                    chunks.add(c);
                    addChunk(c);
                    c.rebuild();
                    gp.pendingChunkUpdates.add(c);
                }
            }
        }
    }

    public void update() {
        for (Chunk c : getVisibleChunks()) {
            c.update();
        }
    }

    public Chunk getChunkAt(int chunkX, int chunkY) {
        return loadedChunksMap.get(new Point(chunkX, chunkY));
    }

    public Chunk getChunkIn(int tileX, int tileY) {
        int chunkX = Math.floorDiv(tileX, 32);
        int chunkY = Math.floorDiv(tileY, 32);

        return getChunkAt(chunkX, chunkY);
    }

    @Deprecated
    public void saveWorldX(String filePath) {
        List<Chunk> toSave = chunks.stream()
                .filter(c -> c.dirtySave)
                .toList();

        if (toSave.isEmpty()) return;

        // different thread no game loop
        Thread saveThread = new Thread(() -> {
            File tempFile = new File(filePath + ".tmp");
            try (DataOutputStream out = new DataOutputStream(
                    new BufferedOutputStream(new FileOutputStream(tempFile)))) {

                out.writeInt(1);
                out.writeInt(chunks.size()); // save all in the header

                for (Chunk c : chunks) {
                    out.writeInt(c.chunkX);
                    out.writeInt(c.chunkY);
                    out.writeInt(c.width);
                    out.writeInt(c.height);
                    out.writeInt(c.layers);

                    out.writeInt(c.palette.length);
                    for (int p : c.palette) out.writeInt(p);
                    for (int d : c.blockData) out.writeInt(d);
                    for (int m : c.blockMeta) out.writeInt(m);
                }

            } catch (Exception e) {
                System.out.println("Something went wrong: " + e);
                return;
            }

            try {
                Files.move(tempFile.toPath(), new File(filePath).toPath(),
                        StandardCopyOption.REPLACE_EXISTING);
                toSave.forEach(c -> c.dirtySave = false);
                System.out.println("World saved: " + toSave.size() + " chunks");
            } catch (Exception e) {
                System.out.println("World not saved: " + e);
            }
        });


        saveThread.setDaemon(true);
        saveThread.start();
    }

    public void addChunk(Chunk c) {
        loadedChunksMap.put(new Point(c.chunkX, c.chunkY), c);
        loadedChunks.add(c);
    }

    public GamePanel getGp() {
        return gp;
    }

    /*public void draw(Graphics2D g2) {
        for (Chunk chunk : chunks) {
            for (int l = 0; l < chunk.layers; l++) {
                for (int y = 0; y < chunk.height; y++) {
                    for (int x = 0; x < chunk.width; x++) {
                        int index = l * (chunk.width * chunk.height) + y * chunk.width + x;
                        int tileNum = chunk.palette[chunk.blockData[index]];

                        int worldX = (chunk.chunkX * chunk.width + x) * gp.tileSize;
                        int worldY = (chunk.chunkY * chunk.height + y) * gp.tileSize;

                        int screenX = worldX - gp.player.worldX + gp.player.screenX;
                        int screenY = worldY - gp.player.worldY + gp.player.screenY;

                        if (worldX + gp.tileSize > gp.player.worldX - gp.player.screenX &&
                                worldX - gp.tileSize < gp.player.worldX + gp.player.screenX &&
                                worldY + gp.tileSize > gp.player.worldY - gp.player.screenY &&
                                worldY - gp.tileSize < gp.player.worldY + gp.player.screenY) {

                            g2.drawImage(tile[tileNum].image, screenX, screenY, gp.tileSize, gp.tileSize, null);
                        }
                    }
                }
            }
        }
    }*/


}
