package com.zelix.klassmaster.util;

import java.util.*;
import java.util.Map.Entry;

public class IndexedValueRelation implements SetValuedMap {
    public static IntegerCache integerCache = IntegerCache.getInstance();
    public final boolean ownsValueArray;
    public Object[] values;
    public Map valueBitsByKey;
    public Map indexByValue;
    private int valueCount;

    public IndexedValueRelation(IndexedValueRelation indexedValueRelation1, int value) {
        this(indexedValueRelation1.values, value, false);
        this.mergeFrom(indexedValueRelation1);
    }

    public IndexedValueRelation(Object[] objects, int value) {
        this(objects, value, true);
    }

    public IndexedValueRelation(Object[] objects, int value, boolean ownsValueArray) {
        if (ownsValueArray) {
            this.values = new Object[objects.length];
            System.arraycopy(objects, 0, this.values, 0, objects.length);
        } else {
            this.values = objects;
        }

        this.valueBitsByKey = ZKMUtils.createHashMap(ZKMUtils.getPrimeCapacity(value));
        this.indexByValue = ZKMUtils.createHashMap(ZKMUtils.getPrimeCapacity(this.values.length));
        this.valueCount = this.values.length;

        for (int i = 0; i < this.valueCount; i++) {
            this.indexByValue.put(this.values[i], integerCache.valueOf(i));
        }

        this.ownsValueArray = ownsValueArray;
    }

    @Override
    public Set keySet() {
        return ZKMUtils.createHashSetFrom(this.valueBitsByKey.keySet());
    }

    @Override
    public void clear() {
        this.valueBitsByKey.clear();
    }

    @Override
    public boolean containsKey(Object context) {
        return this.valueBitsByKey.containsKey(context);
    }

    @Override
    public boolean containsValue(Object context, Object context2) {
        Integer integer = (Integer) this.indexByValue.get(context2);
        if (integer == null) {
            throw new IllegalArgumentException("Value '" + context2 + "' doesn't exist in value array (C)");
        }

        BitSet bitSet = (BitSet) this.valueBitsByKey.get(context);
        return bitSet == null ? false : bitSet.get(integer);
    }

    @Override
    public List getValueList(Object context) {
        BitSet bitSet = (BitSet) this.valueBitsByKey.get(context);
        if (bitSet == null) {
            return null;
        }

        ArrayList arrayList = new ArrayList(bitSet.cardinality());
        this.collectValues(bitSet, arrayList);
        return arrayList;
    }

    public Collection collectValues(BitSet bitSet, Collection collection1) {
        int count = bitSet.cardinality();
        int index = 0;

        for (int i = 0; i < this.valueCount; i++) {
            if (bitSet.get(i)) {
                collection1.add(this.values[i]);
                index++;
            }

            if (index >= count) {
                break;
            }
        }

        return collection1;
    }

    @Override
    public boolean removeValue(Object context, Object context2) {
        Integer integer = (Integer) this.indexByValue.get(context2);
        if (integer == null) {
            throw new IllegalArgumentException("Value '" + context2 + "' doesn't exist in value array (B)");
        }

        BitSet bitSet = (BitSet) this.valueBitsByKey.get(context);
        if (bitSet == null) {
            return false;
        }

        int value2 = integer;
        boolean flag = bitSet.get(value2);
        bitSet.clear(value2);
        if (bitSet.cardinality() == 0) {
            this.valueBitsByKey.remove(context);
        }

        return flag;
    }

    @Override
    public Set removeKey(Object context) {
        BitSet bitSet = (BitSet) this.valueBitsByKey.remove(context);
        if (bitSet == null) {
            return null;
        }

        HashSet hashSet = ZKMUtils.createHashSet(ZKMUtils.getPrimeCapacity(bitSet.cardinality()));
        this.collectValues(bitSet, hashSet);
        return hashSet;
    }

    @Override
    public void retainValues(Object[] objects) {
        int count = objects.length;
        HashMap hashMap = ZKMUtils.createHashMap(ZKMUtils.getPrimeCapacity(count));

        for (int i = 0; i < count; i++) {
            Object context = objects[i];
            hashMap.put(context, integerCache.valueOf(i));
        }

        HashMap hashMap1 = ZKMUtils.createHashMap(ZKMUtils.getPrimeCapacity(this.valueBitsByKey.size()));
        int bd = this.values.length;
        Iterator iterator = this.valueBitsByKey.entrySet().iterator();

        while (iterator.hasNext()) {
            Entry entry = (Entry) iterator.next();
            Object key = entry.getKey();
            BitSet bitSet = (BitSet) entry.getValue();
            BitSet bitSet1 = new BitSet(objects.length);
            hashMap1.put(key, bitSet1);

            for (int i = 0; i < bd; i++) {
                if (bitSet.get(i)) {
                    Object context2 = this.values[i];
                    Integer integer = (Integer) hashMap.get(context2);
                    if (integer != null) {
                        bitSet1.set(integer);
                    }
                }
            }
        }

        if (this.ownsValueArray) {
            this.values = new Object[count];
            System.arraycopy(objects, 0, this.values, 0, count);
            this.valueBitsByKey = hashMap1;
        } else {
            this.values = objects;
            this.valueBitsByKey = hashMap1;
        }

        this.indexByValue = hashMap;
        this.valueCount = this.values.length;
    }

    @Override
    public int getKeyCount() {
        return this.valueBitsByKey.size();
    }

    public void mergeFrom(IndexedValueRelation indexedValueRelation1) {
        if (indexedValueRelation1.values != this.values) {
            throw new IllegalArgumentException(
                    "Must be based upon the exact same array. : " + System.identityHashCode(this.values) + "!=" + System.identityHashCode(indexedValueRelation1.values)
            );
        }

        Iterator iterator = indexedValueRelation1.valueBitsByKey.entrySet().iterator();

        while (iterator.hasNext()) {
            Entry entry = (Entry) iterator.next();
            Object key = entry.getKey();
            BitSet bitSet = (BitSet) entry.getValue();
            BitSet bitSet1 = (BitSet) this.valueBitsByKey.get(key);
            if (bitSet1 == null) {
                this.valueBitsByKey.put(key, (BitSet) bitSet.clone());
            } else {
                bitSet1.or(bitSet);
            }
        }
    }

    @Override
    public Set getValues(Object context) {
        BitSet bitSet = (BitSet) this.valueBitsByKey.get(context);
        if (bitSet == null) {
            return null;
        }

        HashSet hashSet = ZKMUtils.createHashSet(ZKMUtils.getPrimeCapacity(bitSet.cardinality()));
        this.collectValues(bitSet, hashSet);
        return hashSet;
    }

    @Override
    public boolean isEmpty() {
        return this.valueBitsByKey.isEmpty();
    }

    @Override
    public Enumeration keys() {
        return Collections.enumeration(this.valueBitsByKey.keySet());
    }

    @Override
    public boolean addValue(Object context, Object context2) {
        Integer integer = (Integer) this.indexByValue.get(context2);
        if (integer == null) {
            throw new IllegalArgumentException("Value '" + context2 + "' doesn't exist in value array (A)");
        }

        BitSet bitSet = (BitSet) this.valueBitsByKey.get(context);
        if (bitSet == null) {
            bitSet = new BitSet(this.valueCount);
            this.valueBitsByKey.put(context, bitSet);
        }

        int value2 = integer;
        boolean flag = bitSet.get(value2);
        bitSet.set(value2);
        return flag;
    }
}
