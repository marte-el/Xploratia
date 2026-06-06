package tiles.states;

import tiles.Tile;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

public class TileStateContext {

    private final Tile tile;
    private final Map<Property<?>, Object> values = new LinkedHashMap<>();

    public TileStateContext(Tile tile) {
        this.tile = tile;
    }

    public TileStateContext(TileStateContext other) {
        this.tile = other.tile;
        this.values.putAll(other.values);
    }

    public Tile getTile() {
        return tile;
    }

    public void setAllBool(boolean value) {
        for (Map.Entry<Property<?>, Object> entry : values.entrySet()) {
            entry.setValue(value);
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof TileStateContext)) return false;
        TileStateContext other = (TileStateContext) o;
        return tile.equals(other.tile) && values.equals(other.values);
    }

    @Override
    public int hashCode() {
        return Objects.hash(tile, values);
    }

    public <T extends Comparable<T>> TileStateContext setValue(Property<T> property, T value) {
        values.put(property, value);
        return this;
    }

    public Map<Property<?>, Object> getValues() {
        return values;
    }

    @SuppressWarnings("unchecked")
    public <T extends Comparable<T>> T getValue(Property<?> property) {
        return (T) values.get(property);
    }
    @Override
    public String toString() {
        StringBuilder str = new StringBuilder("Context: ");
        for (Map.Entry<Property<?>, Object> entry : values.entrySet()) {
            str.append(entry.getKey().getName());
            str.append("=");
            str.append(entry.getValue());
            str.append(",");
        }
        return str.toString();
    }



}
