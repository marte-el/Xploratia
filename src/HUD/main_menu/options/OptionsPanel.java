package HUD.main_menu.options;

import HUD.main_menu.Button;
import HUD.main_menu.Component;
import HUD.main_menu.Components;
import HUD.main_menu.MenuPanel;
import HUD.main_menu.TextField;
import Options.Settings;
import main.Main;
import util.BiMap;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.event.MouseMotionListener;
import java.util.ArrayList;
import java.util.List;

public class OptionsPanel extends JPanel implements MenuPanel, SettingsPanel {

    public BiMap<Components, Component> components = new BiMap<>();
    public boolean isOnOptionsMenu = false;

    List<EnumSettingButton<?>> enums = new ArrayList<>();
    List<IntegerSettingButton> integers = new ArrayList<>();
    List<BooleanSettingButton> booleans = new ArrayList<>();

    IntegerSettingButton selectedDragging = null;
    MouseListener mouseListener = new MouseListener() {
        @Override
        public void mouseClicked(MouseEvent e) {

        }

        @Override
        public void mousePressed(MouseEvent e) {
            Point click = e.getPoint();
            Components buttonPressed = getButtonOn(click);
            if (buttonPressed == null) {
                Button b = getButtonOnSetting(click);
                if (b == null) return;
                if (b instanceof IntegerSettingButton integer) selectedDragging = integer;
                Point localClick = new Point(click.x - b.rect.x, click.y - b.rect.y);
                b.click(localClick);
                repaint();
                return;
            }

            switch (buttonPressed) {
                case KEY_BINDS -> {
                    Main.keyBindsPanel.open(Main.optionsPanel);
                    close();
                    isOnOptionsMenu = false;
                }
                case CANCEL -> {
                    Main.mainMenuPanel.open();
                    close();
                    isOnOptionsMenu = false;
                }
            }
            repaint();
        }

        @Override
        public void mouseReleased(MouseEvent e) {
            selectedDragging = null;
        }

        @Override
        public void mouseEntered(MouseEvent e) {

        }

        @Override
        public void mouseExited(MouseEvent e) {

        }
    };

    public OptionsPanel() {
        setOpaque(true);
        setBackground(new Color(50, 184, 50));
        setVisible(false);
        setComponents();
        repositionComponents();
        setComponentsImages();
        this.addMouseListener(mouseListener);
        addMouseMotionListener(new MouseMotionListener() {
            @Override
            public void mouseDragged(MouseEvent e) {
                Point click = e.getPoint();
                if (selectedDragging == null) return;
                Point localClick = new Point(click.x - selectedDragging.rect.x, click.y - selectedDragging.rect.y);
                System.out.println(localClick);
                selectedDragging.click(localClick);
                repaint();
            }

            @Override
            public void mouseMoved(MouseEvent e) {

            }
        });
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


        booleans.get(0).setBounds(w/2 - btnW/2, h/2 - 170, btnW, btnH);
        booleans.get(1).setBounds(w/2 - btnW/2, h/2 - 100, btnW, btnH);
        integers.getFirst().setBounds(w/2 - btnW/2, h/2 - 40, btnW, btnH);
        components.get(Components.KEY_BINDS).setBounds(w/2 - btnW - 10, h/2 + 100, btnW, btnH);
        components.get(Components.CANCEL).setBounds(w/2 + 10, h/2 + 100, btnW, btnH);

        repaint();
    }
    public void close() {
        getLabels().forEach(TextField::reset);
        setVisible(false);
        setFocusable(false);
        Settings.saveSettings();
        isOnOptionsMenu = false;
    }

    public void open() {
        setVisible(true);
        setFocusable(true);
        requestFocusInWindow();
        repositionComponents();
        setComponentsImages();
        isOnOptionsMenu = true;
    }


    @Override
    public Dimension getPanelSize() {
        return this.getSize();
    }

    public void setComponents() {
        integers.add(new IntegerSettingButton(Components.INTEGER_SETTING, null, Settings.viewDistance));
        booleans.add(new BooleanSettingButton(Components.BOOLEAN_SETTING, null, Settings.tutorialEnabled));
        booleans.add(new BooleanSettingButton(Components.BOOLEAN_SETTING, null, Settings.debug));
        components.put(Components.KEY_BINDS, new Button(Components.KEY_BINDS, null));
        components.put(Components.CANCEL, new Button(Components.CANCEL, null));
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;

        drawComponents(g2);
        drawSettings(g2);

    }

    @Override
    public List<EnumSettingButton<?>> getEnums() {
        return enums;
    }

    @Override
    public List<BooleanSettingButton> getBooleans() {
        return booleans;
    }

    @Override
    public List<IntegerSettingButton> getIntegers() {
        return integers;
    }

    @Override
    public void setComponentsImages() {
        MenuPanel.super.setComponentsImages();
        setSettingsImages();

    }
}
