package HUD.main_menu;

import files_managers.SavesManager;
import main.Main;
import world.World;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class WorldsPanel extends JPanel {

    List<WorldButton> buttons = new ArrayList<>();
    PlayMenu menu;

    public WorldsPanel(PlayMenu menu) {
        this.menu = menu;
        addMouseListener(new MouseListener() {
            @Override
            public void mouseClicked(MouseEvent e) {

            }

            @Override
            public void mousePressed(MouseEvent e) {
                Point click = e.getPoint();
                WorldButton wb = getButtonOn(click);
                if (wb == null) return;
                World world;
                try {
                    world = SavesManager.getWorldAtPath(wb.worldName);
                } catch (IOException ex) {
                    throw new RuntimeException(ex);
                }
                menu.close();
                Main.initGame(world, wb.worldName);
                Main.loadingGameMenu.open();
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

    public void update() {
        this.buttons = menu.buttons;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        update();
        for (int i = 0; i < buttons.size(); i++) {
            WorldButton wb = buttons.get(i);
            wb.setImage();
            wb.setBounds(0, i*(WorldButton.btnH+1), WorldButton.btnW, WorldButton.btnH);
            g2.drawImage(wb.getImage(), 0, i*(WorldButton.btnH+1), null);
        }

    }
    private WorldButton getButtonOn(Point click) {
        return buttons.stream().filter(b -> b.rect.contains(click)).findFirst().orElse(null);
    }
}
