package Options;

import java.util.ArrayList;
import java.util.List;

public class Settings {
    public static List<Setting<?>> OPTIONS = new ArrayList<>();

    public static List<KeyBindSetting> BINDS = KeyBinds.BINDS;
    public static BooleanSetting tutorialEnabled = register("tutorial", true);
    public static BooleanSetting debug = register("debug", false);
    public static IntegerSetting viewDistance = register("view_distance", 15, 100);


    private static IntegerSetting register(String name, int min, int max) {
        IntegerSetting set = IntegerSetting.createOfRange(name, min, max);
        OPTIONS.add(set);
        return set;
    }
    private static BooleanSetting register(String name, boolean defaultValue) {
        BooleanSetting set = BooleanSetting.create(name, defaultValue);
        OPTIONS.add(set);
        return set;
    }
    private static <T extends Enum<T>> EnumSetting<T> register(String name, Class<T> clazz, T defaultValue) {
        EnumSetting<T> set = EnumSetting.create(name, clazz, defaultValue);
        OPTIONS.add(set);
        return set;
    }

    public static void saveSettings() {

    }
}
