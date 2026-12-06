package com.zelix.klassmaster.util;

import com.zelix.klassmaster.classfile.insn.MethodBytecode;

import java.util.Comparator;

public class PriorityEntryComparator implements Comparator {
    public final MethodBytecode methodBytecode;

    public PriorityEntryComparator(MethodBytecode methodBytecode1) {
        this.methodBytecode = methodBytecode1;
    }

    public int compareByRank(ObjectPair objectPair, ObjectPair objectPair1) {
        long value = 103576194117595L;
        value = 85835464310795L ^ value;
        RankedValue rankedValue1 = (RankedValue) objectPair.getFirst();
        RankedValue rankedValue = (RankedValue) objectPair1.getFirst();
        return rankedValue1.compareByRank(rankedValue);
    }

    @Override
    public int compare(Object objectPair, Object objectPair2) {
        return this.compareByRank((ObjectPair) objectPair, (ObjectPair) objectPair2);
    }
}
