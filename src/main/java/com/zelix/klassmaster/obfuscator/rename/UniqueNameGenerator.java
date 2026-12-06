package com.zelix.klassmaster.obfuscator.rename;

import com.zelix.klassmaster.util.ZKMUtils;

import java.util.List;
import java.util.Set;

public class UniqueNameGenerator {
    private static int[] flowCounters;

    static {
        if (getFlowCounters() != null) {
            setFlowCounters(new int[5]);
        }
    }

    public final Set usedNames = ZKMUtils.createHashSet();
    public final SequentialNameGenerator defaultGenerator;
    public final SequentialNameGenerator archiveGenerator;

    public UniqueNameGenerator(char[] sequentialNameGenerator, char[] sequentialNameGenerator2, char[] bc, char[] bd,
            List list1, boolean flag) {
        this.defaultGenerator = new SequentialNameGenerator(sequentialNameGenerator, sequentialNameGenerator2, list1, flag);
        this.archiveGenerator = new SequentialNameGenerator(bc, bd, list1, flag);
    }

    public static int[] getFlowCounters() {
        return flowCounters;
    }

    public static void setFlowCounters(int[] values) {
        flowCounters = values;
    }

    public final String nextUniqueName(String text, boolean flag) {
        SequentialNameGenerator sequentialNameGenerator;
        if (flag) {
            sequentialNameGenerator = this.archiveGenerator;
        } else {
            sequentialNameGenerator = this.defaultGenerator;
        }

        String text2;
        Set set1;
        do {
            if (text != null) {
                text2 = sequentialNameGenerator.nextPrefixedName(text);
                set1 = this.usedNames;
            } else {
                text2 = sequentialNameGenerator.nextName();
                set1 = this.usedNames;
            }
        } while (!set1.add(text2));

        return text2;
    }
}
