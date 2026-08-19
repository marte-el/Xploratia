package HUD.main_menu.options;

import HUD.main_menu.Button;
import HUD.main_menu.Components;
import main.Main;

import java.awt.*;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.util.Arrays;

public class InGameOptionsPanel extends OptionsPanel {

    public InGameOptionsPanel() {
        super();
        setOpaque(false);
        Arrays.stream(getMouseListeners()).forEach(this::removeMouseListener);
        mouseListener = new MouseListener() {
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
                        Main.keyBindsPanel.open(Main.inGameOptionsPanel);
                        close();
                        isOnOptionsMenu = false;
                    }
                    case CANCEL -> {
                        Main.pauseGamePanel.open();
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
        addMouseListener(mouseListener);
    }

    @Override
    public void open() {
        super.open();
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setColor(Color.WHITE);
        g2.setFont(new Font("Arial", Font.BOLD, 30));
        int offsetX = g2.getFontMetrics().stringWidth("Pause")/2;
        g2.drawString("Pause", getWidth()/2 - offsetX, 100);
    }
}
