package Options;

import java.util.Arrays;
import java.util.Collection;

public class EnumSetting<T extends Enum<T>> extends Setting<T> {

    public EnumSetting(String name, Class<T> clazz, Collection<T> possibleValues, T defaultValue) {
        super(name, clazz, possibleValues, defaultValue);
        this.possibleValues = possibleValues;
    }

    public static <T extends Enum<T>> EnumSetting<T> create(String name, Class<T> clazz, T defaultValue) {
        return new EnumSetting<>(name, clazz, Arrays.asList(clazz.getEnumConstants()), defaultValue);
    }

}
