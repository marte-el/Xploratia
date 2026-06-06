package tiles.states.property_enums;

import tiles.Tiles;

import java.util.IdentityHashMap;
import java.util.Map;

public enum FluidsNeighbors{
    NULL,
    GRASS;
    private static Map<Object, FluidsNeighbors> BY_CLASS = null;


    private static Map<Object, FluidsNeighbors> getMap() {
        if (BY_CLASS == null) {
            BY_CLASS = new IdentityHashMap<>();
            BY_CLASS.put(Tiles.GRASS, GRASS);
        }
        return BY_CLASS;
    }

    public static FluidsNeighbors getFromInstance(Object obj) {
        if (obj == null) return NULL;
        return getMap().getOrDefault(obj, NULL);
    }

}
