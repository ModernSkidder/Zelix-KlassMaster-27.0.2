package com.zelix.klassmaster.util;

import java.util.*;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;

public class ThreeKeyMultiMap {
    public boolean concurrent;
    public int nestedCapacity;
    public int innerCapacity;
    public int listCapacity;
    public AbstractMap map;

    public ThreeKeyMultiMap(int value) {
        this(value, 10, 5, 5);
    }

    public ThreeKeyMultiMap(int value, int nestedCapacity, int innerCapacity, boolean flag) {
        this.nestedCapacity = nestedCapacity;
        this.innerCapacity = innerCapacity;
        this.listCapacity = 5;
        if (flag) {
            this.map = new ConcurrentHashMap(ZKMUtils.getPrimeCapacity(value));
        } else {
            this.map = new LinkedHashMap(ZKMUtils.getPrimeCapacity(value));
        }
    }

    public ThreeKeyMultiMap(int value, int value2, int bc) {
        this(75, 10, 5, 5);
    }

    public ThreeKeyMultiMap() {
        this(75, 10, 5);
    }

    public ThreeKeyMultiMap(int value, int value2, int bc, int bd) {
        this(value, 10, 5, true);
    }

    public NestedMultiMap getNestedMultiMap(Object context) {
        return (NestedMultiMap) this.map.get(context);
    }

    public Enumeration keys() {
        return new CollectionSnapshotEnumeration(this.map.keySet());
    }

    public synchronized boolean containsKey(Object context) {
        return this.map.containsKey(context);
    }

    public synchronized boolean containsKeys(Object context, Object context2, Object context3) {
        NestedMultiMap nestedMultiMap = (NestedMultiMap) this.map.get(context);
        return nestedMultiMap == null ? false : nestedMultiMap.containsInnerKey(context2, context3);
    }

    public synchronized Set getEntrySnapshot() {
        LinkedHashSet linkedHashSet = new LinkedHashSet();
        Iterator iterator = this.map.entrySet().iterator();

        while (iterator.hasNext()) {
            Entry entry = (Entry) iterator.next();
            linkedHashSet.add(new SimpleMapEntry(entry.getKey(), entry.getValue()));
        }

        return Collections.unmodifiableSet(linkedHashSet);
    }

    public synchronized void addValue(Object context, Object context2, Object context3, Object context4) {
        NestedMultiMap nestedMultiMap = (NestedMultiMap) this.map.get(context);
        if (nestedMultiMap == null) {
            nestedMultiMap = new NestedMultiMap(this.nestedCapacity, this.innerCapacity, this.listCapacity, this.concurrent);
            nestedMultiMap.addValue(context2, context3, context4);
            this.map.put(context, nestedMultiMap);
        } else {
            nestedMultiMap.addValue(context2, context3, context4);
        }
    }

    public synchronized List getValues(Object context, Object context2, Object context3) {
        NestedMultiMap nestedMultiMap = (NestedMultiMap) this.map.get(context);
        if (nestedMultiMap == null) {
            return null;
        }

        ListMultimap listMultimap = nestedMultiMap.getMultimap(context2);
        return listMultimap == null ? null : listMultimap.getValues(context3);
    }

    public int getKeyCount() {
        return this.map.size();
    }
}
