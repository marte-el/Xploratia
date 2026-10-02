package HUD.main_menu;

import files_managers.SavesManager;
import main.Main;
import util.BiMap;
import world.World;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class CreateGamePanel extends JPanel implements MenuPanel {

    public BiMap<Components, Component> components = new BiMap<>();
    public boolean isOnCreateGamePanel = false;
    private TextField selectedLabel = null;

    public CreateGamePanel() {
        setVisible(false);
        setOpaque(true);
        setLayout(null);
        setBackground(new Color(158, 94, 2));
        setComponents();
        repositionComponents();
        setComponentsImages();
        this.addKeyListener(new KeyListener() {
            @Override
            public void keyTyped(KeyEvent e) {
                repaint();
            }

            @Override
            public void keyPressed(KeyEvent e) {
                repaint();
            }

            @Override
            public void keyReleased(KeyEvent e) {

            }
        });

        this.addMouseListener(new MouseListener() {
            @Override
            public void mouseClicked(MouseEvent e) {

            }

            @Override
            public void mousePressed(MouseEvent e) {
                Point click = e.getPoint();
                Components buttonPressed = getButtonOn(click);
                if (selectedLabel != null) removeKeyListener(selectedLabel);
                setLabelsUnselected();
                if (buttonPressed == null) {
                    selectedLabel = null;
                    repaint();
                    return;
                }
                switch (buttonPressed) {
                    case WORLD_NAME_LABEL -> {
                        selectedLabel = (TextField) components.get(Components.WORLD_NAME_LABEL);
                        addKeyListener(selectedLabel);
                    }
                    case WORLD_SEED_LABEL -> {
                        selectedLabel = (TextField) components.get(Components.WORLD_SEED_LABEL);
                        addKeyListener(selectedLabel);
                    }
                    case CANCEL -> {
                        close();
                        Main.mainMenuPanel.open();
                    }
                    case CONFIRM_AND_CREATE_WORLD -> {
                        selectedLabel = null;
                        TextField name = (TextField) components.get(Components.WORLD_NAME_LABEL);
                        TextField seed = (TextField) components.get(Components.WORLD_SEED_LABEL);
                        long seedValue = seed.contains.hashCode();
                        if (seed.contains.isBlank()) seedValue = (long) (Math.random() * 100000000000L);
                        World world;
                        String wldName = name.contains.replaceAll("[\\\\/:*?\"<>|\\n\\r\\t]", "").trim();
                        String basePath = "saves/" + wldName;
                        String path = basePath;
                        Path folder = Path.of(path);
                        int i = 1;
                        while (Files.exists(folder)) {
                            path = basePath + " (" + i + ")";
                            folder = Path.of(path);
                            i++;
                        }
                        try {
                            world = SavesManager.createWorld(wldName, Main.mainMenuPanel.gp, seedValue);
                        } catch (IOException ex) {
                            throw new RuntimeException(ex);
                        }
                        close();
                        Main.initGame(world, wldName);
                        Main.loadingGameMenu.open();
                    }
                }
                if (selectedLabel != null) {
                    selectedLabel.selected = true;
                    selectedLabel.setImage();
                }
                repaint();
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

    public void close() {
        selectedLabel = null;
        getLabels().forEach(TextField::reset);
        setVisible(false);
        setFocusable(false);
        isOnCreateGamePanel = false;
    }

    public void open() {
        setVisible(true);
        setFocusable(true);
        requestFocusInWindow();
        isOnCreateGamePanel = true;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;

        drawComponents(g2);

    }

    @Override
    public BiMap<Components, Component> getComponentsM() {
        return components;
    }

    @Override
    public Dimension getPanelSize() {
        return this.getSize();
    }

    public void setComponents() {
        components.put(Components.CONFIRM_AND_CREATE_WORLD, new Button(Components.CONFIRM_AND_CREATE_WORLD, null));
        components.put(Components.CANCEL, new Button(Components.CANCEL, null));
        components.put(Components.WORLD_NAME_LABEL, new TextField(Components.WORLD_NAME_LABEL, null));
        components.put(Components.WORLD_SEED_LABEL, new TextField(Components.WORLD_SEED_LABEL, null));
    }

    @Override
    public void repositionComponents()  {
        Dimension size = getPanelSize();
        int w = size.width;
        int h = size.height;
        int btnW = 410, btnH = 50;
        BiMap<Components, Component> components = getComponentsM();
        components.get(Components.CONFIRM_AND_CREATE_WORLD).setBounds(w/2 + 10, h - btnH - 30, btnW, btnH);
        components.get(Components.CANCEL).setBounds(w/2 - btnW - 10, h - btnH - 30, btnW, btnH);
        components.get(Components.WORLD_NAME_LABEL).setBounds(w/2 - btnW/2, h/2 - btnH - 30, btnW, btnH);
        components.get(Components.WORLD_SEED_LABEL).setBounds(w/2 - btnW/2, h/2 - btnH + 80, btnW, btnH);
    }

}
