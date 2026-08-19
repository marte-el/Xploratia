package Options;

import java.util.Collection;

public abstract class Setting<T> {

    Class<T> clazz;
    String name;
    Collection<T> possibleValues;
    T value;

    public Setting(String name, Class<T> clazz, Collection<T> possibleValues, T value) {
        this.name = name;
        this.clazz = clazz;
        this.possibleValues = possibleValues;
        this.value = value;
    }

    public T getValue() {
        return value;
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

    public Setting<T> setValue(T value) {
        this.value = value;
        return this;
    }

    public String getReadableName() {
        String readable = name.replace('_', ' ');
        StringBuilder sb = new StringBuilder(readable);
        sb.setCharAt(0, Character.toUpperCase(sb.charAt(0)));
        for (int i = 1; i < sb.length(); i++) {
            if (sb.charAt(i - 1) == ' ') {
                sb.setCharAt(i, Character.toUpperCase(sb.charAt(i)));
            }
        }
        return sb.toString();
    }

}
