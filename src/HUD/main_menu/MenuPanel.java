package HUD.main_menu;

import util.BiMap;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public interface MenuPanel {
    BiMap<Components, Component> getComponentsM();
    Dimension getPanelSize();
    void setComponents();
    void repositionComponents();
    default void setComponentsImages() {
        for (Component b : getComponentsM().values()) {
            b.setImage();
        }
    }
    default void drawComponents(Graphics2D g2) {
        for (Component b : getComponentsM().values()) {
            if (b instanceof TextField tf) {
                g2.drawImage(tf.getImage(), tf.imageRect.x, tf.imageRect.y, null);
            } else g2.drawImage(b.getImage(), b.imageRect.x, b.imageRect.y, null);
        }
    }
    default Components getButtonOn(Point click) {
        for (Map.Entry<Components, Component> button : getComponentsM().entrySet()) {
            if (button.getValue().rect.contains(click)) return button.getKey();
        }
        return null;
    }
    default void setLabelsUnselected() {
        for (Component c : getComponentsM().values()) {
            if (c instanceof TextField tf) {
                tf.selected = false;
                tf.setImage();
            }
        }
    }

    default List<TextField> getLabels() {
        List<TextField> result = new ArrayList<>();
        for (Component c : getComponentsM().values()) {
            if (c instanceof TextField tf) {
                result.add(tf);
            }
        }
        return result;
    }
    default void open(){

    }



}
