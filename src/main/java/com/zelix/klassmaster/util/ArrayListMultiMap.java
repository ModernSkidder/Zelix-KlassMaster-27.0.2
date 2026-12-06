package com.zelix.klassmaster.util;

import java.util.*;
import java.util.Map.Entry;

public class ArrayListMultiMap {
    public int initialListCapacity = 5;
    public OrderedIndexedMap map;

    public ArrayListMultiMap(int value, int value2) {
        this.initialListCapacity = 5;
        this.map = new OrderedIndexedMap(value);
    }

    public ArrayListMultiMap(int value) {
        this(value, 5);
    }

    public ArrayListMultiMap() {
        this(75, 5);
    }

    @Override
    public Object clone() {
        int count = this.map.size();
        ArrayListMultiMap arrayListMultiMap1 = new ArrayListMultiMap(count);
        Iterator iterator = this.map.entrySet().iterator();

        while (iterator.hasNext()) {
            Entry entry = (Entry) iterator.next();
            ArrayList arrayList = new ArrayList((Collection) entry.getValue());
            arrayListMultiMap1.putValues(entry.getKey(), arrayList);
        }

        return arrayListMultiMap1;
    }

    public synchronized Enumeration keys() {
        return this.map.keyEnumeration();
    }

    public boolean containsKey(Object context) {
        return this.map.containsKey(context);
    }

    public void addValue(Object context, Object context2) {
        java.util.List arrayList = (List) this.map.get(context);
        if (arrayList == null) {
            arrayList = new ArrayList(this.initialListCapacity);
            arrayList.add(context2);
            this.map.put(context, arrayList);
        } else {
            arrayList.add(context2);
        }
    }

    public void putValues(Object context, Object context2) {
        this.map.put(context, context2);
    }

    public int getKeyCount() {
        return this.map.size();
    }

    public List getValues(Object context) {
        return (List) this.map.get(context);
    }
}
