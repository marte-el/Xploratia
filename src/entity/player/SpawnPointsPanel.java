package entity.player;

import main.GamePanel;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;

public class SpawnPointsPanel extends JPanel {
    Player player;
    public static final int MAX_SPAWN_POINTS = 5;
    final Point[] buttonsCoordinates = new Point[MAX_SPAWN_POINTS];
    static final Point buttonSize = new Point(260, 25);
    public boolean opened;
    boolean replace = false;

    public SpawnPointsPanel(Player player) {
        this.setVisible(false);
        this.setLayout(null);
        this.setOpaque(true);
        this.setBackground(Color.WHITE);
        this.setSize(300, 250);
        this.opened = false;
        this.player = player;
        for (int i = 0; i < MAX_SPAWN_POINTS; i++) {
            buttonsCoordinates[i] = new Point();
            Point p = buttonsCoordinates[i];
            p.x = 20;
            p.y = 60 + i*35;
        }



    }

    public void open() {
        replace = false;
        System.out.println("opened");
        if (player.spawnPoints.isEmpty()) {
            System.out.println("is empty");
            player.respawn();
            player.worldX = 0;
            player.worldY = 0;
            return;
        }
        this.addMouseListener(new MouseListener() {
            @Override
            public void mouseClicked(MouseEvent e) {

            }

            @Override
            public void mousePressed(MouseEvent e) {
                Point p = e.getPoint();
                if (isOnButton(p) && e.getButton() == MouseEvent.BUTTON1) {
                    SpawnPoint sp = getSpawnPointOnMouse(p);
                    if (sp == null) return;
                    Point validSpawnPoint = sp.getValidSpawnPoint();
                    player.worldX = validSpawnPoint.x * GamePanel.tileSize;
                    player.worldY = validSpawnPoint.y * GamePanel.tileSize;
                    player.respawn();
                    close();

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
        this.setVisible(true);
        opened = true;
        repaint();
    }
    public void openForReplace(SpawnPoint newSpawnPoint) {
        player.getWorld().getGp().pauseGame();
        replace = true;
        for (MouseListener l : this.getMouseListeners()) this.removeMouseListener(l);
        this.addMouseListener(new MouseListener() {
            @Override
            public void mouseClicked(MouseEvent e) {

            }

            @Override
            public void mousePressed(MouseEvent e) {
                Point p = e.getPoint();
                if (isOnButton(p) && e.getButton() == MouseEvent.BUTTON1) {
                    SpawnPoint sp = getSpawnPointOnMouse(p);
                    if (sp == null) return;
                    int index = player.spawnPoints.indexOf(sp);
                    if (index != -1) {
                        player.spawnPoints.set(index, newSpawnPoint);
                    }
                    player.getWorld().getGp().resumeGame();
                    close();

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
        this.setVisible(true);
        opened = true;
        repaint();
    }

    public void close() {
        replace = false;
        this.setVisible(false);
        opened = false;
        for (MouseListener listener : this.getMouseListeners()) {
            this.removeMouseListener(listener);
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;

        g2.setFont(new Font("Arial", Font.BOLD, 14));
        g2.setColor(Color.BLACK);
        if (!replace) g2.drawString("Select where do you want to spawn: ", 20, 40);
        else {
            g2.drawString("Select the spawn point you want to", 20, 40);
            g2.drawString("remove: ", 20, 40 + g2.getFontMetrics().getHeight());
        }

        Point mouseLoc = MouseInfo.getPointerInfo().getLocation();
        SpawnPoint mouseSp = getSpawnPointOnMouse(mouseLoc);
        for (int i = 0; i < MAX_SPAWN_POINTS; i++) {
            SpawnPoint sp = null;
            if (i < player.spawnPoints.size()) sp = player.spawnPoints.get(i);
            Point coordinate = buttonsCoordinates[i];
            if (mouseSp == sp) {
                g2.setColor(new Color(174, 174, 135));
                g2.fillRoundRect(coordinate.x, coordinate.y, buttonSize.x, buttonSize.y, 10, 10);
                g2.setColor(new Color(50, 50, 50));
                g2.drawRoundRect(coordinate.x, coordinate.y, buttonSize.x, buttonSize.y, 10, 10);
            } else {
                g2.setColor(new Color(255, 255, 200));
                g2.fillRoundRect(coordinate.x, coordinate.y, buttonSize.x, buttonSize.y, 10, 10);
                g2.setColor(Color.BLACK);
                g2.drawRoundRect(coordinate.x, coordinate.y, buttonSize.x, buttonSize.y, 10, 10);

            }
            g2.setColor(Color.BLACK);
            if (sp != null) {
                g2.drawString(sp.name + ": (" + sp.x + ", " + sp.y + ")", coordinate.x + 4, coordinate.y + buttonSize.y - 5);
            } else {
                g2.drawString("Empty Spawn Point " + i, coordinate.x + 4, coordinate.y + buttonSize.y - 5);
            }
        }
    }

    private SpawnPoint getSpawnPointOnMouse(Point p) {
        int index = getSpawnPointIndexOnMouse(p);
        if (index == -1) return null;
        else return player.spawnPoints.get(index);
    }
    private int getSpawnPointIndexOnMouse(Point p) {
        for (int i = 0; i < MAX_SPAWN_POINTS; i++) {
            Point bPoint = buttonsCoordinates[i];
            if (p.x < bPoint.x + buttonSize.x && p.x > bPoint.x && p.y < bPoint.y + buttonSize.y && p.y > bPoint.y) {
                return i;
            }
        }
        return -1;
    }
    private boolean isOnButton(Point p) {
        return getSpawnPointOnMouse(p) != null;
    }

}
