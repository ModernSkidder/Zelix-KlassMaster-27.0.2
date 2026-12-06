package com.zelix.klassmaster.obfuscator.rename;

import com.zelix.klassmaster.config.MixedCaseNamesMode;
import com.zelix.klassmaster.util.ListMultimap;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SharedSequenceClassNamer extends FileClassNameGenerator {
    public UniqueNameGenerator sharedGenerator;

    public SharedSequenceClassNamer(ClassRenameClashChecker classRenameClashChecker, boolean flag, boolean flag2,
            String text, int value, int value2, boolean flag3, MixedCaseNamesMode mixedCaseNamesMode1, HashMap hashMap,
            ListMultimap listMultimap, Map map1, List list1) {
        super(classRenameClashChecker, flag, flag2, text, value, value2, flag3, mixedCaseNamesMode1, hashMap, listMultimap, map1, list1);
    }

    @Override
    public UniqueNameGenerator createNameGenerator(char[] uniqueNameGenerator, char[] uniqueNameGenerator2, char[] bc,
            char[] bd, List list1) {
        if (this.sharedGenerator == null) {
            this.sharedGenerator = new UniqueNameGenerator(uniqueNameGenerator, uniqueNameGenerator2, bc, bd, list1, super.randomizeNames);
        }

        return this.sharedGenerator;
    }
}
