package main;

import HUD.HotbarPanel;
import tiles.Tiles;
import tiles.TileTagsProvider;

import javax.swing.*;
import java.awt.*;

public class Main {
    public static JLayeredPane layeredPane;
    public static void main(String[] args) {

        JFrame window = new JFrame();
        window.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);

        window.setLocationRelativeTo(null);
        // ----- Loaders -----
        Tiles.init();
        TileTagsProvider.init();
        try {
            Class.forName("util.loot_tables.ChestLootTables");
        } catch (Exception e) {
            throw new IllegalArgumentException(e);
        }
        // -------- LAYERS --------
        layeredPane = new JLayeredPane();
        window.setContentPane(layeredPane);

        // ----- GAME PANEL -----
        GamePanel gamePanel = new GamePanel();
        gamePanel.setBounds(0, 0, GamePanel.screenWidth, GamePanel.screenHeight);
        layeredPane.add(gamePanel, Integer.valueOf(0)); // capa inferior
        layeredPane.setPreferredSize(new Dimension(GamePanel.screenWidth, GamePanel.screenHeight));
        // ----- HOTBAR PANEL -----
        HotbarPanel hotbarPanel = gamePanel.player.hotbarPanel;
        layeredPane.add(hotbarPanel, Integer.valueOf(1));
        // ----- Inventory -----
        layeredPane.add(gamePanel.player.inventoryPanel, Integer.valueOf(2));
        gamePanel.player.inventoryPanel.setBounds((gamePanel.getWidth()/2)-244, (gamePanel.getHeight()/2)-300, 488, 500);
        // ----- Health Panel -----
        layeredPane.add(gamePanel.player.healthPanel, Integer.valueOf(1));

        window.setTitle("2D game | Version: " + gamePanel.world.version);
        window.setSize(GamePanel.screenWidth, GamePanel.screenHeight);
        window.pack();
        window.setVisible(true);
        gamePanel.requestFocusInWindow();
        gamePanel.startGameThread();

    }
}