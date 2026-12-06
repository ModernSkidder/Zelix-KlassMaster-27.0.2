package com.zelix.klassmaster.util;

import java.util.*;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;

public class TwoKeyMap {
    public boolean linked;
    private boolean concurrent;
    private int outerCapacity;
    private int innerCapacity;
    private Map map;

    public TwoKeyMap(boolean flag) {
        this(75, 15, flag);
    }

    public TwoKeyMap(boolean flag, boolean flag2) {
        this(true, 75, 15, false);
    }

    public TwoKeyMap() {
        this(75, 15, false);
    }

    public TwoKeyMap(int value, int value2, boolean flag) {
        this(false, value, value2, flag);
    }

    public TwoKeyMap(int value, int value2) {
        this(value, value2, false);
    }

    public TwoKeyMap(int value, boolean flag) {
        this(value, 15, false);
    }

    public TwoKeyMap(boolean linked, int value, int value2, boolean concurrent) {
        this.linked = linked;
        this.concurrent = concurrent;
        this.outerCapacity = ZKMUtils.getPrimeCapacity(value);
        this.innerCapacity = ZKMUtils.getPrimeCapacity(value2);
        if (linked) {
            this.map = new LinkedHashMap(this.outerCapacity);
        } else if (concurrent) {
            this.map = new ConcurrentHashMap(this.outerCapacity);
        } else {
            this.map = ZKMUtils.createHashMap(this.outerCapacity);
        }
    }

    public TwoKeyMap(int value) {
        this(value, 15, false);
    }

    public TwoKeyMap deepCopy() {
        int count = this.map.size();
        TwoKeyMap twoKeyMap1 = new TwoKeyMap(this.linked, count * 2 + 1, this.innerCapacity, this.concurrent);
        Iterator iterator = this.map.entrySet().iterator();

        while (iterator.hasNext()) {
            Entry entry = (Entry) iterator.next();
            Map map1 = (Map) entry.getValue();
            Map map2 = this.copyInnerMap(map1);
            twoKeyMap1.putInnerMap(entry.getKey(), map2);
        }

        return twoKeyMap1;
    }

    public int getValueCount() {
        int value = 0;
        Iterator iterator = this.map.values().iterator();

        while (iterator.hasNext()) {
            Map map1 = (Map) iterator.next();
            if (map1 != null) {
                value += map1.size();
            }
        }

        return value;
    }

    public Object getValue(Object context, Object context2) {
        Map map1 = (Map) this.map.get(context);
        return map1 == null ? null : map1.get(context2);
    }

    public boolean isEmpty() {
        return this.map.isEmpty();
    }

    public Enumeration innerMaps() {
        return Collections.enumeration(this.map.values());
    }

    public Map getInnerMap(Object context) {
        return (Map) this.map.get(context);
    }

    public int getKeyCount() {
        return this.map.size();
    }

    private Map createInnerMap() {
        if (this.linked) {
            return new LinkedHashMap(this.innerCapacity);
        }
        return this.concurrent ? new ConcurrentHashMap(this.innerCapacity) : ZKMUtils.createHashMap(this.innerCapacity);
    }

    public Set entrySet() {
        return this.map.entrySet();
    }

    public Map copyOf(Map map1) {
        return this.copyInnerMap(map1);
    }

    public Object removeValue(Object context, Object context2) {
        Object context3 = null;
        Map map1 = (Map) this.map.get(context);
        if (map1 != null) {
            context3 = map1.remove(context2);
            if (map1.size() == 0) {
                this.map.remove(context);
            }
        }

        return context3;
    }

    public boolean containsKeys(Object context, Object context2) {
        Map map1 = (Map) this.map.get(context);
        return map1 == null ? false : map1.containsKey(context2);
    }

    public Map removeInnerMap(Object context) {
        return (Map) this.map.remove(context);
    }

    public Enumeration keys() {
        return Collections.enumeration(this.map.keySet());
    }

    public Enumeration distinctValues() {
        HashSet hashSet = ZKMUtils.createHashSet();
        Iterator iterator = this.map.values().iterator();

        while (iterator.hasNext()) {
            Iterator iterator1 = ((Map) iterator.next()).values().iterator();

            while (iterator1.hasNext()) {
                hashSet.add(iterator1.next());
            }
        }

        return Collections.enumeration(hashSet);
    }

    public Map copyInnerMap(Map map1) {
        if (this.linked) {
            return new LinkedHashMap(map1);
        }
        return this.concurrent ? new ConcurrentHashMap(map1) : ZKMUtils.copyToHashMap(map1);
    }

    public Set keySet() {
        return this.map.keySet();
    }

    public void clear() {
        Iterator iterator = this.map.values().iterator();

        while (iterator.hasNext()) {
            ((Map) iterator.next()).clear();
        }

        this.map.clear();
    }

    public boolean containsKey(Object context) {
        return this.map.containsKey(context);
    }

    public Map putInnerMap(Object context, Map map1) {
        return ((java.util.Map) (this.map.put(context, this.copyInnerMap(map1))));
    }

    public Object putValue(Object context, Object context2, Object context3) {
        Object context4 = null;
        Map map1 = (Map) this.map.get(context);
        if (map1 == null) {
            map1 = this.createInnerMap();
            map1.put(context2, context3);
            this.map.put(context, map1);
        } else {
            context4 = map1.put(context2, context3);
        }

        return context4;
    }
}
