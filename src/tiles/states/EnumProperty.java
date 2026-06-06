package tiles.states;

import java.util.Arrays;
import java.util.Collection;

public class EnumProperty<T extends Enum<T>> extends Property<T> {

    public EnumProperty(String name, Class<T> clazz, Collection<T> possibleValues) {
        super(name, clazz, possibleValues);
        this.possibleValues = possibleValues;
    }


    public static <T extends Enum<T>> EnumProperty<T> create(String name, Class<T> clazz) {
        return new EnumProperty<>(name, clazz, Arrays.asList(clazz.getEnumConstants()));
    }
}
