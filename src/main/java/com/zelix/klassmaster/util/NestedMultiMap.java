package com.zelix.klassmaster.util;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class NestedMultiMap {
    public int innerInitialCapacity;
    public int innerListCapacity;
    public boolean concurrent;
    public Map map;

    public NestedMultiMap() {
        this(75, 10, 5, false);
    }

    public NestedMultiMap(int value, boolean flag) {
        this(value, 5, 5, flag);
    }

    public NestedMultiMap(int value, int value2, int bc) {
        this(value, value2, bc, false);
    }

    public NestedMultiMap(boolean flag) {
        this(75, 10, 5, flag);
    }

    public NestedMultiMap(int value) {
        this(value, 10, 5, false);
    }

    public NestedMultiMap(int value, int innerInitialCapacity, int innerListCapacity, boolean concurrent) {
        this.innerInitialCapacity = innerInitialCapacity;
        this.innerListCapacity = innerListCapacity;
        this.concurrent = concurrent;
        if (concurrent) {
            this.map = new ConcurrentHashMap(ZKMUtils.getPrimeCapacity(value));
        } else {
            this.map = ZKMUtils.createHashMap(ZKMUtils.getPrimeCapacity(value));
        }
    }

    public Enumeration keys() {
        return new CollectionSnapshotEnumeration(this.map.keySet());
    }

    public synchronized void clearAll() {
        Iterator iterator = this.map.values().iterator();

        while (iterator.hasNext()) {
            ((ListMultimap) iterator.next()).clear();
        }

        this.map.clear();
    }

    public ListMultimap putMultimap(Object context, Object context2) {
        return (ListMultimap) this.map.put(context, context2);
    }

    public ListMultimap getMultimap(Object context) {
        return (ListMultimap) this.map.get(context);
    }

    public ListMultimap removeMultimap(Object context) {
        return (ListMultimap) this.map.remove(context);
    }

    public Set entrySet() {
        return this.map.entrySet();
    }

    public synchronized void addValues(Object context, Object context2, Collection collection1) {
        ListMultimap listMultimap = (ListMultimap) this.map.get(context);
        if (listMultimap == null) {
            listMultimap = new ListMultimap(false, this.innerInitialCapacity, collection1.size(), this.concurrent);
            this.map.put(context, listMultimap);
        }

        for (Object context3 : collection1) {
            listMultimap.addValue(context2, context3);
        }
    }

    public boolean isEmpty() {
        return this.map.isEmpty();
    }

    public int getKeyCount() {
        return this.map.size();
    }

    public synchronized boolean containsValue(Object context, Object context2, Object context3) {
        ListMultimap listMultimap = (ListMultimap) this.map.get(context);
        return listMultimap == null ? false : listMultimap.containsValue(context2, context3);
    }

    public synchronized List getValues(Object context, Object context2) {
        ListMultimap listMultimap = (ListMultimap) this.map.get(context);
        return listMultimap == null ? null : listMultimap.getValues(context2);
    }

    public synchronized void addValue(Object context, Object context2, Object context3) {
        ListMultimap listMultimap = (ListMultimap) this.map.get(context);
        if (listMultimap == null) {
            listMultimap = new ListMultimap(false, this.innerInitialCapacity, this.innerListCapacity, this.concurrent);
            listMultimap.addValue(context2, context3);
            this.map.put(context, listMultimap);
        } else {
            listMultimap.addValue(context2, context3);
        }
    }

    public boolean containsKey(Object context) {
        return this.map.containsKey(context);
    }

    public Set keySet() {
        return this.map.keySet();
    }

    public synchronized List removeInnerKey(Object context, Object context2) {
        ListMultimap listMultimap = (ListMultimap) this.map.get(context);
        return listMultimap != null ? listMultimap.removeKey(context2) : null;
    }

    public synchronized boolean containsInnerKey(Object context, Object context2) {
        ListMultimap listMultimap = (ListMultimap) this.map.get(context);
        return listMultimap == null ? false : listMultimap.containsKey(context2);
    }

    public synchronized boolean removeValue(Object context, Object context2, Object context3) {
        ListMultimap listMultimap = (ListMultimap) this.map.get(context);
        return listMultimap != null ? listMultimap.removeValue(context2, context3) : false;
    }
}
