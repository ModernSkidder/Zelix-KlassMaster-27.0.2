package com.zelix.klassmaster.obfuscator.trim;

import com.zelix.klassmaster.classfile.ClassFileBase;
import com.zelix.klassmaster.classfile.ProgramClass;

import java.util.Comparator;
import java.util.Map.Entry;

public class ClassReasonComparator implements Comparator {
    public final TrimProcessor trimProcessor;

    public ClassReasonComparator(TrimProcessor trimProcessor1) {
        this.trimProcessor = trimProcessor1;
    }

    @Override
    public int compare(Object entry, Object entry2) {
        return this.compareEntries((Entry) entry, (Entry) entry2);
    }

    public int compareEntries(Entry entry, Entry entry1) {
        long value = 37711697487566L;
        value = 53698748699779L ^ value;
        int bc = ((String) entry.getValue()).compareTo((String) entry1.getValue());
        if (bc == 0) {
            ProgramClass programClass1 = (ProgramClass) entry.getKey();
            ClassFileBase classFileBase = (ClassFileBase) entry1.getKey();
            return programClass1.compareByName(classFileBase);
        }
        return bc;
    }
}
