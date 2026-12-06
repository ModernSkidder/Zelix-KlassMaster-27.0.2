package com.zelix.klassmaster.util;

import java.lang.reflect.Array;
import java.util.*;
import java.util.Map.Entry;

public class CountingBag implements Collection {
    static {
        try {
            staticInit();
        } catch (Exception exception) {
            throw new ExceptionInInitializerError(exception);
        }
    }

    public Map counts;

    public CountingBag() {
        this(75);
    }

    public CountingBag(int value) {
        this.counts = ZKMUtils.createHashMap(ZKMUtils.getPrimeCapacity(value));
    }

    private static void staticInit() {}

    @Override
    public Object[] toArray() {
        Object[] objects = new Object[this.counts.size()];
        int index = 0;
        Iterator iterator = this.counts.keySet().iterator();

        while (iterator.hasNext()) {
            objects[index++] = iterator.next();
        }

        return objects;
    }

    @Override
    public boolean containsAll(Collection collection1) {
        Iterator iterator = collection1.iterator();

        while (iterator.hasNext()) {
            if (!this.counts.containsKey(iterator.next())) {
                return false;
            }
        }

        return true;
    }

    @Override
    public synchronized Iterator iterator() {
        return this.counts.keySet().iterator();
    }

    @Override
    public synchronized boolean add(Object context) {
        MutableInt mutableInt = (MutableInt) this.counts.get(context);
        if (mutableInt == null) {
            mutableInt = new MutableInt(1);
            this.counts.put(context, mutableInt);
        } else {
            mutableInt.incrementAndGet();
        }

        return true;
    }

    @Override
    public synchronized boolean retainAll(Collection collection1) {
        int count = this.counts.size();
        Iterator iterator = this.counts.keySet().iterator();

        while (iterator.hasNext()) {
            Object context = iterator.next();
            if (!collection1.contains(context)) {
                iterator.remove();
            }
        }

        return count != this.counts.size();
    }

    @Override
    public void clear() {
        this.counts.clear();
    }

    public synchronized void addCount(Object context, int value) {
        MutableInt mutableInt = (MutableInt) this.counts.get(context);
        if (mutableInt == null) {
            this.counts.put(context, new MutableInt(value));
        } else {
            mutableInt.setValue(value);
        }
    }

    public synchronized List getSortedByCount() {
        int count = this.counts.size();
        RankedValue[] rankedValues = new RankedValue[count];
        int index = 0;
        Iterator iterator = this.counts.entrySet().iterator();

        while (iterator.hasNext()) {
            Entry entry = (Entry) iterator.next();
            Object key = entry.getKey();
            MutableInt mutableInt = (MutableInt) entry.getValue();
            rankedValues[index++] = new RankedValue(mutableInt.getValue(), key);
        }

        Arrays.sort(rankedValues);
        ArrayList arrayList = new ArrayList(count);

        for (int i = count - 1; i >= 0; i += -1) {
            arrayList.add(rankedValues[i].getValue());
        }

        return arrayList;
    }

    @Override
    public boolean isEmpty() {
        return this.counts.size() == 0;
    }

    @Override
    public synchronized Object clone() {
        CountingBag countingBag1 = new CountingBag(this.counts.size());
        Iterator iterator = this.counts.entrySet().iterator();

        while (iterator.hasNext()) {
            Entry entry = (Entry) iterator.next();
            MutableInt mutableInt = (MutableInt) entry.getValue();
            countingBag1.addCount(entry.getKey(), mutableInt.getValue());
        }

        return countingBag1;
    }

    @Override
    public synchronized boolean remove(Object context) {
        MutableInt mutableInt = (MutableInt) this.counts.get(context);
        if (mutableInt != null) {
            if (mutableInt.getValue() == 1) {
                this.counts.remove(context);
            } else {
                mutableInt.decrementAndGet();
            }

            return true;
        }
        return false;
    }

    @Override
    public boolean contains(Object context) {
        return this.counts.containsKey(context);
    }

    @Override
    public synchronized boolean removeAll(Collection collection1) {
        int count = this.counts.size();
        Iterator iterator = collection1.iterator();

        while (iterator.hasNext()) {
            this.counts.remove(iterator.next());
        }

        return count != this.counts.size();
    }

    @Override
    public synchronized boolean addAll(Collection collection1) {
        Iterator iterator = collection1.iterator();

        while (iterator.hasNext()) {
            this.add(iterator.next());
        }

        return true;
    }

    @Override
    public Object[] toArray(Object[] objects) {
        if (objects.length < this.counts.size()) {
            objects = (Object[]) Array.newInstance(objects.getClass().getComponentType(), this.counts.size());
        }

        int index = 0;
        Iterator iterator = this.counts.keySet().iterator();

        while (iterator.hasNext()) {
            objects[index++] = iterator.next();
        }

        if (objects.length > this.counts.size()) {
            objects[this.counts.size()] = null;
        }

        return objects;
    }

    @Override
    public int size() {
        return this.counts.size();
    }

    public synchronized int getCount(Object context) {
        MutableInt mutableInt = (MutableInt) this.counts.get(context);
        return mutableInt == null ? 0 : mutableInt.getValue();
    }
}
