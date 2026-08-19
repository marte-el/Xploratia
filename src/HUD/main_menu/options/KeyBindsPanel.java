package HUD.main_menu.options;

import HUD.main_menu.*;
import HUD.main_menu.Button;
import HUD.main_menu.Component;
import HUD.main_menu.TextField;
import Options.KeyBindSetting;
import Options.KeyBinds;
import main.Main;
import util.BiMap;

import javax.swing.*;
import javax.swing.plaf.basic.BasicScrollBarUI;
import java.awt.*;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.util.ArrayList;
import java.util.List;

public class KeyBindsPanel extends JPanel implements MenuPanel, SettingsPanel {

    public BiMap<Components, Component> components = new BiMap<>();
    public boolean isOnPlayPanel = false;
    JScrollPane scroll = new JScrollPane();
    KeyBindsContentPanel binds = new KeyBindsContentPanel(this);
    List<KeyBindButton> buttons = new ArrayList<>();
    List<EnumSettingButton<?>> enums = new ArrayList<>();
    List<IntegerSettingButton> integers = new ArrayList<>();
    List<BooleanSettingButton> booleans = new ArrayList<>();
    MenuPanel ancestorPanel;

    public KeyBindsPanel() {
        setVisible(false);
        setOpaque(true);
        setLayout(null);
        setBackground(new Color(158, 94, 2));
        setComponents();
        repositionComponents();
        setComponentsImages();
        add(scroll);
        scroll.add(binds);
        scroll.setViewportView(binds);
        binds.repaint();
        scroll.setVerticalScrollBar(getScrollBar());
        scroll.setBorder(BorderFactory.createEmptyBorder());
        binds.setBackground(new Color(158, 94, 2));
        this.addMouseListener(new MouseListener() {
            @Override
            public void mouseClicked(MouseEvent e) {

            }

            @Override
            public void mousePressed(MouseEvent e) {
                Point click = e.getPoint();
                Components buttonPressed = getButtonOn(click);
                if (buttonPressed == Components.CANCEL) {
                    close();
                    Main.gamePanel.requestFocusInWindow();
                    ancestorPanel.open();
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
        setComponents();
        repositionComponents();
        setComponentsImages();
        setSettingsImages();
    }

    public JScrollBar getScrollBar() {
        JScrollBar bar = new JScrollBar();
        bar.setPreferredSize(new Dimension(6, 0));
        bar.setUnitIncrement(32);
        bar.setUI(new BasicScrollBarUI() {
                      @Override
                      protected void configureScrollBarColors() {
                          thumbColor = new Color(150, 150, 150);
                      }

                      @Override
                      protected JButton createDecreaseButton(int orientation) {
                          return emptyButton();
                      }

                      @Override
                      protected JButton createIncreaseButton(int orientation) {
                          return emptyButton();
                      }

                      private JButton emptyButton() {
                          JButton btn = new JButton();
                          btn.setPreferredSize(new Dimension(0, 0));
                          return btn;
                      }

                      @Override
                      protected void paintThumb(Graphics g, JComponent c, Rectangle r) {
                          Graphics2D g2 = (Graphics2D) g;
                          g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                          g2.setColor(thumbColor);
                          g2.fillRect(r.x, r.y, r.width, r.height);
                      }

                      @Override
                      protected void paintTrack(Graphics g, JComponent c, Rectangle r) {
                      }
                  }
        );
        return bar;

    }

    public void close() {
        getLabels().forEach(TextField::reset);
        setVisible(false);
        setFocusable(false);
        isOnPlayPanel = false;
    }

    public void open(MenuPanel ancestor) {
        ancestorPanel = ancestor;
        buttons = new ArrayList<>();
        for (KeyBindSetting setting : KeyBinds.BINDS) {
            buttons.add(new KeyBindButton(null, setting));
        }
        setVisible(true);
        repositionComponents();
        setComponentsImages();
        binds.revalidate();
        scroll.revalidate();
        binds.setPreferredSize(new Dimension(KeyBindButton.WIDTH+10, buttons.size()*(KeyBindButton.HEIGHT+10)));
        isOnPlayPanel = true;
    }

    @Override
    public BiMap<Components, Component> getComponentsM() {
        return components;
    }

    @Override
    public Dimension getPanelSize() {
        return this.getSize();
    }

    @Override
    public void setComponents() {
        components.put(Components.CANCEL, new Button(Components.CANCEL, null));

    }

    @Override
    public void repositionComponents() {
        Dimension size = getPanelSize();
        int w = size.width;
        int h = size.height;
        int btnW = KeyBindButton.WIDTH, btnH = KeyBindButton.HEIGHT;
        BiMap<Components, Component> components = getComponentsM();
        components.get(Components.CANCEL).setBounds(w/2 - 410/2, h - 50 - 30, 410, 50);
        binds.setBounds(0, 0, btnW, buttons.size()*(btnH+10));
        scroll.setBounds(w/2 - btnW/2, 70, btnW+20, h - 110 - 50);
        for (int i = 0; i < buttons.size(); i++) {
            buttons.get(i).setBounds(0, i*(btnH+10), btnW, btnH);
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g;

        drawComponents(g2);

        binds.repaint();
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
}
