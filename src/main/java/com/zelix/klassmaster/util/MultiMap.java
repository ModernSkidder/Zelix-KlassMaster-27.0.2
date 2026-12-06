package com.zelix.klassmaster.util;

import java.util.Enumeration;
import java.util.List;
import java.util.Set;

public interface MultiMap {
    boolean isEmpty();

    boolean removeValue(Object context, Object context2);

    List getValues(Object context);

    int getKeyCount();

    Set entrySet();

    boolean containsKey(Object context);

    Set keySet();

    void addValue(Object context, Object context2);

    Enumeration allValues();

    Enumeration keys();

    boolean containsValue(Object context, Object context2);

    List removeKey(Object context);

    Enumeration valuesOf(Object context);

    int getValueCount();

    void clear();
}
