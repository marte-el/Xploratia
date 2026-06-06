package HUD;

import entity.player.Player;
import tiles.states.models.TileModel;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.InputStream;

public class HealthPanel extends JPanel {
    Player player;
    BufferedImage fullH, halfH, emptyH, bFullH, bHalfH, bEmptyH;


    public HealthPanel(Player player) {
        this.player = player;
        this.setBounds(30, 20, 480, 32);
        this.setVisible(true);
        this.setOpaque(false);
        this.setBackground(null);
        this.setLayout(null);
        loadImages();
    }

    private BufferedImage setup(String location) {
        BufferedImage scaled = new BufferedImage(32, 32, Transparency.TRANSLUCENT);
        Graphics2D g2 = scaled.createGraphics();
        if (location == null) {
            System.err.println("Image location is null");
            return null;
        }

        InputStream is = TileModel.class.getClassLoader().getResourceAsStream(location);

        if (is == null) {
            System.err.println("Image location resource not found → " + location);
            return null;
        }
        try {
            g2.drawImage(ImageIO.read(is), 0, 0, 32, 32, null);
        } catch (Exception e) {
            System.out.println("Can't load Image: " + location);
        }

        return scaled;
    }

    public void loadImages() {
        fullH = setup("player/full_heart.png");
        halfH = setup("player/half_heart.png");
        emptyH = setup("player/empty_heart.png");
        bFullH = setup("player/bright_full_heart.png");
        bHalfH = setup("player/bright_half_heart.png");
        bEmptyH = setup("player/bright_empty_heart.png");
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        if (!player.damaging || (player.damageInd < 20 && player.damageInd >= 10)) {
            for (int i = 0; i < player.maxHealth / 2; i++) {
                g.drawImage(emptyH, i * 40, 0, null);
            }
            double health = player.health / 2;
            double decimal = health - Math.floor(health);
            int i;
            for (i = 0; i < Math.floor(health); i++) {
                g.drawImage(fullH, i * 40, 0, null);
            }
            if (decimal > 0) {
                g.drawImage(halfH, i * 40, 0, null);
            }
        } else {
            for (int i = 0; i < player.maxHealth / 2; i++) {
                g.drawImage(bEmptyH, i * 40, 0, null);
            }
            double health = player.health / 2;
            double decimal = health - Math.floor(health);
            int i;
            for (i = 0; i < Math.floor(health); i++) {
                g.drawImage(bFullH, i * 40, 0, null);
            }
            if (decimal > 0) {
                g.drawImage(bHalfH, i * 40, 0, null);
            }
        }
    }
}
