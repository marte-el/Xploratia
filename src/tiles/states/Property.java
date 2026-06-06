package tiles.states;

import java.util.Collection;

public abstract class Property<T> {

    Class<T> clazz;
    String name;
    Collection<T> possibleValues;

    public Property(String name, Class<T> clazz, Collection<T> possibleValues) {
        this.name = name;
        this.clazz = clazz;
        this.possibleValues = possibleValues;
    }

    public Collection<T> getPossibleValues() {
        return possibleValues;
    }

    public Class<T> getClazz() {
        return clazz;
    }

    public String getName() {
        return name;
    }

}
