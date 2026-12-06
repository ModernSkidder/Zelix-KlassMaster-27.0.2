package com.zelix.klassmaster.util;

import java.util.IdentityHashMap;
import java.util.Set;

public class IdentityMapWrapper {
    private final IdentityHashMap map;

    public IdentityMapWrapper() {
        this.map = new IdentityHashMap();
    }

    public IdentityMapWrapper(int value) {
        this.map = new IdentityHashMap(ZKMUtils.getPrimeCapacity(value));
    }

    public Object remove(Object context) {
        return this.map.remove(context);
    }

    public int size() {
        return this.map.size();
    }

    public Set keySet() {
        return this.map.keySet();
    }

    public void clear() {
        this.map.clear();
    }

    public boolean isEmpty() {
        return this.map.isEmpty();
    }

    public boolean containsKey(Object context) {
        return this.map.containsKey(context);
    }

    public Object put(Object context, Object context2) {
        return this.map.put(context, context2);
    }

    public Object get(Object context) {
        return this.map.get(context);
    }
}
