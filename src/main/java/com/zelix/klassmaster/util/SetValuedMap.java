package com.zelix.klassmaster.util;

import java.util.Enumeration;
import java.util.List;
import java.util.Set;

public interface SetValuedMap {
    int getKeyCount();

    boolean containsValue(Object context, Object context2);

    boolean isEmpty();

    Set getValues(Object context);

    boolean removeValue(Object context, Object context2);

    Set keySet();

    boolean containsKey(Object context);

    List getValueList(Object context);

    Set removeKey(Object context);

    void retainValues(Object[] objects);

    Enumeration keys();

    boolean addValue(Object context, Object context2);

    void clear();
}
