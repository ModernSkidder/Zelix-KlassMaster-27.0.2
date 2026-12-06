package com.zelix.klassmaster.util;

import java.util.Collection;
import java.util.Iterator;
import java.util.Set;

public class IdentityHashSet implements Set {
    private final IdentityMapWrapper map = new IdentityMapWrapper();

    public IdentityHashSet() {}

    public IdentityHashSet(int value) {}

    @Override
    public boolean retainAll(Collection collection1) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(Object context) {
        return this.map.remove(context) != null;
    }

    @Override
    public boolean contains(Object context) {
        return this.map.containsKey(context);
    }

    @Override
    public Iterator iterator() {
        return this.map.keySet().iterator();
    }

    @Override
    public Object[] toArray(Object[] objects) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean containsAll(Collection collection1) {
        for (Object context : collection1) {
            if (!this.map.containsKey(context)) {
                return false;
            }
        }

        return true;
    }

    @Override
    public boolean addAll(Collection collection1) {
        boolean flag = false;

        for (Object context : collection1) {
            if (this.map.put(context, context) == null) {
                flag = true;
            }
        }

        return flag;
    }

    @Override
    public boolean add(Object context) {
        return this.map.put(context, context) == null;
    }

    @Override
    public int size() {
        return this.map.size();
    }

    @Override
    public boolean isEmpty() {
        return this.map.isEmpty();
    }

    @Override
    public boolean removeAll(Collection collection1) {
        throw new UnsupportedOperationException();
    }

    @Override
    public Object[] toArray() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        this.map.clear();
    }
}
