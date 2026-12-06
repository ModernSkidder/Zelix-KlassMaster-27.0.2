package com.zelix.klassmaster.util;

import java.io.PrintWriter;
import java.lang.ref.SoftReference;
import java.util.Collection;
import java.util.Collections;
import java.util.Map;
import java.util.Set;

public class SoftReferenceMap implements Map {
    private static String clearedMessageSuffix;
    private static long defaultCapacity;

    static {
        try {
            staticInit();
        } catch (Exception exception) {
            throw new ExceptionInInitializerError(exception);
        }
    }

    public PrintWriter[] logWriters;
    public int initialCapacity;
    public String mapName;
    private SoftReference mapReference;

    public SoftReferenceMap(String text) {
        this(text, (int) defaultCapacity);
    }

    public SoftReferenceMap(String text, int initialCapacity) {
        this.initialCapacity = initialCapacity;
        this.mapName = text;
        this.resetMap();
    }

    private static void staticInit() {
        clearedMessageSuffix = " cleared due to lack of memory...";
        defaultCapacity = 6566433580250038373L;
    }

    @Override
    public synchronized Object get(Object context) {
        Map map1 = (Map) this.mapReference.get();
        if (map1 == null) {
            map1 = this.recreateClearedMap();
        }

        return map1.get(context);
    }

    public void resetMap() {
        this.mapReference = new SoftReference<>(ZKMUtils.createHashMap(ZKMUtils.getPrimeCapacity(this.initialCapacity)));
    }

    @Override
    public synchronized Collection values() {
        Map map1 = (Map) this.mapReference.get();
        if (map1 == null) {
            this.recreateClearedMap();
            return Collections.unmodifiableSet(ZKMUtils.createHashSet());
        }
        return Collections.unmodifiableCollection(map1.values());
    }

    @Override
    public synchronized int size() {
        Map map1 = (Map) this.mapReference.get();
        if (map1 == null) {
            map1 = this.recreateClearedMap();
        }

        return map1.size();
    }

    @Override
    public synchronized Set entrySet() {
        Map map1 = (Map) this.mapReference.get();
        if (map1 == null) {
            this.recreateClearedMap();
            return Collections.unmodifiableSet(ZKMUtils.createHashSet());
        }
        return Collections.unmodifiableSet(map1.entrySet());
    }

    @Override
    public synchronized Object put(Object context, Object context2) {
        Map map1 = (Map) this.mapReference.get();
        if (map1 == null) {
            map1 = this.recreateClearedMap();
        }

        return map1.put(context, context2);
    }

    @Override
    public synchronized boolean isEmpty() {
        Map map1 = (Map) this.mapReference.get();
        if (map1 == null) {
            map1 = this.recreateClearedMap();
        }

        return map1.isEmpty();
    }

    @Override
    public synchronized Set keySet() {
        Map map1 = (Map) this.mapReference.get();
        if (map1 == null) {
            this.recreateClearedMap();
            return Collections.unmodifiableSet(ZKMUtils.createHashSet());
        }
        return Collections.unmodifiableSet(map1.keySet());
    }

    @Override
    public synchronized void putAll(Map map1) {
        Map map2 = (Map) this.mapReference.get();
        if (map2 == null) {
            map2 = this.recreateClearedMap();
            map2.putAll(map1);
        } else {
            map2.putAll(map1);
        }
    }

    public Map recreateClearedMap() {
        this.resetMap();
        Map map1 = (Map) this.mapReference.get();
        if (this.logWriters != null) {
            for (int i = 0; i < this.logWriters.length; i++) {
                this.logWriters[i].println(this.mapName + clearedMessageSuffix);
                this.logWriters[i].flush();
            }
        }

        return map1;
    }

    @Override
    public synchronized boolean containsKey(Object context) {
        Map map1 = (Map) this.mapReference.get();
        if (map1 == null) {
            this.recreateClearedMap();
            return false;
        }
        return map1.containsKey(context);
    }

    @Override
    public synchronized boolean containsValue(Object context) {
        Map map1 = (Map) this.mapReference.get();
        if (map1 == null) {
            this.recreateClearedMap();
            return false;
        }
        return map1.containsValue(context);
    }

    @Override
    public synchronized Object remove(Object context) {
        Map map1 = (Map) this.mapReference.get();
        if (map1 == null) {
            map1 = this.recreateClearedMap();
        }

        return map1.remove(context);
    }

    @Override
    public synchronized void clear() {
        Map map1 = (Map) this.mapReference.get();
        if (map1 == null) {
            map1 = this.recreateClearedMap();
        }

        map1.clear();
    }
}
