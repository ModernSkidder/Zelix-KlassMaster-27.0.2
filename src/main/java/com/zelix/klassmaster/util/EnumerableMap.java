package com.zelix.klassmaster.util;

import java.util.*;

public class EnumerableMap implements Map {
    public Map map;

    public EnumerableMap() {
        this.map = ZKMUtils.createHashMap(13);
    }

    public EnumerableMap(Map map1) {
        if (map1 == null) {
            this.map = ZKMUtils.createHashMap(13);
        } else {
            this.map = map1;
        }
    }

    @Override
    public Object remove(Object context) {
        throw new UnsupportedOperationException();
    }

    @Override
    public final Object get(Object context) {
        return this.map.get(context);
    }

    @Override
    public final int size() {
        return this.map.size();
    }

    @Override
    public void putAll(Map map1) {
        throw new UnsupportedOperationException();
    }

    @Override
    public Set keySet() {
        return new NonNullSet(this.map.keySet());
    }

    @Override
    public Object put(Object context, Object context2) {
        throw new UnsupportedOperationException();
    }

    @Override
    public final boolean containsKey(Object context) {
        return this.map.containsKey(context);
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public final boolean containsValue(Object context) {
        return this.map.containsValue(context);
    }

    @Override
    public Set entrySet() {
        return Collections.unmodifiableSet(this.map.entrySet());
    }

    @Override
    public final boolean isEmpty() {
        return this.map.isEmpty();
    }

    public final Map copyMap() {
        return ZKMUtils.copyToHashMap(this.map);
    }

    @Override
    public final synchronized Collection values() {
        return Collections.unmodifiableCollection(this.map.values());
    }

    public final synchronized Enumeration keys() {
        return Collections.enumeration(this.map.keySet());
    }
}
