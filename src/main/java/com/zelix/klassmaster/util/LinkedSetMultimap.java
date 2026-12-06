package com.zelix.klassmaster.util;

import java.util.*;
import java.util.Map.Entry;

public class LinkedSetMultimap extends SetMultiMap {
    public LinkedSetMultimap() {
        super(new LinkedHashMap(ZKMUtils.getPrimeCapacity(75)));
    }

    private LinkedSetMultimap(int value) {
        super(new LinkedHashMap(ZKMUtils.getPrimeCapacity(value)));
    }

    @Override
    public Map createMap(int value) {
        return new LinkedHashMap(value);
    }

    @Override
    public SetMultiMap deepCopy() {
        int count = this.map.size();
        LinkedSetMultimap linkedSetMultimap1 = new LinkedSetMultimap(count * 2 + 1);
        Iterator iterator = this.map.entrySet().iterator();

        while (iterator.hasNext()) {
            Entry entry = (Entry) iterator.next();
            Set set1 = (Set) entry.getValue();
            LinkedHashSet linkedHashSet = new LinkedHashSet(set1);
            linkedSetMultimap1.putValueSet(entry.getKey(), linkedHashSet);
        }

        return linkedSetMultimap1;
    }

    @Override
    public Set createValueSet(int value) {
        return new LinkedHashSet(value);
    }
}
