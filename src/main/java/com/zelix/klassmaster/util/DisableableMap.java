package com.zelix.klassmaster.util;

import java.util.*;

public class DisableableMap implements Map {
    static {
        try {
            staticInit();
        } catch (Exception exception) {
            throw new ExceptionInInitializerError(exception);
        }
    }

    public boolean disabled;
    public Map map;

    public DisableableMap(DisableableMap disableableMap1) {
        this.disabled = disableableMap1.disabled;
        if (!this.disabled) {
            this.map = ZKMUtils.copyToHashMap(disableableMap1);
        }
    }

    public DisableableMap(boolean disabled) {
        this.disabled = disabled;
        if (!disabled) {
            this.map = ZKMUtils.createHashMap(13);
        }
    }

    private static void staticInit() {}

    @Override
    public Object put(Object context, Object context2) {
        return this.disabled ? null : this.map.put(context, context2);
    }

    @Override
    public final synchronized Collection values() {
        if (this.disabled) {
            return Collections.emptyList();
        }

        ArrayList arrayList = new ArrayList(this.map.size());
        Iterator iterator = this.map.entrySet().iterator();

        while (iterator.hasNext()) {
            arrayList.add(((Entry) iterator.next()).getValue());
        }

        return arrayList;
    }

    public boolean isDisabled() {
        return this.disabled;
    }

    @Override
    public Object remove(Object context) {
        return this.disabled ? null : this.map.remove(context);
    }

    @Override
    public final boolean containsKey(Object context) {
        return this.disabled ? false : this.map.containsKey(context);
    }

    @Override
    public final int size() {
        return this.disabled ? 0 : this.map.size();
    }

    @Override
    public Set entrySet() {
        return this.disabled ? Collections.emptySet() : this.map.entrySet();
    }

    @Override
    public final Object get(Object context) {
        return this.disabled ? null : this.map.get(context);
    }

    @Override
    public void clear() {
        if (!this.disabled) {
            this.map.clear();
        }
    }

    @Override
    public final boolean isEmpty() {
        return this.disabled ? true : this.map.isEmpty();
    }

    @Override
    public void putAll(Map map1) {
        if (!this.disabled) {
            this.map.putAll(map1);
        }
    }

    @Override
    public Set keySet() {
        return this.disabled ? Collections.emptySet() : this.map.keySet();
    }

    @Override
    public final boolean containsValue(Object context) {
        return this.disabled ? false : this.map.containsValue(context);
    }
}
