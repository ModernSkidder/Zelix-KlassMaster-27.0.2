package com.zelix.klassmaster.util;

import java.util.Map;

public class ThreeKeySetMultiMap {
    public final int nestedCapacity = 10;
    public final int innerCapacity = 16;
    public final int valueSetCapacity = 16;
    public Map map = ZKMUtils.createHashMap(75);

    public ThreeKeySetMultiMap(int value, int value2, int bc, int bd) {}

    public ThreeKeySetMultiMap(int value, int value2) {
        this(75, 10, 16, 16);
    }

    public ThreeKeySetMultiMap() {
        this(75, 10);
    }

    public void clear() {
        this.map.clear();
    }

    public SetMultiMap getSetMultiMap(Object context, Object context2) {
        TwoKeySetMultiMap twoKeySetMultiMap = (TwoKeySetMultiMap) this.map.get(context);
        return twoKeySetMultiMap == null ? null : twoKeySetMultiMap.getSetMultiMap(context2);
    }

    public boolean addValue(Object context, Object context2, Object context3, Object context4) {
        TwoKeySetMultiMap twoKeySetMultiMap = (TwoKeySetMultiMap) this.map.get(context);
        if (twoKeySetMultiMap == null) {
            twoKeySetMultiMap = new TwoKeySetMultiMap(this.nestedCapacity, this.innerCapacity, this.valueSetCapacity);
            boolean flag = twoKeySetMultiMap.addValue(context2, context3, context4);
            this.map.put(context, twoKeySetMultiMap);
            return flag;
        }
        return twoKeySetMultiMap.addValue(context2, context3, context4);
    }
}
