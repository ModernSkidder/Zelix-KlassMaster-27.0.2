package com.zelix.klassmaster.classfile;

import java.util.Comparator;

public class MethodSignatureComparator implements Comparator {
    @Override
    public int compare(Object methodInfo, Object methodInfo2) {
        return this.compareBySignature((MethodInfo) methodInfo, (MethodInfo) methodInfo2);
    }

    public int compareBySignature(MethodInfo methodInfo1, MethodInfo methodInfo2) {
        String text = methodInfo1.getJvmName() + methodInfo1.getDescriptor();
        String text2 = methodInfo2.getJvmName() + methodInfo2.getDescriptor();
        return text.compareTo(text2);
    }
}
