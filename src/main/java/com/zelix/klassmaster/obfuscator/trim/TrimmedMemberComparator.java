package com.zelix.klassmaster.obfuscator.trim;

import com.zelix.klassmaster.classfile.ClassFileBase;
import com.zelix.klassmaster.classfile.MemberInfo;

import java.util.Comparator;
import java.util.Map.Entry;

public class TrimmedMemberComparator implements Comparator {
    public final TrimProcessor trimProcessor;

    public TrimmedMemberComparator(TrimProcessor trimProcessor1) {
        this.trimProcessor = trimProcessor1;
    }

    @Override
    public int compare(Object entry, Object entry2) {
        return this.compareEntries((Entry) entry, (Entry) entry2);
    }

    public int compareEntries(Entry entry, Entry entry1) {
        long value = 34098694697362L;
        value = 118424667771482L ^ value;
        int bc = ((String) entry.getValue()).compareTo((String) entry1.getValue());
        if (bc == 0) {
            MemberInfo memberInfo1 = (MemberInfo) entry.getKey();
            MemberInfo memberInfo2 = (MemberInfo) entry1.getKey();
            ClassFileBase classFileBase1 = memberInfo1.getOwningClass();
            ClassFileBase classFileBase = memberInfo2.getOwningClass();
            int bd = classFileBase1.compareByName(classFileBase);
            return bd == 0 ? memberInfo1.compareByLowerCaseName(memberInfo2) : bd;
        }
        return bc;
    }
}
