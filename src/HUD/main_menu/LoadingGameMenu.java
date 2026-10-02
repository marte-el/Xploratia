package HUD.main_menu;

import util.BiMap;

import javax.swing.*;
import java.awt.*;

public class LoadingGameMenu extends JPanel {

    String title = "Loading Game...";
    Font font = new Font("Arial", Font.BOLD, 20);

    public LoadingGameMenu() {
        setOpaque(true);
        setBackground(new Color(30, 30, 30));
    }

    public void open() {
        setVisible(true);
    }

    public void close() {
        setVisible(false);
    }


    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setFont(font);
        FontMetrics fm = g2.getFontMetrics();

        int w = fm.stringWidth(title);
        int h = fm.getHeight();

        int x = (getWidth() - w)/2;
        int y = (getHeight() + h)/2;

        g2.drawString(title, x, y);
    }

}
