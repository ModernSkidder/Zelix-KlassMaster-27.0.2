package com.zelix.klassmaster.util;

import java.io.Serializable;
import java.util.*;

public class SyncIndexedSet implements Serializable, Set {
    public Set m;
    private List y;

    public SyncIndexedSet(SyncIndexedSet syncIndexedSet1) {
        this(syncIndexedSet1.size());
        synchronized (syncIndexedSet1) {
            this.m.addAll(syncIndexedSet1);
            this.y.addAll(syncIndexedSet1);
        }
    }

    public SyncIndexedSet() {
        this.m = ZKMUtils.createHashSet();
        this.y = new ArrayList();
    }

    public SyncIndexedSet(Collection collection1) {
        this(collection1.size());
        synchronized (collection1) {
            for (Object context : collection1) {
                if (this.m.add(context)) {
                    this.y.add(context);
                }
            }
        }
    }

    public SyncIndexedSet(int value) {
        this.m = ZKMUtils.createHashSet(ZKMUtils.getPrimeCapacity(value));
        this.y = new ArrayList(value);
    }

    public static List getElementList(SyncIndexedSet syncIndexedSet) {
        return syncIndexedSet.y;
    }

    @Override
    public boolean retainAll(Collection collection1) {
        boolean flag = this.m.retainAll(collection1);
        if (flag) {
            this.y.retainAll(collection1);
        }

        return flag;
    }

    @Override
    public boolean removeAll(Collection collection1) {
        boolean flag = this.m.removeAll(collection1);
        if (flag) {
            this.y.removeAll(collection1);
        }

        return flag;
    }

    @Override
    public synchronized void clear() {
        this.m.clear();
        this.y.clear();
    }

    public int indexOfElement(Object context) {
        return this.m.contains(context) ? this.y.indexOf(context) : -1;
    }

    @Override
    public synchronized boolean add(Object context) {
        if (this.m.add(context)) {
            this.y.add(context);
            return true;
        }
        return false;
    }

    public synchronized Object getElementAt(int index) {
        if (index >= 0 && index < this.y.size()) {
            return this.y.get(index);
        }
        throw new IllegalArgumentException("Index " + index + " out of range : " + this.y.size());
    }

    @Override
    public boolean isEmpty() {
        return this.m.isEmpty();
    }

    @Override
    public synchronized boolean remove(Object context) {
        boolean flag = this.m.remove(context);
        if (flag) {
            this.y.remove(context);
        }

        return flag;
    }

    @Override
    public boolean containsAll(Collection collection1) {
        return this.m.containsAll(collection1);
    }

    @Override
    public Object[] toArray(Object[] objects) {
        return this.y.toArray(objects);
    }

    @Override
    public Object[] toArray() {
        Object[] objects = new Object[this.y.size()];
        return this.y.toArray(objects);
    }

    @Override
    public boolean addAll(Collection collection1) {
        boolean flag = false;

        for (Object context : collection1) {
            if (this.m.add(context)) {
                flag = true;
                this.y.add(context);
            }
        }

        return flag;
    }

    @Override
    public synchronized boolean contains(Object context) {
        return this.m.contains(context);
    }

    @Override
    public synchronized Object clone() {
        return new SyncIndexedSet(this);
    }

    @Override
    public int size() {
        return this.y.size();
    }

    @Override
    public Iterator iterator() {
        return new ArraySetIterator(this);
    }
}
