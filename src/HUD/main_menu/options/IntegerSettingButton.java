package HUD.main_menu.options;

import HUD.main_menu.Button;
import HUD.main_menu.Components;
import Options.IntegerSetting;
import main.Main;

import java.awt.*;
import java.awt.image.BufferedImage;

public class IntegerSettingButton extends Button {

    int value;
    IntegerSetting setting;
    Font titleFont = new Font("Arial", Font.BOLD, 20);

    public IntegerSettingButton(Components type, Rectangle rectangle, IntegerSetting setting) {
        super(type, rectangle);
        this.value = setting.getValue();
        this.setting = setting;
    }

    @Override
    public void setImage() {
        BufferedImage raw = new BufferedImage(imageRect.width+9, imageRect.height+9 + 30, BufferedImage.TRANSLUCENT);
        Graphics2D g2 = raw.createGraphics();
        g2.setStroke(new BasicStroke(3));
        g2.setColor(Color.LIGHT_GRAY);
        g2.drawRect(relativeRectPos.x + 3, relativeRectPos.y + 3, rect.width, rect.height);
        g2.setColor(Color.DARK_GRAY);
        g2.fillRect(relativeRectPos.x, relativeRectPos.y, rect.width, rect.height);
        g2.setColor(Color.GRAY);
        g2.drawRect(relativeRectPos.x, relativeRectPos.y, rect.width, rect.height);
        g2.setFont(titleFont);
        String title = setting.getReadableName();
        int xPix = (int)(((double)(value - setting.getMin())/ (double) (setting.getMax() - setting.getMin())) * (rect.width-10));
        g2.fillRect(xPix, 36, 10, rect.height-4);
        g2.setColor(Color.BLACK);
        g2.setStroke(new BasicStroke(2));
        g2.drawRect(xPix, 36, 10, rect.height-4);
        g2.setColor(Color.WHITE);
        g2.drawString(title + ": " + value, 0, g2.getFontMetrics().getHeight()+2);
        g2.dispose();
        this.image = raw;
    }

    @Override
    public void click(Point mouseClick) {
        int x = mouseClick.x;
        int min = setting.getMin();
        int max = setting.getMax();
        this.value = (int) Math.floor(((double) x / (double) (rect.width-6)) * (double) (max - min)) + min;
        value = Math.min(value, max);
        value = Math.max(value, min);
        setting.setValue(value);
        setImage();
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
