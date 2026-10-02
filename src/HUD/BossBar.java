package HUD;

import entity.LivingEntity;

import java.awt.*;
import java.awt.image.BufferedImage;

public class BossBar {

    double maxHealth;
    double health;
    String name;
    String readableName;
    Color color;
    public static final Font font = new Font("Arial", Font.BOLD, 16);
    public static final Dimension size = new Dimension(400, 40);
    LivingEntity linked;

    public BossBar(double maxHealth, double health, String name, Color color, LivingEntity linked) {
        this.maxHealth = maxHealth;
        this.health = health;
        this.name = name;
        this.color = color;
        this.linked = linked;
        setReadableName();
    }

    public void setReadableName() {
        String readable = name.replace('_', ' ');
        StringBuilder sb = new StringBuilder(readable);
        sb.setCharAt(0, Character.toUpperCase(sb.charAt(0)));
        for (int i = 1; i < sb.length(); i++) {
            if (sb.charAt(i - 1) == ' ') {
                sb.setCharAt(i, Character.toUpperCase(sb.charAt(i)));
            }
        }
        readableName = sb.toString();
    }

    public void update() {
        maxHealth = linked.maxHealth;
        health = linked.health;
    }

    public BufferedImage draw() {
        BufferedImage result = new BufferedImage(size.width, size.height, Transparency.TRANSLUCENT);
        Graphics2D g2 = result.createGraphics();
        g2.setFont(font);
        FontMetrics fm = g2.getFontMetrics();
        int strW = fm.stringWidth(readableName);
        int strH = fm.getHeight();
        g2.drawString(readableName, (size.width-strW)/2, strH);
        g2.setColor(Color.BLACK);
        g2.fillRoundRect(0, strH + 10, size.width, size.height - strH - 10, 4, 4);
        g2.setColor(color);
        g2.fillRoundRect(0, strH + 10, (int) (size.width*health/maxHealth), size.height - strH - 10, 4, 4);

        return result;
    }


}
