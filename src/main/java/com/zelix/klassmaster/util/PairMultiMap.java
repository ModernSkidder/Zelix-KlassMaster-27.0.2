package com.zelix.klassmaster.util;

import java.util.Enumeration;
import java.util.List;
import java.util.Set;

public class PairMultiMap {
    public ListMultimap multimap;

    public PairMultiMap(int value, boolean flag) {
        this.multimap = new ListMultimap(value, false);
    }

    public PairMultiMap() {
        this(false);
    }

    public PairMultiMap(int value) {
        this(value, false);
    }

    public PairMultiMap(boolean flag) {
        this.multimap = new ListMultimap(flag);
    }

    public void clear() {
        this.multimap.clear();
    }

    public int getKeyCount() {
        return this.multimap.getKeyCount();
    }

    public Enumeration keys() {
        return new CollectionSnapshotEnumeration(this.multimap.keySet());
    }

    public Set keySet() {
        return this.multimap.keySet();
    }

    public void addPair(Object context, Object objectPair2, Object objectPair3) {
        ObjectPair objectPair = new ObjectPair(objectPair2, objectPair3);
        this.multimap.addValue(context, objectPair);
    }

    public boolean isEmpty() {
        return this.multimap.isEmpty();
    }

    public List getPairs(Object context) {
        return this.multimap.getValues(context);
    }

    public Set entrySet() {
        return this.multimap.entrySet();
    }

    public int getPairCount() {
        return this.multimap.getValueCount();
    }
}
