package Options;

import java.util.ArrayList;

public class KeyBindSetting extends IntegerSetting {

    public KeyBindSetting(String name, int defaultValue) {
        super(name, new ArrayList<>(), defaultValue);
        setValue(defaultValue);
    }

    public boolean isValid(Integer value) {
        return value >= 0 && value <= 65535; // valida sin lista
    }

    public KeyBindSetting setValue(int value) {
        this.value = value;
        return this;
    }

    public Integer getCode() {
        return value;
    }

    public static KeyBindSetting create(String name, int value) {
        return new KeyBindSetting(name, value);
    }
}
