package com.zelix.klassmaster.util;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.*;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;

public class ListMultimap implements MultiMap {
    private static final String TRIM_TO_SIZE_METHOD = "trimToSize";
    public final boolean identityKeys;
    private final boolean concurrent;
    public Map map;
    private int initialListCapacity = 5;
    private MultiMapValueEnumeration cachedValueEnumeration = null;

    public ListMultimap() {
        this(false, 75, 5, false);
    }

    public ListMultimap(int value, int value2) {
        this(false, value, value2, false);
    }

    public ListMultimap(int value) {
        this(false, value, 5, false);
    }

    public ListMultimap(int value, int value2, boolean flag) {
        this(false, value, 5, flag);
    }

    public ListMultimap(boolean flag) {
        this(false, 75, 5, flag);
    }

    public ListMultimap(boolean identityKeys, int value, int initialListCapacity, boolean concurrent) {
        this.initialListCapacity = initialListCapacity;
        this.identityKeys = identityKeys;
        this.concurrent = concurrent;
        int bc = ZKMUtils.getPrimeCapacity(value);
        if (concurrent) {
            this.map = new ConcurrentHashMap(bc);
        } else if (identityKeys) {
            this.map = new IdentityHashMap(bc);
        } else {
            this.map = ZKMUtils.createHashMap(bc);
        }
    }

    public ListMultimap(ListMultimap listMultimap1) {
        this.concurrent = listMultimap1.concurrent;
        this.identityKeys = listMultimap1.identityKeys;
        this.initialListCapacity = listMultimap1.initialListCapacity;
        int primeCapacity = ZKMUtils.getPrimeCapacity(listMultimap1.map.size());
        if (this.concurrent) {
            this.map = new ConcurrentHashMap(primeCapacity);
        } else if (this.identityKeys) {
            this.map = new IdentityHashMap(primeCapacity);
        } else {
            this.map = ZKMUtils.createHashMap(primeCapacity);
        }

        Iterator iterator = listMultimap1.map.entrySet().iterator();

        while (iterator.hasNext()) {
            Entry entry = (Entry) iterator.next();
            List list1 = (List) entry.getValue();
            AbstractList abstractList;
            if (this.concurrent) {
                abstractList = new Vector((Collection) entry.getValue());
            } else {
                abstractList = new ArrayList(list1);
            }

            this.map.put(entry.getKey(), abstractList);
        }
    }

    public ListMultimap(boolean flag, int value) {
        this(true, value, 5, false);
    }

    public ListMultimap(int value, boolean flag) {
        this(false, value, 5, flag);
    }

    public List putValues(Object context, Object context2) {
        if (this.cachedValueEnumeration != null) {
            MultiMapValueEnumeration.invalidateEnumeration(this.cachedValueEnumeration);
            this.cachedValueEnumeration = null;
        }

        return (List) this.map.put(context, context2);
    }

    @Override
    public void clear() {
        Iterator iterator = this.map.values().iterator();

        while (iterator.hasNext()) {
            ((List) iterator.next()).clear();
        }

        this.map.clear();
        if (this.cachedValueEnumeration != null) {
            MultiMapValueEnumeration.invalidateEnumeration(this.cachedValueEnumeration);
            this.cachedValueEnumeration = null;
        }
    }

    public List createDefaultList() {
        return this.concurrent ? new Vector(this.initialListCapacity) : new ArrayList(this.initialListCapacity);
    }

    @Override
    public List removeKey(Object context) {
        if (this.cachedValueEnumeration != null) {
            MultiMapValueEnumeration.invalidateEnumeration(this.cachedValueEnumeration);
            this.cachedValueEnumeration = null;
        }

        return (List) this.map.remove(context);
    }

    @Override
    public synchronized Enumeration keys() {
        return Collections.enumeration(this.map.keySet());
    }

    public boolean isConcurrent() {
        return this.concurrent;
    }

    public void addAllFrom(ListMultimap listMultimap1) {
        if (this.cachedValueEnumeration != null) {
            MultiMapValueEnumeration.invalidateEnumeration(this.cachedValueEnumeration);
            this.cachedValueEnumeration = null;
        }

        Iterator iterator = listMultimap1.map.entrySet().iterator();

        while (iterator.hasNext()) {
            Entry entry = (Entry) iterator.next();
            Object key = entry.getKey();
            List list1 = (List) entry.getValue();
            List list2 = (List) this.map.get(key);
            if (list2 == null) {
                list2 = this.createDefaultList();
                list2.addAll(list1);
                this.map.put(key, list2);
            } else {
                list2.addAll(list1);
            }
        }
    }

    public void prependValues(Object context, Collection collection1) {
        this.insertValues(context, collection1, true);
    }

    private void insertValues(Object context, Collection collection1, boolean flag) {
        if (this.cachedValueEnumeration != null) {
            MultiMapValueEnumeration.invalidateEnumeration(this.cachedValueEnumeration);
            this.cachedValueEnumeration = null;
        }

        List list1 = (List) this.map.get(context);
        if (list1 == null) {
            list1 = this.createList(Math.max(this.initialListCapacity, collection1.size()));
            this.map.put(context, list1);
        }

        if (flag) {
            list1.addAll(0, collection1);
        } else {
            list1.addAll(collection1);
        }
    }

    @Override
    public Enumeration allValues() {
        if (this.concurrent) {
            synchronized (this.map) {
                if (this.cachedValueEnumeration == null) {
                    this.cachedValueEnumeration = new MultiMapValueEnumeration(this, 87429089775110L, null);
                } else {
                    MultiMapValueEnumeration.resetEnumeration(this.cachedValueEnumeration);
                }
            }
        } else if (this.cachedValueEnumeration == null) {
            this.cachedValueEnumeration = new MultiMapValueEnumeration(this, 87429089775110L, null);
        } else {
            MultiMapValueEnumeration.resetEnumeration(this.cachedValueEnumeration);
        }

        return this.cachedValueEnumeration;
    }

    @Override
    public int getKeyCount() {
        return this.map.size();
    }

    @Override
    public boolean isEmpty() {
        return this.map.isEmpty();
    }

    @Override
    public Enumeration valuesOf(Object context) {
        List list1;
        return (list1 = (List) this.map.get(context)) == null ? null : Collections.enumeration(list1);
    }

    @Override
    public boolean containsKey(Object context) {
        return this.map.containsKey(context);
    }

    public void appendValues(Object context, Collection collection1) {
        this.insertValues(context, collection1, false);
    }

    @Override
    public void addValue(Object context, Object context2) {
        if (this.cachedValueEnumeration != null) {
            MultiMapValueEnumeration.invalidateEnumeration(this.cachedValueEnumeration);
            this.cachedValueEnumeration = null;
        }

        List list1 = (List) this.map.get(context);
        if (list1 == null) {
            list1 = this.createList(this.initialListCapacity);
            this.map.put(context, list1);
        }

        list1.add(context2);
    }

    @Override
    public Set keySet() {
        return this.map.keySet();
    }

    public void trimToSize() {
        Iterator iterator = this.map.values().iterator();

        while (iterator.hasNext()) {
            List list1 = (List) iterator.next();
            if (list1 instanceof Vector) {
                ((Vector) list1).trimToSize();
            } else if (list1 instanceof ArrayList) {
                ((ArrayList) list1).trimToSize();
            } else {
                try {
                    Method method1 = list1.getClass().getMethod(TRIM_TO_SIZE_METHOD);
                    if (method1 != null) {
                        method1.invoke(list1);
                    }
                } catch (NoSuchMethodException noSuchMethodException) {} catch (InvocationTargetException invocationTargetException) {} catch (IllegalAccessException illegalAccessException) {}
            }
        }
    }

    public List createList(int value) {
        return this.concurrent ? new Vector(value) : new ArrayList(value);
    }

    @Override
    public boolean containsValue(Object context, Object context2) {
        List list1 = (List) this.map.get(context);
        return list1 == null ? false : list1.contains(context2);
    }

    @Override
    public Set entrySet() {
        return this.map.entrySet();
    }

    @Override
    public List getValues(Object context) {
        return (List) this.map.get(context);
    }

    @Override
    public int getValueCount() {
        int value = 0;
        Iterator iterator = this.map.values().iterator();

        while (iterator.hasNext()) {
            List list1 = (List) iterator.next();
            value += list1.size();
        }

        return value;
    }

    @Override
    public boolean removeValue(Object context, Object context2) {
        if (this.cachedValueEnumeration != null) {
            MultiMapValueEnumeration.invalidateEnumeration(this.cachedValueEnumeration);
            this.cachedValueEnumeration = null;
        }

        List list1 = (List) this.map.get(context);
        if (list1 == null) {
            return false;
        }

        boolean flag = false;
        Iterator iterator = list1.iterator();

        while (iterator.hasNext()) {
            if (iterator.next().equals(context2)) {
                iterator.remove();
                flag = true;
            }
        }

        if (list1.size() == 0) {
            this.map.remove(context);
        }

        return flag;
    }
}
