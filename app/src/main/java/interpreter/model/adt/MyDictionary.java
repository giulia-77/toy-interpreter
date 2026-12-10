package interpreter.model.adt;

import interpreter.exceptions.ADTException;

import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

public class MyDictionary<K, V> implements IDictionary<K, V> {
    private final Map<K, V> map = new HashMap<>();
    //un singur thread poate executa o metodă synchronized pe acel obiect la un moment dat
    @Override
    public synchronized void put(K key, V value) {
        map.put(key, value);
    }

    @Override
    public synchronized V lookup(K key) throws ADTException {
        if (!map.containsKey(key)) {
            throw new ADTException("Key not found: " + key);
        }
        return map.get(key);
    }

    @Override
    public synchronized boolean isDefined(K key) {
        return map.containsKey(key);
    }

    @Override
    public synchronized void update(K key, V value) throws ADTException {
        if (!map.containsKey(key)) {
            throw new ADTException("Key not found for update: " + key);
        }
        map.put(key, value);
    }

    @Override
    public synchronized void remove(K key) throws ADTException {
        if (!map.containsKey(key)) {
            throw new ADTException("Key not found for remove: " + key);
        }
        map.remove(key);
    }

    @Override
    public synchronized Map<K, V> toMap() {
        return Map.copyOf(map);
    }

    @Override
    public synchronized IDictionary<K, V> copy() {
        MyDictionary<K, V> clone = new MyDictionary<>();
        clone.map.putAll(this.map);
        return clone;
    }

    @Override
    public synchronized String toString() {
        return map.entrySet().stream()
                .map(e -> e.getKey() + " --> " + e.getValue())
                .collect(Collectors.joining("\n"));
    }
}