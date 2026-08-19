package HUD.main_menu.options;

import HUD.main_menu.Button;
import HUD.main_menu.Components;
import Options.EnumSetting;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.Arrays;

public class EnumSettingButton<T extends Enum<T>> extends Button {

    T value;
    EnumSetting<T> setting;
    Class<T> clazz;

    public EnumSettingButton(Components type, Rectangle rectangle, EnumSetting<T> setting) {
        super(type, rectangle);
        this.value = setting.getValue();
        this.clazz = setting.getClazz();
        this.setting = setting;
    }

    @Override
    public void setImage() {
        BufferedImage raw = new BufferedImage(rect.width+9, rect.height+9, BufferedImage.TRANSLUCENT);
        Graphics2D g2 = raw.createGraphics();
        g2.setStroke(new BasicStroke(3));


        g2.setColor(Color.LIGHT_GRAY);
        g2.drawRoundRect(6, 6, rect.width, rect.height, 16, 16);
        g2.setColor(Color.GRAY);
        g2.fillRoundRect(3,3, rect.width, rect.height, 16, 16);
        g2.setColor(Color.BLACK);
        g2.drawRoundRect(3, 3, rect.width, rect.height, 16, 16);
        g2.setFont(new Font("Arial", Font.BOLD, 20));
        FontMetrics fm = g2.getFontMetrics();
        String name = setting.getReadableName();
        int stringX = rect.width/2 - fm.stringWidth(name)/2;

        g2.drawString(name, stringX, rect.height-17);
        g2.dispose();
        this.image = raw;
    }

    @Override
    public void click(Point mouseClick) {
        T[] constants = clazz.getEnumConstants();
        int index = Arrays.stream(constants).toList().indexOf(value);
        int newIndex = (index+1) % constants.length;
        this.value = constants[newIndex];
        setting.setValue(value);
        setImage();
    }
}
