package com.zelix.klassmaster.obfuscator.parameters;

import com.zelix.klassmaster.classfile.MethodInfo;

import java.util.Comparator;

public class MethodNameComparator implements Comparator {
    public final MethodParameterChangeSet changeSet;

    public MethodNameComparator(MethodParameterChangeSet methodParameterChangeSet) {
        this.changeSet = methodParameterChangeSet;
    }

    @Override
    public int compare(Object methodInfo, Object methodInfo2) {
        return this.compareMethods((MethodInfo) methodInfo, (MethodInfo) methodInfo2);
    }

    public int compareMethods(MethodInfo methodInfo1, MethodInfo methodInfo2) {
        int value = methodInfo1.getOriginalMemberName().toLowerCase().compareTo(methodInfo2.getOriginalMemberName().toLowerCase());
        return value == 0 ? methodInfo1.getOriginalDescriptor().toLowerCase().compareTo(methodInfo2.getOriginalDescriptor().toLowerCase()) : value;
    }
}
