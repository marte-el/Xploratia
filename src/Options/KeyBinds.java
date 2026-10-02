package Options;

import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.List;

public class KeyBinds {
    public static List<KeyBindSetting> BINDS = new ArrayList<>();

    public static KeyBindSetting WALK_FORWARD = register("walk_forward", KeyEvent.VK_W);
    public static KeyBindSetting WALK_BACKWARD = register("walk_backward", KeyEvent.VK_S);
    public static KeyBindSetting WALK_LEFT = register("walk_left", KeyEvent.VK_A);
    public static KeyBindSetting WALK_RIGHT = register("walk_right", KeyEvent.VK_D);

    public static KeyBindSetting OPEN_INVENTORY = register("open_inventory", KeyEvent.VK_E);
    public static KeyBindSetting DROP = register("drop", KeyEvent.VK_Q);
    public static KeyBindSetting SAVE_WORLD = register("save_world", KeyEvent.VK_J);

    public static KeyBindSetting FIRST_HOTBAR_SLOT = register("first_hotbar_slot", KeyEvent.VK_1);
    public static KeyBindSetting SECOND_HOTBAR_SLOT = register("second_hotbar_slot", KeyEvent.VK_2);
    public static KeyBindSetting THIRD_HOTBAR_SLOT = register("third_hotbar_slot", KeyEvent.VK_3);
    public static KeyBindSetting FOURTH_HOTBAR_SLOT = register("fourth_hotbar_slot", KeyEvent.VK_4);
    public static KeyBindSetting FIFTH_HOTBAR_SLOT = register("fifth_hotbar_slot", KeyEvent.VK_5);
    public static KeyBindSetting SIXTH_HOTBAR_SLOT = register("sixth_hotbar_slot", KeyEvent.VK_6);
    public static KeyBindSetting SEVENTH_HOTBAR_SLOT = register("seventh_hotbar_slot", KeyEvent.VK_7);
    public static KeyBindSetting EIGHTH_HOTBAR_SLOT = register("eighth_hotbar_slot", KeyEvent.VK_8);
    public static KeyBindSetting NINTH_HOTBAR_SLOT = register("ninth_hotbar_slot", KeyEvent.VK_9);

    private static KeyBindSetting register(String name, int value) {
        KeyBindSetting setting = new KeyBindSetting(name, value);
        BINDS.add(setting);
        return setting;
    }

}
