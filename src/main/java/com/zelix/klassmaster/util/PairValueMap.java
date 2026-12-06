package com.zelix.klassmaster.util;

import java.util.Collection;
import java.util.Map;
import java.util.Set;

public class PairValueMap implements Map {
    public Map map = ZKMUtils.createHashMap();

    @Override
    public Collection values() {
        return this.map.values();
    }

    @Override
    public boolean containsKey(Object context) {
        return this.map.containsKey(context);
    }

    @Override
    public Object get(Object context) {
        return this.getPair(context);
    }

    @Override
    public Object put(Object context, Object objectPair) {
        return this.putPairValue(context, (ObjectPair) objectPair);
    }

    @Override
    public boolean isEmpty() {
        return this.map.isEmpty();
    }

    @Override
    public Object remove(Object context) {
        return this.removePair(context);
    }

    @Override
    public Set entrySet() {
        return this.map.entrySet();
    }

    public ObjectPair putPair(Object context, Object objectPair2, Object objectPair3) {
        ObjectPair objectPair = new ObjectPair(objectPair2, objectPair3);
        return ((com.zelix.klassmaster.util.ObjectPair) (this.map.put(context, objectPair)));
    }

    @Override
    public Set keySet() {
        return this.map.keySet();
    }

    @Override
    public int size() {
        return this.map.size();
    }

    @Override
    public void putAll(Map map1) {
        this.map.putAll(map1);
    }

    @Override
    public boolean containsValue(Object context) {
        return this.map.containsValue(context);
    }

    public ObjectPair putPairValue(Object context, Object context2) {
        return (ObjectPair) this.map.put(context, context2);
    }

    public ObjectPair removePair(Object context) {
        return (ObjectPair) this.map.remove(context);
    }

    public ObjectPair getPair(Object context) {
        return (ObjectPair) this.map.get(context);
    }

    @Override
    public void clear() {
        this.map.clear();
    }
}
