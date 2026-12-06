package com.zelix.klassmaster.util;

import java.util.Iterator;
import java.util.NoSuchElementException;

public class ArrayCollectionIterator implements Iterator {
    private static final String GREATER_OR_EQUAL = ">=";
    public final ArrayCollection collection;
    public int index;

    public ArrayCollectionIterator(ArrayCollection arrayCollection) {
        this.collection = arrayCollection;
    }

    @Override
    public boolean hasNext() {
        return this.index < ArrayCollection.getElements(this.collection).length;
    }

    @Override
    public void remove() {
        throw new UnsupportedOperationException();
    }

    @Override
    public Object next() {
        if (this.index >= ArrayCollection.getElements(this.collection).length) {
            throw new NoSuchElementException(this.index + GREATER_OR_EQUAL + ArrayCollection.getElements(this.collection).length);
        }
        return ArrayCollection.getElements(this.collection)[this.index++];
    }
}
