package main;

import entity.player.Player;
import world.Chunk;
import world.World;

import javax.swing.*;
import java.awt.*;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;


public class GamePanel extends JPanel implements Runnable {
    static final int originalTileSize = 16;
    static final int scale = 3;
    public static final int tileSize = originalTileSize * scale;
    public static final int maxScreenCol = 28;
    public static final int maxScreenRow = 16;
    public static final int screenWidth = tileSize * maxScreenCol;
    public static final int screenHeight = tileSize * maxScreenRow;
    static int TPS = 60;
    public static final int hardnessMultiplier = TPS / 2;

    public int camX;
    public int camY;
    public World world = new World(this);
    public Player player = new Player(world);
    public CollisionChecker colChecker = new CollisionChecker(world);
    Thread gameThread;
    public Queue<Chunk> pendingChunkUpdates = new ConcurrentLinkedQueue<>();

    public GamePanel() {
        this.setPreferredSize(new Dimension(screenWidth, screenHeight));
        this.setBackground(Color.BLACK);
        this.setDoubleBuffered(true);
        this.addKeyListener(player.keyH);
        this.addMouseListener(player.keyH);
        this.setFocusable(true);

    }


    public void startGameThread() {
        gameThread = new Thread(this);
        gameThread.start();
        world.setChunksThread();
        world.drawChunksThread.start();
    }

    @Override
    public void run() {
        double drawInterval = (double) 1000000000 / TPS;
        double delta = 0;
        long lastTime = System.nanoTime();
        long currentTime;
        long timer = 0;
        //int drawCount = 0;
        long secTimer = 0;
        int count = 0;
        while (gameThread != null) {
            currentTime = System.nanoTime();
            delta += (currentTime - lastTime) / drawInterval;
            delta = Math.min(delta, 5);
            timer += (currentTime - lastTime);
            secTimer += (currentTime - lastTime);
            lastTime = currentTime;


            if (delta >= 1) {
                update();
                world.update();
                world.eSpawner.updateMobCount();
                world.eSpawner.spawnTry();
                player.hotbarPanel.update(player.keyH);
                player.healthPanel.repaint();
                Chunk chunk = pendingChunkUpdates.poll();
                if (chunk != null) chunk.updateGenerated();

                repaint();
                delta--;
                //drawCount++;
                if (count > 100)  {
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
                   /* System.out.println("Memòria chunks: " + totalMemory / 1024 / 1024 + " MB");

                    System.out.println("Max heap: " + Runtime.getRuntime().maxMemory() / 1024 / 1024 + " MB");
                    System.out.println("Free memory: " + Runtime.getRuntime().freeMemory() / 1024 / 1024 + " MB");
                    System.out.println("Chunks totals: " + world.chunks.size());
                    System.out.println("Loaded Chunks: " + world.loadedChunks.size());
                    System.out.println("Chunks amb buffer: " + world.chunks.stream().filter(c -> c.buffer != null).count());
                    */
                    count=0;
                }
                count++;
            }
            if (timer >= 1000000000) {
                //System.out.println(drawCount);
                //drawCount = 0;
                timer = 0;
            }
            if (player.keyH.jPressed || secTimer/1000 >= 1000000000) {
                world.saveWorld();
                secTimer = 0;
                player.keyH.jPressed = false;
            }



        }
    }

    public void update() {
        world.ensureLoadedChunksNearby();
        player.update();

        for (Chunk c : world.getVisibleChunks()) {
            c.tileEntityManager.update();
        }

    }
    @Override
    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D)g;
        int camX = (player.worldX - screenWidth / 2) + tileSize/2;
        int camY = (player.worldY - screenHeight / 2) + tileSize/2;
        this.camX = camX;
        this.camY = camY;
        //long drawStart = System.nanoTime();
        // --- Visible chunks ---
        world.drawChunks(camX, camY, g2);

        player.playerAct.draw(camX, camY, g2);

        // --- Entities ---
        for (Chunk c : world.getVisibleChunks()) {
            c.eManager.draw(g2, camX, camY);
        }
        player.draw(g2, 0, 0);

        //------------Debug------------
        g2.setColor(Color.RED);
        g2.setStroke(new BasicStroke(2));
        g2.drawArc(player.worldX + (tileSize/2) - 2*tileSize - camX, player.worldY + (tileSize/2) - 2*tileSize - camY, 4*tileSize, 4*tileSize, (int) Math.toDegrees(player.playerAct.getAngle() - player.playerAct.getReachAngle()/2), (int) Math.toDegrees(player.playerAct.getReachAngle()));
        g2.drawLine(player.worldX + (tileSize/2) - camX, player.worldY + (tileSize/2) - camY, player.worldX + (tileSize/2) - camX + (int) (2*tileSize* Math.cos((player.playerAct.getAngle() + player.playerAct.getReachAngle()/2))), player.worldY + (tileSize/2) - camY - (int) (2*tileSize* Math.sin((player.playerAct.getAngle() + player.playerAct.getReachAngle()/2))));
        g2.drawLine(player.worldX + (tileSize/2) - camX, player.worldY + (tileSize/2) - camY, player.worldX + (tileSize/2) - camX + (int) (2*tileSize* Math.cos((player.playerAct.getAngle() - player.playerAct.getReachAngle()/2))), player.worldY + (tileSize/2) - camY - (int) (2*tileSize* Math.sin((player.playerAct.getAngle() - player.playerAct.getReachAngle()/2))));

        g2.setFont(new Font("Arial", Font.BOLD, 20));
        g2.drawString(Math.floorDiv(player.worldX, tileSize) + " " + Math.floorDiv(player.worldY, tileSize), 400, 50);
        //long drawEnd = System.nanoTime();
        //System.out.println(drawEnd-drawStart);

        g2.dispose();
    }
}
