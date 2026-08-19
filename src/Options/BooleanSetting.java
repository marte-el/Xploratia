package Options;

import java.util.Collection;
import java.util.List;

public class BooleanSetting extends Setting<Boolean> {


    public BooleanSetting(String name, Collection<Boolean> possibleValues, boolean defaultValue) {
        super(name, Boolean.class, possibleValues, defaultValue);
        this.possibleValues = possibleValues;
    }

    public static BooleanSetting create(String name, boolean defaultValue) {
        return new BooleanSetting(name, List.of(true, false), defaultValue);
    }
}
