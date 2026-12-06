package com.zelix.klassmaster.classfile.insn;

import com.zelix.klassmaster.util.ObjectPair;
import com.zelix.klassmaster.util.RankedValue;

import java.util.Comparator;

public class InstructionPositionComparator implements Comparator {
    public final MethodBytecode methodBytecode;

    public InstructionPositionComparator(MethodBytecode methodBytecode1) {
        this.methodBytecode = methodBytecode1;
    }

    @Override
    public int compare(Object objectPair, Object objectPair2) {
        return this.compareByRank((ObjectPair) objectPair, (ObjectPair) objectPair2);
    }

    public int compareByRank(ObjectPair objectPair, ObjectPair objectPair1) {
        long value = 123201644296177L;
        value = 37463384023572L ^ value;
        RankedValue rankedValue1 = (RankedValue) objectPair.getFirst();
        RankedValue rankedValue = (RankedValue) objectPair1.getFirst();
        return rankedValue1.compareByRank(rankedValue);
    }
}
