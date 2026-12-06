package com.zelix.klassmaster.changelog;

import com.zelix.klassmaster.obfuscator.flow.OpaquePredicateField;
import com.zelix.klassmaster.util.ObjectPair;

import java.util.Comparator;

public class ChangeLogKeyComparator implements Comparator {
    public final ChangeLogWriter writer;

    public ChangeLogKeyComparator(ChangeLogWriter changeLogWriter1) {
        this.writer = changeLogWriter1;
    }

    @Override
    public int compare(Object objectPair, Object objectPair2) {
        return this.compareFlowEntries((ObjectPair) objectPair, (ObjectPair) objectPair2);
    }

    public int compareFlowEntries(ObjectPair objectPair, ObjectPair objectPair1) {
        String ownerClassName = ((OpaquePredicateField) objectPair.getSecond()).getOwnerClassName();
        String ownerClassName2 = ((OpaquePredicateField) objectPair1.getSecond()).getOwnerClassName();
        int value = ownerClassName.compareTo(ownerClassName2);
        if (value == 0) {
            String text = (String) objectPair.getFirst();
            String text2 = (String) objectPair1.getFirst();
            return text.compareTo(text2);
        }
        return value;
    }
}
