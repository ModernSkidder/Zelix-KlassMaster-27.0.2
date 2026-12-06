package com.zelix.klassmaster.obfuscator.trim;

import com.zelix.klassmaster.classfile.MemberInfo;

import java.util.Comparator;

public class MemberNameComparator implements Comparator {
    public final TrimProcessor trimProcessor;

    public MemberNameComparator(TrimProcessor trimProcessor1) {
        this.trimProcessor = trimProcessor1;
    }

    @Override
    public int compare(Object memberInfo, Object memberInfo2) {
        return this.compareByName((MemberInfo) memberInfo, (MemberInfo) memberInfo2);
    }

    public int compareByName(MemberInfo memberInfo1, MemberInfo memberInfo2) {
        String sourceName = memberInfo1.getSourceName();
        String sourceName2 = memberInfo2.getSourceName();
        return sourceName.compareTo(sourceName2);
    }
}
