package main;

import Options.Settings;
import files_managers.SavesManager;
import world.Chunk;
import world.World;

import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;


public class GamePanel extends JPanel implements Runnable {
    static final int originalTileSize = 16;
    static int scale = 3;
    public static int tileSize = originalTileSize * scale;
    public static int maxScreenCol = Settings.viewDistance.getValue(); //28
    public static int maxScreenRow = maxScreenCol = (int) Math.round(Settings.viewDistance.getValue()*((double)4/7)); //16
    public static int screenWidth = tileSize * maxScreenCol;
    public static int screenHeight = tileSize * maxScreenRow;
    public static double scaleX, scaleY;
    public static double scaledTileSizeX, scaledTileSizeY;
    static int TPS = 60;
    public static final int hardnessMultiplier = TPS / 2;

    public int camX;
    public int camY;
    public World world;
    public CollisionChecker colChecker;
    Thread gameThread;
    public Queue<Chunk> pendingChunkUpdates = new ConcurrentLinkedQueue<>();
    public long time = 0;
    public static final int ticksPerDay = 72000; // 20 min
    public boolean paused = false;
    public String worldName;

    public GamePanel() {
        this.setPreferredSize(new Dimension(screenWidth, screenHeight));
        this.setBackground(Color.BLACK);
        this.setDoubleBuffered(true);
        this.setFocusable(true);
        gameThread = new Thread(this);

    }

    public void pauseGame() {
        paused = true;
    }

    public void resumeGame() {
        paused = false;

        maxScreenCol = Settings.viewDistance.getValue(); //28
        maxScreenRow = (int) Math.round(Settings.viewDistance.getValue()*((double)4/7)); //16
        screenWidth = tileSize * maxScreenCol;
        screenHeight = tileSize * maxScreenRow;
        Main.repositionPanels();
    }

    private boolean running = false;

    public void startGameThread(World world) {
        paused = false;
        this.world = world;
        running = true;
        maxScreenCol = Settings.viewDistance.getValue(); //28
        maxScreenRow = (int) Math.round(Settings.viewDistance.getValue()*((double)4/7)); //16
        screenWidth = tileSize * maxScreenCol;
        screenHeight = tileSize * maxScreenRow;
        colChecker = new CollisionChecker(world);
        gameThread = new Thread(this);
        gameThread.start();
        world.setChunksThread();
        world.drawChunksThread.start();
        this.addKeyListener(world.player.keyH);
        this.addMouseListener(world.player.keyH);
        requestFocusInWindow();
        this.world = world;
    }

    public void stopGameThread() {
        Main.stopGame(world);
        world.drawChunksThread.interrupt();
        this.removeKeyListener(world.player.keyH);
        this.removeMouseListener(world.player.keyH);
        running = false;
        gameThread.interrupt();
    }

    @Override
    public void run() {
        double drawInterval = (double) 1000000000 / TPS;
        double delta = 0;
        long lastTime = System.nanoTime();
        long currentTime;
        long timer = 0;
        int drawCount = 0;
        long secTimer = 0;
        int count = 0;
        while (gameThread != null && running && !Thread.currentThread().isInterrupted()) {
            currentTime = System.nanoTime();
            delta += (currentTime - lastTime) / drawInterval;
            delta = Math.min(delta, 5);
            timer += (currentTime - lastTime);
            secTimer += (currentTime - lastTime);
            lastTime = currentTime;


            if (delta >= 1) {
                if (!paused) {
                    time++;
                    world.setVisibleChunks();
                    update();
                    world.update();
                    world.eSpawner.updateMobCount();
                    world.eSpawner.spawnTry(this);
                    world.player.hotbarPanel.update(world.player.keyH);
                    world.player.healthPanel.repaint();
                    Chunk chunk = pendingChunkUpdates.poll();
                    if (chunk != null) chunk.updateGenerated();
                }

                repaint();
                delta--;
                drawCount++;
                /*if (count > 100)  {
                    long totalMemory = world.chunks.stream().mapToLong(c -> {
                        long mem = 0;
                        // blockData + blockMeta + palette
                        mem += (c.blockData.length + c.blockMeta.length + c.palette.length) * 4L;
                        // buffer
                        if (c.buffer != null) mem += (long) c.buffer.getWidth() * c.buffer.getHeight() * 4;
                        // backBuffer
                        if (c.backBuffer != null) mem += (long) c.backBuffer.getWidth() * c.backBuffer.getHeight() * 4;
                        // nodes
                        if (c.node != null) mem += c.node.length * 32L; // approximate per node
                        return mem;
                    }).sum();
                    System.out.println("Memòria chunks: " + totalMemory / 1024 / 1024 + " MB");

                    System.out.println("Max heap: " + Runtime.getRuntime().maxMemory() / 1024 / 1024 + " MB");
                    System.out.println("Free memory: " + Runtime.getRuntime().freeMemory() / 1024 / 1024 + " MB");
                    System.out.println("Chunks totals: " + world.chunks.size());
                    System.out.println("Loaded Chunks: " + world.loadedChunks.size());
                    System.out.println("Chunks amb buffer: " + world.chunks.stream().filter(c -> c.buffer != null).count());

                    count=0;
                }
                count++;
                */
            }
            if (world.player.keyH.escapePressed) {
                Main.pauseGamePanel.open();
            }
            if (timer >= 1000000000) {
                //System.out.println(drawCount);
                drawCount = 0;
                timer = 0;
            }
            if (world.player.keyH.saveWorld || secTimer/1000 >= 1000000000) {
                try {
                    SavesManager.saveWorld(world, worldName);
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }

                secTimer = 0;
                world.player.keyH.saveWorld = false;
            }



        }
        this.world = null;
        colChecker = null;
    }

    public void update() {
        world.ensureLoadedChunksNearby();
        world.player.update();

    }

    public int getDayTime() {
        return Math.toIntExact(time % ticksPerDay);
    }

    @Override
    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (gameThread.isAlive()) {
            Graphics2D g2 = (Graphics2D) g;

            g2.scale(scaleX, scaleY);

            int camX = (world.player.worldX - screenWidth / 2) + tileSize / 2;
            int camY = (world.player.worldY - screenHeight / 2) + tileSize / 2;
            this.camX = camX;
            this.camY = camY;

            int time = getDayTime();
            int alpha;
            int alphaRange = 200;
            //long drawStart = System.nanoTime();
            if (time >= 55000 && time < 60000) {
                // day -> night: 0 -> 235
                double i = (double) alphaRange * ((double) (time - 55000) / 5000);
                alpha = (int) i;
            } else if (time >= 60000) {
                // night
                alpha = alphaRange;
            } else if (time < 5000) {
                // night -> day: 200 -> 0
                double i = (double) alphaRange * (1.0 - (double) time / 5000);
                alpha = (int) i;
            } else {
                // day
                alpha = 0;
            }
            // --- Visible chunks ---
            world.drawChunks(camX, camY, g2);

            world.player.playerAct.draw(camX, camY, g2);

            // --- Entities ---
            for (Chunk c : world.getVisibleChunks()) {
                c.eManager.draw(g2, camX, camY);
            }
            world.player.draw(g2, 0, 0);

            //------------Debug------------
            if (Settings.debug.getValue()) world.player.playerAct.drawDebug(g2, camX, camY);



            g2.scale(1/scaleX, 1/scaleY);
            g2.setFont(new Font("Arial", Font.BOLD, 20));
            FontMetrics fm = g2.getFontMetrics();
            String coordinatesString = Math.floorDiv(world.player.worldX, tileSize) + " " + Math.floorDiv(world.player.worldY, tileSize);
            int offsetX = getWidth() - fm.stringWidth(coordinatesString) - 40;
            g2.setColor(Color.BLACK);
            g2.drawString(coordinatesString, offsetX + 2, 102);
            g2.setColor(Color.WHITE);
            g2.drawString(coordinatesString, offsetX, 100);
            g.setColor(new Color(20, 20, 20, alpha));
            g.fillRect(0, 0, getWidth(), getHeight());
            //long drawEnd = System.nanoTime();
            //System.out.println(drawEnd-drawStart);
        }
    }
}
