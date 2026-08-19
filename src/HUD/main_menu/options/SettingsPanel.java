package HUD.main_menu.options;


import HUD.main_menu.Button;

import java.awt.*;
import java.util.List;

public interface SettingsPanel {
    List<EnumSettingButton<?>> getEnums();
    List<BooleanSettingButton> getBooleans();
    List<IntegerSettingButton> getIntegers();
    default void setSettingsImages() {
        getBooleans().forEach(BooleanSettingButton::setImage);
        getIntegers().forEach(IntegerSettingButton::setImage);
        getEnums().forEach(EnumSettingButton::setImage);
    }

    default Button getButtonOnSetting(Point click) {
        Button result = null;
        List<EnumSettingButton<?>> enums = getEnums().stream().filter(b -> b.rect.contains(click)).toList();
        if (!enums.isEmpty()) result = enums.getFirst();

        if (result != null) return result;
        List<BooleanSettingButton> booleans = getBooleans().stream().filter(b -> b.rect.contains(click)).toList();
        if (!booleans.isEmpty()) result = booleans.getFirst();

        if (result != null) return result;
        List<IntegerSettingButton> integers = getIntegers().stream().filter(b -> b.rect.contains(click)).toList();
        if (!integers.isEmpty()) result = integers.getFirst();
        return result;
    }

    default void drawSettings(Graphics2D g2) {
        getEnums().forEach(b -> g2.drawImage(b.getImage(), b.imageRect.x, b.imageRect.y, null));
        getIntegers().forEach(b -> g2.drawImage(b.getImage(), b.imageRect.x, b.imageRect.y, null));
        getBooleans().forEach(b -> g2.drawImage(b.getImage(), b.imageRect.x, b.imageRect.y, null));

    }
}
