package com.zelix.klassmaster.util;

import java.util.ConcurrentModificationException;
import java.util.Enumeration;
import java.util.Iterator;
import java.util.List;

public class MultiMapValueEnumeration implements Enumeration {
    public final ListMultimap multimap;
    public final SyncIndexedSet values;
    public int index;
    public boolean invalidated;

    public MultiMapValueEnumeration(ListMultimap listMultimap, long value, SyntheticAccessorTag syntheticAccessorTag) {
        this(listMultimap);
    }

    private MultiMapValueEnumeration(ListMultimap listMultimap) {
        this.multimap = listMultimap;
        this.invalidated = false;
        this.values = new SyncIndexedSet(listMultimap.map.size() * 5);
        Iterator iterator = listMultimap.map.values().iterator();

        while (iterator.hasNext()) {
            List list1 = (List) iterator.next();
            this.values.addAll(list1);
        }

        this.reset();
    }

    public static void invalidateEnumeration(MultiMapValueEnumeration multiMapValueEnumeration) {
        multiMapValueEnumeration.invalidate();
    }

    public static void resetEnumeration(MultiMapValueEnumeration multiMapValueEnumeration) {
        multiMapValueEnumeration.reset();
    }

    public void reset() {
        if (this.invalidated) {
            throw new ConcurrentModificationException();
        }

        this.index = 0;
    }

    @Override
    public boolean hasMoreElements() {
        if (this.invalidated) {
            throw new ConcurrentModificationException();
        }
        return this.index < this.values.size();
    }

    public void invalidate() {
        this.invalidated = true;
    }

    @Override
    public Object nextElement() {
        if (this.invalidated) {
            throw new ConcurrentModificationException();
        }
        return this.values.getElementAt(this.index++);
    }
}
