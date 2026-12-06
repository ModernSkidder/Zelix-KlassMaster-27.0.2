package com.zelix.klassmaster.util;

import java.util.ListIterator;

public class ReadOnlyListIterator implements ListIterator {
    public final NonNullList list;
    public ListIterator delegate;

    public ReadOnlyListIterator(NonNullList nonNullList) {
        this.list = nonNullList;
        this.delegate = NonNullList.getDelegate(this.list).listIterator();
        this.delegate = NonNullList.getDelegate(nonNullList).listIterator();
    }

    public ReadOnlyListIterator(NonNullList nonNullList, int value) {
        this.list = nonNullList;
        this.delegate = NonNullList.getDelegate(this.list).listIterator();
        this.delegate = NonNullList.getDelegate(nonNullList).listIterator(value);
    }

    @Override
    public void remove() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void add(Object context) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean hasNext() {
        return this.delegate.hasNext();
    }

    @Override
    public Object next() {
        return this.delegate.next();
    }

    @Override
    public int previousIndex() {
        return this.delegate.previousIndex();
    }

    @Override
    public boolean hasPrevious() {
        return this.delegate.hasPrevious();
    }

    @Override
    public void set(Object context) {
        throw new UnsupportedOperationException();
    }

    @Override
    public Object previous() {
        return this.delegate.previous();
    }

    @Override
    public int nextIndex() {
        return this.delegate.nextIndex();
    }
}
