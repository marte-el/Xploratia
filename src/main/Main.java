package main;

import HUD.BossBar;
import HUD.BossBarManager;
import HUD.HotbarPanel;
import HUD.crafting.Recipes;
import HUD.main_menu.*;
import HUD.main_menu.options.InGameOptionsPanel;
import HUD.main_menu.options.KeyBindsPanel;
import HUD.main_menu.options.OptionsPanel;
import HUD.main_menu.options.PauseGamePanel;
import audio.MusicManager;
import entity.player.SpawnPointsPanel;
import items.tags.ItemTagsProvider;
import tiles.Tiles;
import tiles.tags.TileTagsProvider;
import util.Math2;
import world.World;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.KeyEvent;

public class Main {
    //cmd visualvm starter: C:\Users\OscarJiménezBosch\Downloads\visualvm_221\visualvm_221\bin\visualvm.exe --jdkhome "C:\Users\OscarJiménezBosch\AppData\Local\Programs\Eclipse Adoptium\jdk-17.0.19.10-hotspot"

    static JFrame window;
    static GraphicsDevice device = GraphicsEnvironment.getLocalGraphicsEnvironment().getDefaultScreenDevice();
    static boolean isFullscreen = false;
    static Rectangle windowedBounds;
    public static GamePanel gamePanel;
    public static MainMenuPanel mainMenuPanel;
    public static CreateGamePanel createGamePanel;
    public static OptionsPanel optionsPanel;
    public static KeyBindsPanel keyBindsPanel;
    public static PlayMenu playMenu;
    public static InGameOptionsPanel inGameOptionsPanel;
    public static PauseGamePanel pauseGamePanel;
    public static LoadingGameMenu loadingGameMenu;
    public static HowToPlayPanel howToPlayPanel;
    static HotbarPanel hotbarPanel;
    static SpawnPointsPanel spawnPointsPanel;
    // VM opt: -Dsun.java2d.opengl=true
    public static JLayeredPane layeredPane;

    // Audio
    static MusicManager music = new MusicManager();

    public static void main(String[] args) {
        Math2.init();
        System.setProperty("sun.java2d.d3d", "true");
        window = new JFrame();
        window.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);

        window.setLocationRelativeTo(null);
        // ----- Loaders -----
        Tiles.init();
        TileTagsProvider.init();
        ItemTagsProvider.init();
        Recipes.init();
        try {
            Class.forName("util.loot_tables.chests.ChestLootTables");
            Class.forName("world.wldgen.structure.StructuresGenerationManager");
        } catch (Exception e) {
            throw new IllegalArgumentException(e);
        }
        // -------- LAYERS --------
        layeredPane = new JLayeredPane();
        window.setContentPane(layeredPane);


        // ----- GAME PANEL -----
        gamePanel = new GamePanel();
        gamePanel.setBounds(0, 0, GamePanel.screenWidth, GamePanel.screenHeight);
        layeredPane.add(gamePanel, Integer.valueOf(0)); // capa inferior
        layeredPane.setPreferredSize(new Dimension(GamePanel.screenWidth, GamePanel.screenHeight));
        //----- MAIN MENU PANEL -----
        mainMenuPanel = new MainMenuPanel(gamePanel);
        layeredPane.add(mainMenuPanel, Integer.valueOf(5));
        createGamePanel = new CreateGamePanel();
        layeredPane.add(createGamePanel, Integer.valueOf(5));
        playMenu = new PlayMenu();
        layeredPane.add(playMenu, Integer.valueOf(5));
        optionsPanel = new OptionsPanel();
        layeredPane.add(optionsPanel, Integer.valueOf(5));
        keyBindsPanel = new KeyBindsPanel();
        layeredPane.add(keyBindsPanel, Integer.valueOf(5));
        inGameOptionsPanel = new InGameOptionsPanel();
        layeredPane.add(inGameOptionsPanel, Integer.valueOf(5));
        pauseGamePanel = new PauseGamePanel();
        layeredPane.add(pauseGamePanel, Integer.valueOf(5));
        loadingGameMenu = new LoadingGameMenu();
        layeredPane.add(loadingGameMenu, Integer.valueOf(5));
        howToPlayPanel = new HowToPlayPanel();
        layeredPane.add(howToPlayPanel, Integer.valueOf(6));

        window.setTitle("2D game | Version: ");
        window.setSize(GamePanel.screenWidth, GamePanel.screenHeight);

        window.setResizable(true);

        window.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                repositionPanels();
            }
        });
        gamePanel.setFocusable(true);
        KeyboardFocusManager.getCurrentKeyboardFocusManager().addKeyEventDispatcher(e -> {
            if (e.getID() == KeyEvent.KEY_PRESSED && e.getKeyCode() == KeyEvent.VK_F11) {
                if (gamePanel.gameThread != null) gamePanel.pauseGame();
                toggleFullscreen();
                if (gamePanel.gameThread != null) gamePanel.resumeGame();
                return true;
            }
            return false;
        });
        window.requestFocusInWindow();
        window.pack();
        window.setVisible(true);

        music.startThread();
    }
    public static void initGame(World world, String name) {

        // ----- HOTBAR PANEL -----
        hotbarPanel = world.player.hotbarPanel;
        layeredPane.add(hotbarPanel, Integer.valueOf(1));
        // ----- BOSS BAR PANEL -----
        layeredPane.add(world.player.bossBarManager, Integer.valueOf(2));
        world.player.bossBarManager.setBounds((gamePanel.getWidth()/2)-244, (gamePanel.getHeight()/2)-300, 488, 500);
        // ----- Inventory -----
        layeredPane.add(world.player.inventoryPanel, Integer.valueOf(2));
        world.player.inventoryPanel.setBounds((gamePanel.getWidth()/2)-244, (gamePanel.getHeight()/2)-300, 488, 500);
        // ----- Crafting Panel -----
        layeredPane.add(world.player.craftingPanel, Integer.valueOf(2));
        world.player.craftingPanel.setBounds(world.player.inventoryPanel.getX() - 420, world.player.inventoryPanel.getY(), 410, 600);
        // ----- Health Panel -----
        layeredPane.add(world.player.healthPanel, Integer.valueOf(1));
        // ----- SpawnPoints -----
        spawnPointsPanel = world.player.spawnPointsPanel;
        layeredPane.add(spawnPointsPanel, Integer.valueOf(3));
        spawnPointsPanel.setBounds(gamePanel.getWidth()/2 - spawnPointsPanel.getWidth()/2, gamePanel.getHeight()/2 - spawnPointsPanel.getHeight()/2, spawnPointsPanel.getWidth(), spawnPointsPanel.getHeight());

        gamePanel.startGameThread(world);
        gamePanel.worldName = name;
        repositionPanels();

        layeredPane.revalidate();
        layeredPane.repaint();
    }

    public static void stopGame(World world) {
        // ----- HOTBAR PANEL -----
        layeredPane.remove(hotbarPanel);
        // ----- BOSS BAR PANEL -----
        layeredPane.remove(world.player.bossBarManager);
        // ----- Inventory -----
        layeredPane.remove(world.player.inventoryPanel);
        // ----- Crafting Panel -----
        layeredPane.remove(world.player.craftingPanel);
        // ----- Health Panel -----
        layeredPane.remove(world.player.healthPanel);
        // ----- SpawnPoints -----
        layeredPane.remove(spawnPointsPanel);

        layeredPane.revalidate();
        layeredPane.repaint();
    }

    static void toggleFullscreen() {
        if (!isFullscreen) {
            windowedBounds = window.getBounds();

            window.dispose();
            window.setUndecorated(true);
            window.setVisible(true);

            // En vez de setFullScreenWindow, maximizamos manualmente al tamaño del monitor
            GraphicsConfiguration gc = device.getDefaultConfiguration();
            Rectangle screenBounds = gc.getBounds();
            window.setBounds(screenBounds);

            isFullscreen = true;
        } else {
            window.dispose();
            window.setUndecorated(false);
            window.setBounds(windowedBounds);
            window.setVisible(true);
            isFullscreen = false;
        }

        SwingUtilities.invokeLater(() -> {
            window.validate();
            repositionPanels();
            gamePanel.requestFocusInWindow();
            gamePanel.repaint();
        });
    }
    static void repositionPanels() {
        int w = layeredPane.getWidth();
        int h = layeredPane.getHeight();

        GamePanel.scaleX = (double) w / GamePanel.screenWidth;
        GamePanel.scaleY = (double) h / GamePanel.screenHeight;

        GamePanel.scaledTileSizeX = GamePanel.scaleX * GamePanel.tileSize;
        GamePanel.scaledTileSizeY = GamePanel.scaleY * GamePanel.tileSize;

        gamePanel.setBounds(0, 0, w, h);
        if (gamePanel.world != null) {
            if (hotbarPanel != null) hotbarPanel.setBounds((w/2) - 240, h - 150, 480, 64);
            if (gamePanel.world.player.bossBarManager != null) {
                BossBarManager b = gamePanel.world.player.bossBarManager;
                b.setBounds((w-b.getWidth())/2, 20, b.getWidth(), b.getHeight());
            }
            if (gamePanel.world.player.inventoryPanel != null){
                JPanel keyHints = gamePanel.world.player.inventoryPanel.keyHints;
                keyHints.setBounds(w - keyHints.getWidth() - 20, h - keyHints.getHeight() - 15, keyHints.getWidth(), keyHints.getHeight());
                gamePanel.world.player.inventoryPanel.setBounds((w/2) - 244, (h/2) - 300, 488, 500);
                if (gamePanel.world.player.craftingPanel != null) gamePanel.world.player.craftingPanel.setBounds(
                        gamePanel.world.player.inventoryPanel.getX() - 420,
                        gamePanel.world.player.inventoryPanel.getY(),
                        410, 600
                );
            }
        }
        if (mainMenuPanel != null) {
            mainMenuPanel.setBounds(0, 0, w, h);
            mainMenuPanel.repositionComponents();
        }
        if (createGamePanel != null) {
            createGamePanel.setBounds(0, 0, w, h);
            createGamePanel.repositionComponents();
        }
        if (playMenu != null) {
            playMenu.setBounds(0, 0, w, h);
            playMenu.repositionComponents();
        }
        if (optionsPanel != null) {
            optionsPanel.setBounds(0, 0, w, h);
            optionsPanel.repositionComponents();
        }
        if (keyBindsPanel != null) {
            keyBindsPanel.setBounds(0, 0, w, h);
            keyBindsPanel.repositionComponents();
        }
        if (inGameOptionsPanel != null) {
            inGameOptionsPanel.setBounds(0, 0, w, h);
            inGameOptionsPanel.repositionComponents();
        }

        if (pauseGamePanel != null) {
            pauseGamePanel.setBounds(0, 0, w, h);
            pauseGamePanel.repositionComponents();
        }
        if (loadingGameMenu != null) {
            loadingGameMenu.setBounds(0, 0, w, h);
        }
        if (howToPlayPanel != null) {
            howToPlayPanel.setBounds(0, 0, w, h);
        }

    }

}