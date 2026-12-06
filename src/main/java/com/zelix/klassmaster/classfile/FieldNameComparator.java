package com.zelix.klassmaster.classfile;

import java.util.Comparator;

public class FieldNameComparator implements Comparator {
    @Override
    public int compare(Object fieldInfo, Object fieldInfo2) {
        return this.compareByName((FieldInfo) fieldInfo, (FieldInfo) fieldInfo2);
    }

    public int compareByName(FieldInfo fieldInfo, FieldInfo fieldInfo1) {
        String sourceName = fieldInfo.getSourceName();
        String sourceName2 = fieldInfo1.getSourceName();
        return sourceName.compareTo(sourceName2);
    }
}
