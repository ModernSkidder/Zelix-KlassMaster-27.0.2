package com.zelix.klassmaster.util;

import java.util.Enumeration;
import java.util.Map;
import java.util.Set;

public class MultiMapTable {
    public Map map;

    public MultiMapTable(int value) {
        this.map = ZKMUtils.createHashMap(value);
    }

    public int getKeyCount() {
        return this.map.size();
    }

    public void clear() {
        this.map.clear();
    }

    public PairMultiMap getPairMultiMap(Object context) {
        return (PairMultiMap) this.map.get(context);
    }

    public Set entrySet() {
        return this.map.entrySet();
    }

    public void addEntry(Object context, Object context2, Object context3, Object context4) {
        PairMultiMap pairMultiMap = (PairMultiMap) this.map.get(context);
        if (pairMultiMap == null) {
            pairMultiMap = new PairMultiMap();
            this.map.put(context, pairMultiMap);
        }

        pairMultiMap.addPair(context2, context3, context4);
    }

    public Enumeration keys() {
        long value = 137000840253142L;
        value = 91899041683623L ^ value;
        Set set2 = this.map.keySet();
        Set set1 = set2;
        return new CollectionSnapshotEnumeration(set1);
    }
}
