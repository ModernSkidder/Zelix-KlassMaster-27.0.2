package com.zelix.klassmaster.util;

import java.util.Enumeration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class ThreeKeyConcurrentMap {
    static {
        try {
            staticInit();
        } catch (Exception exception) {
            throw new ExceptionInInitializerError(exception);
        }
    }

    public int outerCapacity;
    public int innerCapacity;
    public ConcurrentHashMap map;

    public ThreeKeyConcurrentMap(int value, int outerCapacity, int bc) {
        this.outerCapacity = outerCapacity;
        this.innerCapacity = 5;
        this.map = new ConcurrentHashMap(ZKMUtils.getPrimeCapacity(value));
    }

    public ThreeKeyConcurrentMap(int value) {
        this(value, 10, 5);
    }

    public ThreeKeyConcurrentMap(int value, int value2) {
        this(value, 5, 5);
    }

    private static void staticInit() {}

    public TwoKeyMap getTwoKeyMap(Object context) {
        return (TwoKeyMap) this.map.get(context);
    }

    public boolean containsKeys(Object context, Object context2, Object context3) {
        TwoKeyMap twoKeyMap = (TwoKeyMap) this.map.get(context);
        return twoKeyMap == null ? false : twoKeyMap.containsKeys(context2, context3);
    }

    public TwoKeyMap removeTwoKeyMap(Object context) {
        return (TwoKeyMap) this.map.remove(context);
    }

    public Object getValue(Object context, Object context2, Object context3) {
        TwoKeyMap twoKeyMap = (TwoKeyMap) this.map.get(context);
        if (twoKeyMap == null) {
            return null;
        }

        Map map1 = twoKeyMap.getInnerMap(context2);
        return map1 == null ? null : map1.get(context3);
    }

    public Object removeValue(Object context, Object context2, Object context3) {
        TwoKeyMap twoKeyMap = (TwoKeyMap) this.map.get(context);
        if (twoKeyMap != null) {
            Object context4 = twoKeyMap.removeValue(context2, context3);
            if (twoKeyMap.getKeyCount() == 0) {
                this.map.remove(context);
            }

            return context4;
        }
        return null;
    }

    public Enumeration keys() {
        return this.map.keys();
    }

    public boolean containsKeyPair(Object context, Object context2) {
        TwoKeyMap twoKeyMap = (TwoKeyMap) this.map.get(context);
        return twoKeyMap == null ? false : twoKeyMap.containsKey(context2);
    }

    public Map getInnerMap(Object context, Object context2) {
        TwoKeyMap twoKeyMap = (TwoKeyMap) this.map.get(context);
        return twoKeyMap == null ? null : twoKeyMap.getInnerMap(context2);
    }

    public Object putValue(Object context, Object context2, Object context3, Object context4) {
        TwoKeyMap twoKeyMap = (TwoKeyMap) this.map.get(context);
        if (twoKeyMap == null) {
            twoKeyMap = new TwoKeyMap(this.outerCapacity, this.innerCapacity);
            Object context5 = twoKeyMap.putValue(context2, context3, context4);
            this.map.put(context, twoKeyMap);
            return context5;
        }
        return twoKeyMap.putValue(context2, context3, context4);
    }
}
