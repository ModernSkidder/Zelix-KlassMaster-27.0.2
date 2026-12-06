package com.zelix.klassmaster.util;

import com.zelix.klassmaster.classfile.hierarchy.ClassRepository;

import java.util.Comparator;

public class EntryIntegerValueComparator implements Comparator {
    public final ClassRepository classRepository;

    public EntryIntegerValueComparator(ClassRepository classRepository1) {
        this.classRepository = classRepository1;
    }

    @Override
    public int compare(Object objectPair, Object objectPair2) {
        return this.compareIntValues((ObjectPair) objectPair, (ObjectPair) objectPair2);
    }

    public int compareIntValues(ObjectPair objectPair, ObjectPair objectPair1) {
        return (Integer) objectPair.getSecond() - (Integer) objectPair1.getSecond();
    }
}
