package HUD.main_menu;

import files_managers.SavesManager;
import main.Main;
import util.BiMap;

import javax.swing.*;
import javax.swing.plaf.basic.BasicScrollBarUI;
import java.awt.*;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class PlayMenu extends JPanel implements MenuPanel {

    public BiMap<Components, Component> components = new BiMap<>();
    public boolean isOnPlayPanel = false;
    JScrollPane scroll = new JScrollPane();
    WorldsPanel worlds = new WorldsPanel(this);
    List<WorldButton> buttons = new ArrayList<>();

    public PlayMenu() {
        setVisible(false);
        setOpaque(true);
        setLayout(null);
        setBackground(new Color(158, 94, 2));
        setComponents();
        repositionComponents();
        setComponentsImages();
        add(scroll);
        scroll.add(worlds);
        scroll.setViewportView(worlds);
        worlds.repaint();
        scroll.setVerticalScrollBar(getScrollBar());
        scroll.setBorder(BorderFactory.createEmptyBorder());
        worlds.setBackground(new Color(158, 94, 2));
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
                    Main.mainMenuPanel.open();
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

    public void open() {
        List<Path> sorted = SavesManager.getSortedWorlds();
        buttons = new ArrayList<>(sorted.size());
        for (Path p : sorted) {
            WorldButton button;
            try {
                button = new WorldButton(null, p.getFileName().toString(), Files.getLastModifiedTime(p).toInstant(), p);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
            buttons.add(button);
        }
        setVisible(true);
        repositionComponents();
        setComponentsImages();
        worlds.setPreferredSize(new Dimension(WorldButton.btnW, buttons.size() * (WorldButton.btnH + 2)));
        worlds.revalidate();
        scroll.revalidate();
        worlds.setPreferredSize(new Dimension(WorldButton.btnW+10, buttons.size()*(WorldButton.btnH+2)));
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
        int btnW = WorldButton.btnW, btnH = WorldButton.btnH;
        int bW = 410, bH = 50;
        BiMap<Components, Component> components = getComponentsM();
        components.get(Components.CANCEL).setBounds(w/2 - bW/2, h - bH - 30, bW, bH);
        worlds.setBounds(0, 0, btnW, buttons.size()*(WorldButton.btnH+2));
        scroll.setBounds(w/2 - btnW/2, 70, btnW+20, h - 110 - bH);
        for (WorldButton wb : buttons) {
            wb.setBounds(0, 0, btnW, btnH);
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g;

        drawComponents(g2);

        worlds.repaint();
    }
}
