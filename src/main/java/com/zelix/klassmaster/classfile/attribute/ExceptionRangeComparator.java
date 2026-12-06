package com.zelix.klassmaster.classfile.attribute;

import java.util.Comparator;

public class ExceptionRangeComparator implements Comparator {
    @Override
    public int compare(Object exceptionTableEntry, Object exceptionTableEntry2) {
        return this.compareRanges((ExceptionTableEntry) exceptionTableEntry, (ExceptionTableEntry) exceptionTableEntry2);
    }

    public int compareRanges(ExceptionTableEntry exceptionTableEntry1, ExceptionTableEntry exceptionTableEntry2) {
        int value = exceptionTableEntry1.getOffset(0) - exceptionTableEntry2.getOffset(0);
        return value == 0 ? exceptionTableEntry1.getOffset(1) - exceptionTableEntry2.getOffset(1) : value;
    }
}
