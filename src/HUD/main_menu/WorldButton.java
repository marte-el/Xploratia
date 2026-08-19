package HUD.main_menu;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.nio.file.Path;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

public class WorldButton extends Button {

    public Path path;
    public String worldName;
    public Instant timeCreated;
    public static final Components type = Components.WORLD;
    final static int btnW = 410, btnH = 50;
    public WorldButton(Rectangle rectangle, String name, Instant time, Path path) {
        super(type, rectangle);
        this.timeCreated = time;
        worldName = name;
        this.name = type.name;
        this.backgroundColor = type.backgroundColor;
        this.path = path;
    }

    @Override
    public void setImage() {
        BufferedImage raw = new BufferedImage(rect.width+9, rect.height+9, BufferedImage.TRANSLUCENT);
        Graphics2D g2 = raw.createGraphics();
        g2.setStroke(new BasicStroke(3));
        g2.setColor(Color.LIGHT_GRAY);
        g2.drawRect(6, 6, rect.width, rect.height);
        g2.setColor(backgroundColor);
        g2.fillRect(3,3, rect.width, rect.height);
        g2.setColor(Color.BLACK);
        g2.drawRect(3, 3, rect.width, rect.height);
        g2.setFont(new Font("Arial", Font.BOLD, 20));
        LocalDateTime date = LocalDateTime.ofInstant(timeCreated, ZoneId.systemDefault());
        String formatted = date.format(DateTimeFormatter.ofPattern("dd/MM/yyyy - HH:mm"));
        FontMetrics fm = g2.getFontMetrics();
        int worldNameWidth = fm.stringWidth(worldName + " ");
        g2.drawString(worldName, 20, rect.height-17);

        g2.setColor(Color.LIGHT_GRAY);
        g2.setFont(new Font("Arial", Font.BOLD, 14));
        g2.drawString("(" + formatted +")", 20 + worldNameWidth, rect.height - 17);
        g2.dispose();
        this.image = raw;
    }



}
