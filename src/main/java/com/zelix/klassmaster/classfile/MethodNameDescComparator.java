package com.zelix.klassmaster.classfile;

import com.zelix.klassmaster.obfuscator.flow.StaticInitCalleeAnalyzer;

import java.util.Comparator;

public class MethodNameDescComparator implements Comparator {
    public final StaticInitCalleeAnalyzer staticInitCalleeAnalyzer;

    public MethodNameDescComparator(StaticInitCalleeAnalyzer staticInitCalleeAnalyzer1) {
        this.staticInitCalleeAnalyzer = staticInitCalleeAnalyzer1;
    }

    public int compareByClassThenName(AbstractMethodInfo abstractMethodInfo, AbstractMethodInfo abstractMethodInfo1) {
        int value = abstractMethodInfo.getClassName().compareTo(abstractMethodInfo1.getClassName());
        return value != 0 ? value : abstractMethodInfo.getJvmName().compareTo(abstractMethodInfo1.getJvmName());
    }

    @Override
    public int compare(Object abstractMethodInfo, Object abstractMethodInfo2) {
        return this.compareByClassThenName((AbstractMethodInfo) abstractMethodInfo, (AbstractMethodInfo) abstractMethodInfo2);
    }
}
