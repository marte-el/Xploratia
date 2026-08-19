package HUD.main_menu;

import main.Main;

import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.image.BufferedImage;

public class TextField extends Component implements KeyListener {

    public String contains = "";
    public int position;
    public static final int MAX_CHARS = 30;
    public String title;
    public boolean selected = false;
    Font titleFont = new Font("Arial", Font.BOLD, 20);

    public TextField(Components type, Rectangle rectangle) {
        super(rectangle);
        title = type.name;
        position = 0;
    }
    public TextField(Components type, Rectangle rectangle, Font titleFont) {
        super(rectangle);
        title = type.name;
        position = 0;
        this.titleFont = titleFont;
    }
    @Override
    public void setImage() {
        BufferedImage raw = new BufferedImage(imageRect.width+9, imageRect.height+9 + 30, BufferedImage.TRANSLUCENT);
        Graphics2D g2 = raw.createGraphics();
        g2.setStroke(new BasicStroke(3));
        g2.setColor(Color.LIGHT_GRAY);
        g2.drawRect(relativeRectPos.x+3, relativeRectPos.y+3, rect.width, rect.height);
        g2.setColor(Color.BLACK);
        g2.fillRect(relativeRectPos.x, relativeRectPos.y, rect.width, rect.height);
        g2.setColor(Color.GRAY);
        g2.drawRect(relativeRectPos.x, relativeRectPos.y, rect.width, rect.height);
        g2.setFont(titleFont);
        FontMetrics fm = g2.getFontMetrics();
        int stringX = 0;
        if (position != 0) {
            stringX = fm.stringWidth(contains.substring(0, position));
        }
        g2.setColor(Color.WHITE);
        g2.drawString(contains, 20, rect.height-10 + relativeRectPos.y);
        if (selected) g2.fillRect(stringX+20, relativeRectPos.y + 10, 6, rect.height-20);
        g2.drawString(title, 0, 25);
        g2.dispose();
        this.image = raw;
    }

    public void setContains(String contains) {
        this.contains = contains;
        position = contains.length();
    }

    public void removeCharFromContains() {
        if (contains.isEmpty() || position <= 0) return;
        StringBuilder sb = new StringBuilder(contains);
        sb.deleteCharAt(position - 1);
        position--;
        contains = sb.toString();
    }
    public void subtractCharFromContains() {
        if (contains.isEmpty() || position >= contains.length()) return;
        StringBuilder sb = new StringBuilder(contains);
        sb.deleteCharAt(position);
        contains = sb.toString();
    }

    public void addCharToContains(char character) {
        if (contains.length() >= MAX_CHARS) return;
        StringBuilder sb = new StringBuilder(contains);
        sb.insert(position, character);
        position++;
        contains = sb.toString();
    }
    public void addStringToContains(String str) {
        if (contains.length()+str.length() > MAX_CHARS) {
            str = str.substring(MAX_CHARS-contains.length());
        }
        StringBuilder sb = new StringBuilder(contains);
        sb.insert(position, str);
        position += str.length();
        contains = sb.toString();
    }

    public void reset() {
        contains = "";
        position = 0;
    }


    @Override
    public void keyTyped(KeyEvent e) {
        if (!selected) return;
        if (e.getKeyChar() == KeyEvent.VK_BACK_SPACE) {
            removeCharFromContains();
        } else if (e.getKeyChar() == KeyEvent.VK_DELETE) {
            subtractCharFromContains();
        } else if (e.getKeyCode() == KeyEvent.VK_LEFT) {
            position--;
        } else if (e.getKeyCode() == KeyEvent.VK_RIGHT) {
            position++;
        } else {
            addCharToContains(e.getKeyChar());
        }
        setImage();
    }

    @Override
    public void keyPressed(KeyEvent e) {
        switch (e.getKeyCode()) {
            case KeyEvent.VK_LEFT  -> position = Math.max(0, position - 1);
            case KeyEvent.VK_RIGHT -> position = Math.min(contains.length(), position + 1);
        }
        setImage();
    }

    @Override
    public void keyReleased(KeyEvent e) {

    }

    @Override
    public void setBounds(int x, int y, int w, int h) {
        FontMetrics fm = Main.layeredPane.getFontMetrics(titleFont);
        int height = fm.getHeight();
        int totalHeight = 2 * height + 30;
        super.setBounds(x, y, w, totalHeight);
        rect = new Rectangle(x, y + height + 10, w, height+20);
        relativeRectPos = new Point(0, height + 10);
    }
}
