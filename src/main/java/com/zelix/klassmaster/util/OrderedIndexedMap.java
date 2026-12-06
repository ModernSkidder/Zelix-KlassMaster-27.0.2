package com.zelix.klassmaster.util;

import java.io.Serializable;
import java.util.*;

public class OrderedIndexedMap implements Serializable, Map {
    public Map Z;
    public List B;

    public OrderedIndexedMap(int value) {
        this.Z = ZKMUtils.createHashMap(ZKMUtils.getPrimeCapacity(value));
        this.B = new ArrayList(value);
    }

    public OrderedIndexedMap() {
        this.Z = ZKMUtils.createHashMap();
        this.B = new ArrayList();
    }

    public OrderedIndexedMap(OrderedIndexedMap orderedIndexedMap1) {
        this(orderedIndexedMap1.size());
        synchronized (orderedIndexedMap1) {
            int count = orderedIndexedMap1.size();

            for (int i = 0; i < count; i++) {
                ObjectPair objectPair = (ObjectPair) orderedIndexedMap1.B.get(i);
                Object first = objectPair.getFirst();
                Object second = objectPair.getSecond();
                ObjectPair objectPair1 = new ObjectPair(first, second);
                this.Z.put(first, objectPair1);
                this.B.add(objectPair1);
            }
        }
    }

    @Override
    public boolean isEmpty() {
        return this.Z.isEmpty();
    }

    @Override
    public synchronized Collection values() {
        return this.getValueList();
    }

    public List getKeyList() {
        int count = this.B.size();
        ArrayList arrayList = new ArrayList();

        for (int i = 0; i < count; i++) {
            ObjectPair objectPair = (ObjectPair) this.B.get(i);
            arrayList.add(objectPair.getFirst());
        }

        return arrayList;
    }

    public synchronized Object getKeyAt(int index) {
        if (index >= 0 && index < this.B.size()) {
            return ((ObjectPair) this.B.get(index)).getFirst();
        }
        throw new IllegalArgumentException("Index " + index + " out of range : " + this.B.size());
    }

    @Override
    public synchronized Object remove(Object context) {
        Object second = null;
        ObjectPair objectPair = (ObjectPair) this.Z.remove(context);
        if (objectPair != null) {
            int count = this.B.size();

            for (int i = 0; i < count; i++) {
                if (((ObjectPair) this.B.get(i)).getFirst().equals(context)) {
                    this.B.remove(i);
                    break;
                }
            }

            second = objectPair.getSecond();
        }

        return second;
    }

    @Override
    public synchronized void putAll(Map map1) {
        throw new UnsupportedOperationException();
    }

    @Override
    public synchronized Object clone() {
        return new OrderedIndexedMap(this);
    }

    public int indexOfKey(Object context) {
        if (this.Z.containsKey(context)) {
            int count = this.B.size();

            for (int i = 0; i < count; i++) {
                if (((ObjectPair) this.B.get(i)).getFirst().equals(context)) {
                    return i;
                }
            }
        }

        return -1;
    }

    @Override
    public synchronized Set keySet() {
        return Collections.unmodifiableSet(this.Z.keySet());
    }

    @Override
    public synchronized void clear() {
        this.Z.clear();
        this.B.clear();
    }

    @Override
    public synchronized Set entrySet() {
        ArrayList arrayList = new ArrayList();
        Iterator iterator = this.B.iterator();

        while (iterator.hasNext()) {
            ObjectPair objectPair = (ObjectPair) iterator.next();
            arrayList.add(new SimpleMapEntry(objectPair));
        }

        return new NonNullSet(new SyncIndexedSet(arrayList));
    }

    @Override
    public int size() {
        return this.B.size();
    }

    @Override
    public synchronized boolean containsValue(Object context) {
        int count = this.B.size();

        for (int i = 0; i < count; i++) {
            if (((ObjectPair) this.B.get(i)).getSecond().equals(context)) {
                return true;
            }
        }

        return false;
    }

    public synchronized Enumeration keyEnumeration() {
        return Collections.enumeration(this.getKeyList());
    }

    public List getValueList() {
        int count = this.B.size();
        ArrayList arrayList = new ArrayList();

        for (int i = 0; i < count; i++) {
            ObjectPair objectPair = (ObjectPair) this.B.get(i);
            arrayList.add(objectPair.getSecond());
        }

        return arrayList;
    }

    public synchronized Object removeAt(int index) {
        if (index >= 0 && index < this.B.size()) {
            ObjectPair objectPair = (ObjectPair) this.B.remove(index);
            return ((ObjectPair) this.Z.remove(objectPair.getFirst())).getSecond();
        }
        throw new IllegalArgumentException("Index " + index + " out of range : " + this.B.size());
    }

    public synchronized Object replaceEntryAt(int index, Object objectPair3, Object objectPair4) {
        if (index < 0 || index >= this.B.size()) {
            throw new IllegalArgumentException("Index " + index + " out of range : " + this.B.size());
        }

        if (this.Z.containsKey(objectPair3)) {
            if (((ObjectPair)this.Z.get(objectPair3)).equals(this.B.get(index))) {
                return ((ObjectPair) this.B.get(index)).getSecond();
            }
            throw new IllegalArgumentException("'" + objectPair3 + "' is not a unique key");
        }
        ObjectPair objectPair = new ObjectPair(objectPair3, objectPair4);
        ObjectPair objectPair1 = ((com.zelix.klassmaster.util.ObjectPair) (this.B.set(index, objectPair)));
        ObjectPair objectPair2 = (ObjectPair) this.Z.remove(objectPair1.getFirst());
        this.Z.put(objectPair3, objectPair);
        return objectPair2.getSecond();
    }

    @Override
    public synchronized Object get(Object context) {
        ObjectPair objectPair = (ObjectPair) this.Z.get(context);
        return objectPair == null ? null : objectPair.getSecond();
    }

    @Override
    public synchronized Object put(Object objectPair2, Object second) {
        Object context = null;
        ObjectPair objectPair = (ObjectPair) this.Z.get(objectPair2);
        if (objectPair == null) {
            objectPair = new ObjectPair(objectPair2, second);
            this.Z.put(objectPair2, objectPair);
            this.B.add(objectPair);
        } else {
            context = objectPair.setSecond(second);
        }

        return context;
    }

    @Override
    public synchronized boolean containsKey(Object context) {
        return this.Z.containsKey(context);
    }
}
