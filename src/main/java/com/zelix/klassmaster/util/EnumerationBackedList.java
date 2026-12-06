package com.zelix.klassmaster.util;

import java.util.*;

public class EnumerationBackedList implements List {
    private ArrayList elements = new ArrayList();

    public EnumerationBackedList(Enumeration enumeration) {
        while (enumeration.hasMoreElements()) {
            this.elements.add(enumeration.nextElement());
        }
    }

    @Override
    public Iterator iterator() {
        return this.elements.iterator();
    }

    @Override
    public Object[] toArray() {
        return this.elements.toArray();
    }

    @Override
    public boolean isEmpty() {
        return this.elements.isEmpty();
    }

    @Override
    public boolean equals(Object context) {
        return this.elements.equals(context);
    }

    @Override
    public boolean remove(Object context) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int size() {
        return this.elements.size();
    }

    @Override
    public Object[] toArray(Object[] objects) {
        return this.elements.toArray(objects);
    }

    @Override
    public boolean retainAll(Collection collection1) {
        throw new UnsupportedOperationException();
    }

    @Override
    public Object set(int value, Object context) {
        throw new UnsupportedOperationException();
    }

    @Override
    public List subList(int value, int value2) {
        return this.elements.subList(value, value2);
    }

    @Override
    public int indexOf(Object context) {
        return this.elements.indexOf(context);
    }

    @Override
    public boolean add(Object context) {
        throw new UnsupportedOperationException();
    }

    @Override
    public Object get(int value) {
        return this.elements.get(value);
    }

    @Override
    public boolean removeAll(Collection collection1) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean contains(Object context) {
        return this.elements.contains(context);
    }

    @Override
    public boolean addAll(int value, Collection collection1) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int hashCode() {
        return this.elements.hashCode();
    }

    @Override
    public int lastIndexOf(Object context) {
        return this.elements.lastIndexOf(context);
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean containsAll(Collection collection1) {
        return this.elements.containsAll(collection1);
    }

    @Override
    public ListIterator listIterator() {
        return this.elements.listIterator();
    }

    @Override
    public boolean addAll(Collection collection1) {
        throw new UnsupportedOperationException();
    }

    @Override
    public ListIterator listIterator(int value) {
        return this.elements.listIterator(value);
    }

    @Override
    public Object remove(int value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void add(int value, Object context) {
        throw new UnsupportedOperationException();
    }
}
