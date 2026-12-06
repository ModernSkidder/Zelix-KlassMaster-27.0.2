package com.zelix.klassmaster.util;

import java.util.Iterator;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;

public class TwoKeySetMultiMap {
    public final int innerCapacity;
    public final int valueSetCapacity;
    public Map map;

    public TwoKeySetMultiMap(int value, int value2) {
        this(75, 10, 16);
    }

    public TwoKeySetMultiMap(int value, int innerCapacity, int valueSetCapacity) {
        this.innerCapacity = innerCapacity;
        this.valueSetCapacity = valueSetCapacity;
        this.map = ZKMUtils.createHashMap(ZKMUtils.getPrimeCapacity(value));
    }

    public TwoKeySetMultiMap() {
        this(75, 10);
    }

    public Set entrySet() {
        return this.map.entrySet();
    }

    public SetMultiMap flattenToSetMultiMap() {
        SetMultiMap setMultiMap = new SetMultiMap(this.map.size());
        Iterator iterator = this.entrySet().iterator();

        while (iterator.hasNext()) {
            Entry entry = (Entry) iterator.next();
            Object key = entry.getKey();

            for (Object context : ((SetMultiMap) entry.getValue()).keySet()) {
                setMultiMap.addValue(key, context);
            }
        }

        return setMultiMap;
    }

    public Set getValues(Object context, Object context2) {
        SetMultiMap setMultiMap = (SetMultiMap) this.map.get(context);
        return setMultiMap == null ? null : setMultiMap.getValues(context2);
    }

    public boolean addValue(Object context, Object context2, Object context3) {
        SetMultiMap setMultiMap = (SetMultiMap) this.map.get(context);
        if (setMultiMap == null) {
            setMultiMap = new SetMultiMap(this.innerCapacity, this.valueSetCapacity);
            boolean flag = setMultiMap.addValue(context2, context3);
            this.map.put(context, setMultiMap);
            return flag;
        }
        return setMultiMap.addValue(context2, context3);
    }

    public NestedMultimapView toNestedMultimapView() {
        NestedMultiMap nestedMultiMap = new NestedMultiMap(this.map.size() * 2);
        Iterator iterator = this.entrySet().iterator();

        while (iterator.hasNext()) {
            Entry entry = (Entry) iterator.next();
            Iterator iterator1 = ((SetMultiMap) entry.getValue()).entrySet().iterator();

            while (iterator1.hasNext()) {
                Entry entry1 = (Entry) iterator1.next();

                for (Object context : (Set) entry1.getValue()) {
                    nestedMultiMap.addValue(entry.getKey(), entry1.getKey(), context);
                }
            }
        }

        return new NestedMultimapView(nestedMultiMap);
    }

    public SetMultiMap getSetMultiMap(Object context) {
        return (SetMultiMap) this.map.get(context);
    }
}
