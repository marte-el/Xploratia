package util;

import main.GamePanel;

import java.awt.*;

public class Hitbox extends Rectangle {

    public Hitbox() {
        this.x = GamePanel.tileSize /2 - width/2;
        this.y = GamePanel.tileSize - height;
    }

    public void setDefaultColHitbox() {
        this.x = 9;
        this.y = 18;
        this.width = 30;
        this.height = 30;
    }

    public void setDefaultHitHitbox() {
        this.x = 0;
        this.y = 0;
        this.width = GamePanel.tileSize;
        this.height = GamePanel.tileSize;
    }

    public boolean contains(int px, int py) {
        return px >= x && px <= x + width &&
                py >= y && py <= y + height;
    }

    public Point getWorldValueThatContains() {
        int x = (int) (Math.random() * width + this.x);
        int y = (int) (Math.random() * height + this.y);

        return new Point(x, y);
    }

    public void setRelativePos(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public void setSize(int width, int height) {
        this.width = width;
        this.height = height;
    }
}
