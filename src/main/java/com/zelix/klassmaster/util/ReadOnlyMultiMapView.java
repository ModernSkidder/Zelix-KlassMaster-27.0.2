package com.zelix.klassmaster.util;

import java.util.ArrayList;
import java.util.Enumeration;
import java.util.List;
import java.util.Set;

public class ReadOnlyMultiMapView implements MultiMap {
    public final ListMultimap delegate;

    public ReadOnlyMultiMapView(ListMultimap listMultimap) {
        this.delegate = listMultimap;
    }

    @Override
    public Enumeration allValues() {
        return this.delegate.allValues();
    }

    @Override
    public synchronized Enumeration keys() {
        return this.delegate.keys();
    }

    @Override
    public boolean isEmpty() {
        return this.delegate.isEmpty();
    }

    @Override
    public int getKeyCount() {
        return this.delegate.getKeyCount();
    }

    @Override
    public List getValues(Object context) {
        List list1 = this.delegate.getValues(context);
        return list1 != null ? new ArrayList(list1) : null;
    }

    @Override
    public int getValueCount() {
        return this.delegate.getValueCount();
    }

    @Override
    public boolean removeValue(Object context, Object context2) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean containsKey(Object context) {
        return this.delegate.containsKey(context);
    }

    @Override
    public synchronized Set keySet() {
        return ZKMUtils.createHashSetFrom(this.delegate.keySet());
    }

    @Override
    public void addValue(Object context, Object context2) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public Set entrySet() {
        return ZKMUtils.createHashSetFrom(this.delegate.entrySet());
    }

    @Override
    public boolean containsValue(Object context, Object context2) {
        return this.delegate.containsValue(context, context2);
    }

    @Override
    public List removeKey(Object context) {
        throw new UnsupportedOperationException();
    }

    @Override
    public Enumeration valuesOf(Object context) {
        return this.delegate.valuesOf(context);
    }
}
