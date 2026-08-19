package HUD.main_menu.options;

import HUD.main_menu.Button;
import HUD.main_menu.Components;
import Options.KeyBindSetting;

import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import java.nio.file.Path;

public class KeyBindButton extends Button {

    public Path path;
    public String name;
    public static final Components type = Components.KEY_BINDS;
    public boolean selected = false;
    Font titleFont = new Font("Arial", Font.BOLD, 20);
    public static final int WIDTH = 400, HEIGHT = 50;
    KeyBindSetting setting;

    public KeyBindButton(Rectangle rectangle, KeyBindSetting setting) {
        super(type, rectangle);
        this.name = setting.getReadableName();
        this.backgroundColor = type.backgroundColor;
        this.setting = setting;
    }
    public KeyBindButton(Rectangle rectangle, KeyBindSetting setting, Font titleFont) {
        super(type, rectangle);
        this.name = setting.getReadableName();
        this.backgroundColor = type.backgroundColor;
        this.titleFont = titleFont;
        this.setting = setting;
    }

    @Override
    public void setImage() {
        BufferedImage raw = new BufferedImage(imageRect.width+9, imageRect.height+9, BufferedImage.TRANSLUCENT);
        Graphics2D g2 = raw.createGraphics();
        g2.setStroke(new BasicStroke(3));
        if (selected) g2.setColor(Color.WHITE);
        else g2.setColor(Color.LIGHT_GRAY);
        System.out.println(relativeRectPos);
        g2.drawRect(relativeRectPos.x+3, relativeRectPos.y + 3, rect.width, rect.height);
        g2.setColor(Color.LIGHT_GRAY);
        g2.fillRect(relativeRectPos.x, relativeRectPos.y, rect.width, rect.height);
        g2.setColor(Color.BLACK);
        g2.drawRect(relativeRectPos.x, relativeRectPos.y, rect.width, rect.height);
        g2.setColor(Color.WHITE);
        g2.setFont(titleFont);
        FontMetrics fm = g2.getFontMetrics();
        int strHeight = fm.getHeight();
        g2.drawString(name, 2, rect.height/2 + strHeight/2);

        g2.setFont(new Font("Arial", Font.BOLD, 16));
        FontMetrics fm2 = g2.getFontMetrics();

        g2.setColor(Color.BLACK);
        String charValue = KeyEvent.getKeyText(setting.getValue());
        int charLength = fm2.stringWidth(charValue);
        int charHeight = fm2.getHeight();

        g2.drawString(charValue, relativeRectPos.x + rect.width/2 - charLength/2, rect.height/2 + charHeight/2);

        g2.dispose();
        this.image = raw;
    }

    @Override
    public void click(Point mouseClick) {
        selected = true;
        setImage();
    }

    @Override
    public void setBounds(int x, int y, int w, int h) {
        w = WIDTH;
        h = HEIGHT;
        super.setBounds(x, y, w, h);
        int rectWidth = 75;
        relativeRectPos = new Point(w - rectWidth, 0);
        rect = new Rectangle(x + relativeRectPos.x, y + relativeRectPos.y, rectWidth, h);
    }
}
