package HUD.main_menu.options;

import HUD.main_menu.Button;
import HUD.main_menu.Components;
import Options.BooleanSetting;

import java.awt.*;
import java.awt.image.BufferedImage;

public class BooleanSettingButton extends Button {

    boolean value;
    Color FALSE = new Color(213, 0, 0);
    Color TRUE = new Color(0, 191, 0);
    Color LIGHT_TRUE = new Color(118, 250, 118);
    Color LIGHT_FALSE = new Color(250, 118, 118);
    BooleanSetting setting;

    public BooleanSettingButton(Components type, Rectangle rectangle, BooleanSetting setting) {
        super(type, rectangle);
        this.value = setting.getValue();
        this.setting = setting;
    }

    @Override
    public void setImage() {
        BufferedImage raw = new BufferedImage(rect.width+9, rect.height+9, BufferedImage.TRANSLUCENT);
        Graphics2D g2 = raw.createGraphics();
        g2.setStroke(new BasicStroke(3));

        if (value) g2.setColor(LIGHT_TRUE);
        else g2.setColor(LIGHT_FALSE);

        g2.drawRoundRect(6, 6, rect.width, rect.height, 16, 16);

        if (value) g2.setColor(TRUE);
        else g2.setColor(FALSE);

        g2.fillRoundRect(3,3, rect.width, rect.height, 16, 16);
        g2.setColor(Color.BLACK);
        g2.drawRoundRect(3, 3, rect.width, rect.height, 16, 16);
        g2.setFont(new Font("Arial", Font.BOLD, 20));
        FontMetrics fm = g2.getFontMetrics();
        String name = setting.getReadableName();
        String state = value ? "Enabled" : "Disabled";
        String total = name + " " + state;
        int stringX = rect.width/2 - fm.stringWidth(total)/2;
        g2.drawString(total, stringX, rect.height-17);
        g2.dispose();
        this.image = raw;
    }

    @Override
    public void click(Point mouseClick) {
        this.value = !value;
        setting.setValue(value);
        setImage();
    }
}
