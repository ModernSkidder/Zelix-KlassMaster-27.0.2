package com.zelix.klassmaster.util;

import java.util.Enumeration;
import java.util.Map;

public class ReadOnlyMultiMap {
    private static final String NULL_ARGUMENT_MESSAGE = "Null argument not allowed";
    public TwoKeyMap map;

    public ReadOnlyMultiMap(TwoKeyMap twoKeyMap) {
        if (twoKeyMap == null) {
            throw new IllegalArgumentException(NULL_ARGUMENT_MESSAGE);
        }

        this.map = twoKeyMap;
    }

    public final int getKeyCount() {
        return this.map.getKeyCount();
    }

    @Override
    public final Object clone() {
        return new ReadOnlyMultiMap(ZKMUtils.copyTwoKeyMap(this.map));
    }

    public EnumerableMap getInnerMap(Object context) {
        Map map1 = this.map.getInnerMap(context);
        return map1 != null ? new EnumerableMap(map1) : null;
    }

    public final synchronized Enumeration keys() {
        return this.map.keys();
    }

    public final Object getValue(Object context, Object context2) {
        return this.map.getValue(context, context2);
    }
}
