package util;

import main.GamePanel;

import java.awt.*;

public class Math2 {

    public static Point getTilePos(int worldX, int worldY) {
        return new Point(Math.floorDiv(worldX, GamePanel.tileSize), Math.floorDiv(worldY, GamePanel.tileSize));
    }
    public static Point getWorldPos(int tileX, int tileY) {
        return new Point(tileX * GamePanel.tileSize, tileY * GamePanel.tileSize);
    }

    public static int getTileBased(int value) {
        return Math.floorDiv(value, GamePanel.tileSize);
    }

    public static int getTileBased(double value) {
        return Math.floorDiv((int) value, GamePanel.tileSize);
    }

    public static int getWorldBased(int value) {
        return value * GamePanel.tileSize;
    }

    public static void init() {
        calculateDistances();
    }

    public static BiMap<Integer, Double> ARROW_DISTANCES = new BiMap<>();
    private static void calculateDistances() {
        double speed = 25;
        int t = 0;
        double dist = 0;
        while (speed > 2) {
            if (speed < 4) {
                speed *= 0.60;
            } else if (speed < 6) {
                speed *= 0.7;
            } else if (speed < 8) {
                speed *= 0.8;
            } else if (speed < 10) {
                speed *= 0.8;
            } else {
                speed *= 0.99;
            }
            t++;
            dist += speed;
            ARROW_DISTANCES.put(t, dist);
        }
    }


}
