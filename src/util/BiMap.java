package util;

import java.util.*;

public class BiMap<K, V> {
    private final Map<K, V> forward = new LinkedHashMap<>();
    private final Map<V, K> inverse = new LinkedHashMap<>();

    public void put(K key, V value) {
        forward.put(key, value);
        inverse.put(value, key);
    }

    public V get(K key) {
        return forward.get(key);
    }
    public K getKey(V value) {
        return inverse.get(value);
    }
    public boolean containsKey(K key) {
        return forward.containsKey(key);
    }
    public boolean containsValue(V val) {
        return inverse.containsKey(val);
    }
    public void remove(K key) {
        V val = forward.remove(key);
        if (val != null) inverse.remove(val);
    }
    public Set<Map.Entry<K, V>> entrySet() {
        return forward.entrySet();
    }

    public Collection<V> values() {
        return forward.values();
    }

    public int size() {
        return forward.size();
    }

}
