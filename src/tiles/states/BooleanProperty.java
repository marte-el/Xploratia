package tiles.states;

import java.util.Collection;
import java.util.List;

public class BooleanProperty extends Property<Boolean>{

    public BooleanProperty(String name, Collection<Boolean> possibleValues) {
        super(name, Boolean.class, possibleValues);
        this.possibleValues = possibleValues;
    }

    public static BooleanProperty create(String name) {
        return new BooleanProperty(name, List.of(true, false));
    }
}
