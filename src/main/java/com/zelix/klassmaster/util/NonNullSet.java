package com.zelix.klassmaster.util;

import java.util.Collection;
import java.util.Iterator;
import java.util.Set;

public class NonNullSet implements Set {
    private static final String NULL_ARGUMENT_MESSAGE = "Null argument not allowed";
    private Set delegate;

    public NonNullSet(Set set1) {
        if (set1 == null) {
            throw new IllegalArgumentException(NULL_ARGUMENT_MESSAGE);
        }

        this.delegate = set1;
    }

    public static Set getDelegate(NonNullSet nonNullSet) {
        return nonNullSet.delegate;
    }

    @Override
    public boolean retainAll(Collection collection1) {
        throw new UnsupportedOperationException();
    }

    @Override
    public Iterator iterator() {
        return new ReadOnlySetIterator(this);
    }

    @Override
    public Object[] toArray() {
        return this.delegate.toArray();
    }

    @Override
    public boolean removeAll(Collection collection1) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(Object context) {
        throw new UnsupportedOperationException();
    }

    @Override
    public final boolean containsAll(Collection collection1) {
        return this.delegate.containsAll(collection1);
    }

    @Override
    public boolean addAll(Collection collection1) {
        throw new UnsupportedOperationException();
    }

    @Override
    public final int size() {
        return this.delegate.size();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public final boolean contains(Object context) {
        return this.delegate.contains(context);
    }

    @Override
    public boolean add(Object context) {
        throw new UnsupportedOperationException();
    }

    @Override
    public Object[] toArray(Object[] objects) {
        return this.delegate.toArray(objects);
    }

    @Override
    public final boolean isEmpty() {
        return this.delegate.isEmpty();
    }
}
