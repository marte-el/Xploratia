package HUD.main_menu;

import main.GamePanel;
import main.Main;
import util.BiMap;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;

public class MainMenuPanel extends JPanel implements MenuPanel {

    public BiMap<Components, Component> components = new BiMap<>();
    public boolean isOnMainMenu = true;
    GamePanel gp;

    public MainMenuPanel(GamePanel gp) {
        this.gp = gp;
        setOpaque(true);
        setBackground(new Color(50, 184, 50));
        setVisible(true);
        setComponents();
        repositionComponents();
        setComponentsImages();
        this.addMouseListener(new MouseListener() {
            @Override
            public void mouseClicked(MouseEvent e) {

            }

            @Override
            public void mousePressed(MouseEvent e) {
                Point click = e.getPoint();
                Components buttonPressed = getButtonOn(click);
                if (buttonPressed == null) return;

                switch (buttonPressed) {
                    case PLAY -> {
                        Main.playMenu.open();
                        setVisible(false);
                        isOnMainMenu = false;
                    }
                    case CREATE_GAME -> {
                        Main.createGamePanel.open();
                        setVisible(false);
                        isOnMainMenu = false;
                    }
                    case QUIT_GAME -> {
                        System.exit(0);
                        isOnMainMenu = false;
                    }
                    case OPTIONS -> {
                        Main.optionsPanel.open();
                        setVisible(false);
                        isOnMainMenu = false;
                    }
                    case HOW_TO_PLAY -> {
                        Main.howToPlayPanel.open();
                        setVisible(false);
                        isOnMainMenu = false;
                    }
                }
            }

            @Override
            public void mouseReleased(MouseEvent e) {

            }

            @Override
            public void mouseEntered(MouseEvent e) {

            }

            @Override
            public void mouseExited(MouseEvent e) {

            }
        });
    }

    public void open() {
        setVisible(true);
        repositionComponents();
        setComponentsImages();
        isOnMainMenu = true;
    }

    @Override
    public BiMap<Components, Component> getComponentsM() {
        return components;
    }
    @Override
    public void repositionComponents() {
        int w = getWidth();
        int h = getHeight();
        int btnW = 200, btnH = 50;

        components.get(Components.PLAY).setBounds(w/2 - btnW/2, h/2 - 140, btnW, btnH);
        components.get(Components.CREATE_GAME).setBounds(w/2 - btnW/2, h/2 - 60, btnW, btnH);
        components.get(Components.OPTIONS).setBounds(w/2 - btnW/2, h/2 + 20, btnW, btnH);
        components.get(Components.HOW_TO_PLAY).setBounds(w/2 - btnW/2, h/2 + 100, btnW, btnH);
        components.get(Components.QUIT_GAME).setBounds(w/2 - btnW/2, h/2 + 180, btnW, btnH);

        repaint();
    }



    @Override
    public Dimension getPanelSize() {
        return this.getSize();
    }

    public void setComponents() {
        components.put(Components.PLAY, new Button(Components.PLAY, null));
        components.put(Components.CREATE_GAME, new Button(Components.CREATE_GAME, null));
        components.put(Components.OPTIONS, new Button(Components.OPTIONS, null));
        components.put(Components.HOW_TO_PLAY, new Button(Components.HOW_TO_PLAY, null));
        components.put(Components.QUIT_GAME, new Button(Components.QUIT_GAME, null));
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;

        drawComponents(g2);

    }
}