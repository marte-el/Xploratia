package HUD.main_menu.options;

import HUD.main_menu.Component;
import HUD.main_menu.Components;
import HUD.main_menu.MenuPanel;
import files_managers.SavesManager;
import main.GamePanel;
import main.Main;
import util.BiMap;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.io.IOException;

public class PauseGamePanel extends JPanel implements MenuPanel {

    public BiMap<Components, Component> components = new BiMap<>();
    public boolean isOnPauseGamePanel = false;

    public PauseGamePanel() {
        setOpaque(false);
        setVisible(false);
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
                    case RESUME_GAME -> {
                        Main.gamePanel.resumeGame();
                        setVisible(false);
                        isOnPauseGamePanel = false;
                    }
                    case SAVE_AND_QUIT -> {
                        GamePanel gp = Main.gamePanel;
                        try {
                            SavesManager.saveWorld(gp.world, gp.worldName);
                        } catch (IOException ex) {
                            throw new RuntimeException(ex);
                        }
                        gp.stopGameThread();
                        Main.mainMenuPanel.open();
                        setVisible(false);
                        isOnPauseGamePanel = false;
                    }
                    case OPTIONS -> {
                        Main.inGameOptionsPanel.open();
                        setVisible(false);
                        isOnPauseGamePanel = false;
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
        Main.gamePanel.pauseGame();
        setVisible(true);
        repositionComponents();
        setComponentsImages();
        isOnPauseGamePanel = true;
    }

    @Override
    public BiMap<Components, Component> getComponentsM() {
        return components;
    }

    @Override
    public void repositionComponents() {
        int w = getWidth();
        int h = getHeight();
        int btnW = 400, btnH = 50;

        components.get(Components.RESUME_GAME).setBounds(w / 2 - btnW / 2, h / 2 - 140, btnW, btnH);
        components.get(Components.OPTIONS).setBounds(w / 2 - btnW / 2, h / 2 - 60, btnW, btnH);
        components.get(Components.SAVE_AND_QUIT).setBounds(w / 2 - btnW / 2, h / 2 + 20, btnW, btnH);

        repaint();
    }


    @Override
    public Dimension getPanelSize() {
        return this.getSize();
    }

    public void setComponents() {
        components.put(Components.RESUME_GAME, new HUD.main_menu.Button(Components.RESUME_GAME, null));
        components.put(Components.OPTIONS, new HUD.main_menu.Button(Components.OPTIONS, null));
        components.put(Components.SAVE_AND_QUIT, new HUD.main_menu.Button(Components.SAVE_AND_QUIT, null));
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;

        drawComponents(g2);

    }
}
