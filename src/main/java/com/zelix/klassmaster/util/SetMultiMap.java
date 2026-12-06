package com.zelix.klassmaster.util;

import java.util.*;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;

public class SetMultiMap implements SetValuedMap {
    public final boolean concurrent;
    public Map map;
    public int initialCapacity;
    public int valueSetCapacity;

    public SetMultiMap(boolean flag) {
        this(75, 16, flag);
    }

    public SetMultiMap(int value, boolean flag) {
        this(value, 16, flag);
    }

    public SetMultiMap(int value) {
        this(value, 16);
    }

    public SetMultiMap() {
        this(75, 16);
    }

    public SetMultiMap(int value, int value2) {
        this(value, value2, false);
    }

    public SetMultiMap(Map map1) {
        this.map = map1;
        this.initialCapacity = ZKMUtils.getPrimeCapacity(75);
        this.valueSetCapacity = ZKMUtils.getPrimeCapacity(16);
        this.concurrent = false;
    }

    public SetMultiMap(int value, int value2, boolean concurrent) {
        this.initialCapacity = ZKMUtils.getPrimeCapacity(value);
        this.valueSetCapacity = ZKMUtils.getPrimeCapacity(value2);
        this.concurrent = concurrent;
        if (concurrent) {
            this.map = new ConcurrentHashMap(this.initialCapacity);
        } else {
            this.map = this.createMap(this.initialCapacity);
        }
    }

    @Override
    public Set getValues(Object context) {
        return (Set) this.map.get(context);
    }

    @Override
    public Set removeKey(Object context) {
        return (Set) this.map.remove(context);
    }

    @Override
    public boolean containsValue(Object context, Object context2) {
        Set set1 = (Set) this.map.get(context);
        return set1 == null ? false : set1.contains(context2);
    }

    public Set createValueSet(int value) {
        return this.concurrent ? Collections.newSetFromMap(new ConcurrentHashMap(value)) : ZKMUtils.createHashSet(value);
    }

    public void collectRetainedEntries(Set set1, Map map1) {
        Iterator iterator = this.map.entrySet().iterator();

        while (iterator.hasNext()) {
            Entry entry = (Entry) iterator.next();
            Object key = entry.getKey();
            Set set2 = (Set) entry.getValue();
            Set set3 = this.createValueSet(ZKMUtils.getPrimeCapacity(set2.size()));

            for (Object context : set2) {
                if (set1.contains(context)) {
                    set3.add(context);
                }
            }

            if (!set3.isEmpty()) {
                map1.put(key, set3);
            }
        }
    }

    public SetMultiMap deepCopy() {
        int count = this.map.size();
        SetMultiMap setMultiMap1 = new SetMultiMap(count * 2 + 1, this.concurrent);
        Iterator iterator = this.map.entrySet().iterator();

        while (iterator.hasNext()) {
            Entry entry = (Entry) iterator.next();
            Set set1 = (Set) entry.getValue();
            int primeCapacity = ZKMUtils.getPrimeCapacity(set1.size());
            Set set2 = this.concurrent ? Collections.newSetFromMap(new ConcurrentHashMap(primeCapacity)) : ZKMUtils.createHashSet(primeCapacity);
            set2.addAll(set1);
            setMultiMap1.putValueSet(entry.getKey(), set2);
        }

        return setMultiMap1;
    }

    @Override
    public Enumeration keys() {
        return Collections.enumeration(this.map.keySet());
    }

    @Override
    public boolean isEmpty() {
        return this.map.size() == 0;
    }

    public Enumeration distinctValues() {
        Set set1 = this.createValueSet(101);
        Iterator iterator = this.map.entrySet().iterator();

        while (iterator.hasNext()) {
            Set set2 = (Set) ((Entry) iterator.next()).getValue();
            set1.addAll(set2);
        }

        return Collections.enumeration(set1);
    }

    public Set putValueSet(Object context, Object context2) {
        return (Set) this.map.put(context, context2);
    }

    @Override
    public List getValueList(Object context) {
        return (Set) this.map.get(context) != null ? new ArrayList((Collection) this.map.get(context)) : null;
    }

    @Override
    public boolean removeValue(Object context, Object context2) {
        boolean flag = false;
        Set set1 = (Set) this.map.get(context);
        if (set1 != null) {
            flag = set1.remove(context2);
            if (set1.size() == 0) {
                this.map.remove(context);
            }
        }

        return flag;
    }

    public void addValues(Object context, Collection collection1) {
        if (collection1 != null) {
            for (Object context2 : collection1) {
                this.addValue(context, context2);
            }
        }
    }

    @Override
    public int getKeyCount() {
        return this.map.size();
    }

    @Override
    public Set keySet() {
        return this.map.keySet();
    }

    @Override
    public boolean containsKey(Object context) {
        return this.map.containsKey(context);
    }

    public Set entrySet() {
        return this.map.entrySet();
    }

    @Override
    public void clear() {
        this.map.clear();
    }

    public Map createMap(int value) {
        return this.concurrent ? new ConcurrentHashMap(value) : ZKMUtils.createHashMap(value);
    }

    @Override
    public final void retainValues(Object[] objects) {
        HashSet hashSet = ZKMUtils.createHashSet(ZKMUtils.getPrimeCapacity(objects.length));

        for (Object context : objects) {
            hashSet.add(context);
        }

        Map map1 = this.createMap(ZKMUtils.getPrimeCapacity(this.map.size()));
        if (this.concurrent) {
            synchronized (this.map) {
                this.collectRetainedEntries(hashSet, map1);
            }
        } else {
            this.collectRetainedEntries(hashSet, map1);
        }

        this.map = map1;
    }

    @Override
    public boolean addValue(Object context, Object context2) {
        Set set1 = (Set) this.map.get(context);
        boolean flag;
        if (set1 == null) {
            set1 = this.createValueSet(this.valueSetCapacity);
            set1.add(context2);
            this.map.put(context, set1);
            flag = true;
        } else {
            flag = set1.add(context2);
        }

        return flag;
    }

    public final ListMultimap toListMultimap() {
        int count = this.map.size();
        ListMultimap listMultimap = new ListMultimap(count * 2 + 1, this.concurrent);
        if (this.concurrent) {
            synchronized (this.map) {
                Iterator iterator = this.map.entrySet().iterator();

                while (iterator.hasNext()) {
                    Entry entry = (Entry) iterator.next();
                    listMultimap.appendValues(entry.getKey(), (Collection) entry.getValue());
                }
            }
        } else {
            Iterator iterator1 = this.map.entrySet().iterator();

            while (iterator1.hasNext()) {
                Entry entry1 = (Entry) iterator1.next();
                listMultimap.appendValues(entry1.getKey(), (Collection) entry1.getValue());
            }
        }

        return listMultimap;
    }

    @Override
    public Object clone() {
        return this.deepCopy();
    }
}
