package HUD.main_menu.options;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.util.List;

public class KeyBindsContentPanel extends JPanel {

    List<KeyBindButton> buttons;
    KeyBindsPanel menu;
    KeyBindButton selectedKB = null;
    KeyListener keyListener = new KeyListener() {
        @Override
        public void keyTyped(KeyEvent e) {
        }

        @Override
        public void keyPressed(KeyEvent e) {
            int typed = e.getKeyCode();
            selectedKB.setting.setValue(typed);
            selectedKB.setImage();
            selectedKB.selected = false;
            selectedKB = null;
            repaint();
        }

        @Override
        public void keyReleased(KeyEvent e) {

        }
    };

    public KeyBindsContentPanel(KeyBindsPanel menu) {
        this.menu = menu;
        this.buttons = menu.buttons;

        addMouseListener(new MouseListener() {
            @Override
            public void mouseClicked(MouseEvent e) {

            }

            @Override
            public void mousePressed(MouseEvent e) {
                Point click = e.getPoint();
                KeyBindButton button = getButtonOn(click);
                if (button == null) {
                    if (selectedKB != null) selectedKB.selected = false;
                    selectedKB = null;
                    removeKeyListener(keyListener);
                    menu.requestFocusInWindow();
                    repaint();
                    return;
                } else if (button != selectedKB) {
                    if (selectedKB != null) selectedKB.selected = false;
                    selectedKB = button;
                }
                requestFocusInWindow();

                addKeyListener(keyListener);
                button.click(e.getPoint());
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

    public void update() {
        this.buttons = menu.buttons;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        update();
        for (int i = 0; i < buttons.size(); i++) {
            KeyBindButton button = buttons.get(i);
            button.setImage();
            button.imageRect.y = i*(KeyBindButton.HEIGHT+10);
            button.rect.y = i*(KeyBindButton.HEIGHT+10);
            g2.drawImage(button.getImage(), 0, i*(KeyBindButton.HEIGHT+10), null);
        }

    }
    private KeyBindButton getButtonOn(Point click) {
        return buttons.stream().filter(b -> b.rect.contains(click)).findFirst().orElse(null);
    }
}
