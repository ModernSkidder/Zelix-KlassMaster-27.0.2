package com.zelix.klassmaster.util;

import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;

public class NonNullList implements List {
    private static final String NULL_ARGUMENT_MESSAGE = "Null argument not allowed";
    private final List delegate;

    public NonNullList(List list1) {
        if (list1 == null) {
            throw new IllegalArgumentException(NULL_ARGUMENT_MESSAGE);
        }

        this.delegate = list1;
    }

    public static List getDelegate(NonNullList nonNullList) {
        return nonNullList.delegate;
    }

    @Override
    public boolean addAll(int value, Collection collection1) {
        throw new UnsupportedOperationException();
    }

    @Override
    public final int size() {
        return this.delegate.size();
    }

    @Override
    public boolean addAll(Collection collection1) {
        throw new UnsupportedOperationException();
    }

    @Override
    public final boolean containsAll(Collection collection1) {
        return this.delegate.containsAll(collection1);
    }

    @Override
    public boolean retainAll(Collection collection1) {
        throw new UnsupportedOperationException();
    }

    @Override
    public final int indexOf(Object context) {
        return this.delegate.indexOf(context);
    }

    @Override
    public void add(int value, Object context) {
        throw new UnsupportedOperationException();
    }

    @Override
    public final boolean contains(Object context) {
        return this.delegate.contains(context);
    }

    @Override
    public Object[] toArray(Object[] objects) {
        return this.delegate.toArray(objects);
    }

    @Override
    public ListIterator listIterator(int value) {
        return new ReadOnlyListIterator(this, value);
    }

    @Override
    public ListIterator listIterator() {
        return new ReadOnlyListIterator(this);
    }

    @Override
    public Object remove(int value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public Object[] toArray() {
        return this.delegate.toArray();
    }

    @Override
    public final boolean isEmpty() {
        return this.delegate.isEmpty();
    }

    @Override
    public List subList(int value, int value2) {
        return new NonNullList(this.delegate.subList(value, value2));
    }

    @Override
    public boolean remove(Object context) {
        throw new UnsupportedOperationException();
    }

    @Override
    public Object set(int value, Object context) {
        throw new UnsupportedOperationException();
    }

    @Override
    public Iterator iterator() {
        return new UnmodifiableListIterator(this);
    }

    @Override
    public boolean add(Object context) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public final int lastIndexOf(Object context) {
        return this.delegate.lastIndexOf(context);
    }

    @Override
    public Object get(int value) {
        return this.delegate.get(value);
    }

    @Override
    public boolean removeAll(Collection collection1) {
        throw new UnsupportedOperationException();
    }
}
