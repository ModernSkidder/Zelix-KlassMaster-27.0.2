package com.zelix.klassmaster.obfuscator.rename;

import com.zelix.klassmaster.classfile.ProgramClass;
import com.zelix.klassmaster.classfile.hierarchy.ClassHierarchyNode;
import com.zelix.klassmaster.config.HiddenOptionFlags;
import com.zelix.klassmaster.config.MixedCaseNamesMode;
import com.zelix.klassmaster.util.ListMultimap;
import com.zelix.klassmaster.util.Triple;
import com.zelix.klassmaster.util.ZKMUtils;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FileClassNameGenerator extends ClassNameGenerator {
    public Map generatorsByPackage = ZKMUtils.createHashMap();
    public Map generatorsByOuterPrefix = ZKMUtils.createHashMap();
    public char[] firstChars;
    public char[] subsequentChars;
    public char[] archiveFirstChars;
    public char[] archiveSubsequentChars;
    public String namePrefix;
    public List nameFileNames;

    public FileClassNameGenerator(ClassRenameClashChecker classRenameClashChecker, boolean flag, boolean flag2,
            String text, int value, int value2, boolean flag3, MixedCaseNamesMode mixedCaseNamesMode1, HashMap hashMap,
            ListMultimap listMultimap, Map map1, List list1) {
        super(classRenameClashChecker, hashMap, listMultimap, map1, value, value2, flag3);
        switch (mixedCaseNamesMode1.getValue()) {
            case 0:
                if (!flag) {
                    this.firstChars = SequentialNameGenerator.UNICODE_MIXED_CASE_CHARS.clone();
                    this.subsequentChars = SequentialNameGenerator.UNICODE_MIXED_CASE_CHARS.clone();
                    this.archiveFirstChars = SequentialNameGenerator.UNICODE_MIXED_CASE_CHARS.clone();
                    this.archiveSubsequentChars = SequentialNameGenerator.UNICODE_MIXED_CASE_CHARS.clone();
                } else if (flag2) {
                    this.firstChars = SequentialNameGenerator.LETTER_UNDERSCORE_CHARS.clone();
                    this.subsequentChars = SequentialNameGenerator.IDENTIFIER_CHARS.clone();
                    this.archiveFirstChars = SequentialNameGenerator.LETTER_UNDERSCORE_CHARS.clone();
                    this.archiveSubsequentChars = SequentialNameGenerator.IDENTIFIER_CHARS.clone();
                } else {
                    this.firstChars = SequentialNameGenerator.DIGIT_CHARS.clone();
                    this.subsequentChars = SequentialNameGenerator.IDENTIFIER_CHARS.clone();
                    this.archiveFirstChars = SequentialNameGenerator.DIGIT_CHARS.clone();
                    this.archiveSubsequentChars = SequentialNameGenerator.IDENTIFIER_CHARS.clone();
                }
                break;
            case 1:
                if (!flag) {
                    this.firstChars = SequentialNameGenerator.UNICODE_LOWER_CHARS.clone();
                    this.subsequentChars = SequentialNameGenerator.UNICODE_LOWER_CHARS.clone();
                    this.archiveFirstChars = SequentialNameGenerator.UNICODE_LOWER_CHARS.clone();
                    this.archiveSubsequentChars = SequentialNameGenerator.UNICODE_LOWER_CHARS.clone();
                } else if (flag2) {
                    this.firstChars = SequentialNameGenerator.LOWER_UNDERSCORE_CHARS.clone();
                    this.subsequentChars = SequentialNameGenerator.LOWER_DIGIT_UNDERSCORE_CHARS.clone();
                    this.archiveFirstChars = SequentialNameGenerator.LOWER_UNDERSCORE_CHARS.clone();
                    this.archiveSubsequentChars = SequentialNameGenerator.LOWER_DIGIT_UNDERSCORE_CHARS.clone();
                } else {
                    this.firstChars = SequentialNameGenerator.DIGIT_CHARS.clone();
                    this.subsequentChars = SequentialNameGenerator.LOWER_DIGIT_UNDERSCORE_CHARS.clone();
                    this.archiveFirstChars = SequentialNameGenerator.DIGIT_CHARS.clone();
                    this.archiveSubsequentChars = SequentialNameGenerator.LOWER_DIGIT_UNDERSCORE_CHARS.clone();
                }
                break;
            case 2:
                if (!flag) {
                    this.firstChars = SequentialNameGenerator.UNICODE_LOWER_CHARS.clone();
                    this.subsequentChars = SequentialNameGenerator.UNICODE_LOWER_CHARS.clone();
                    this.archiveFirstChars = SequentialNameGenerator.UNICODE_MIXED_CASE_CHARS.clone();
                    this.archiveSubsequentChars = SequentialNameGenerator.UNICODE_MIXED_CASE_CHARS.clone();
                } else if (flag2) {
                    this.firstChars = SequentialNameGenerator.LOWER_UNDERSCORE_CHARS.clone();
                    this.subsequentChars = SequentialNameGenerator.LOWER_DIGIT_UNDERSCORE_CHARS.clone();
                    this.archiveFirstChars = SequentialNameGenerator.LETTER_UNDERSCORE_CHARS.clone();
                    this.archiveSubsequentChars = SequentialNameGenerator.IDENTIFIER_CHARS.clone();
                } else {
                    this.firstChars = SequentialNameGenerator.DIGIT_CHARS.clone();
                    this.subsequentChars = SequentialNameGenerator.LOWER_DIGIT_UNDERSCORE_CHARS.clone();
                    this.archiveFirstChars = SequentialNameGenerator.DIGIT_CHARS.clone();
                    this.archiveSubsequentChars = SequentialNameGenerator.IDENTIFIER_CHARS.clone();
                }
        }

        this.namePrefix = text;
        this.nameFileNames = list1;
        if (classRenameClashChecker.isRandomizeOrder()) {
            ZKMUtils.shuffleChars(this.subsequentChars);
            ZKMUtils.shuffleChars(this.archiveSubsequentChars);
        }
    }

    public UniqueNameGenerator createNameGenerator(char[] uniqueNameGenerator, char[] uniqueNameGenerator2, char[] bc,
            char[] bd, List list1) {
        return new UniqueNameGenerator(uniqueNameGenerator, uniqueNameGenerator2, bc, bd, list1, super.randomizeNames);
    }

    @Override
    public String generateNewName(ClassHierarchyNode classHierarchyNode, String text, HashMap hashMap, String text2,
            Triple triple, boolean flag) throws IOException {
        String text3;
        String text4;
        if (triple != null) {
            text3 = (String) triple.getSecond();
            text4 = (String) triple.getThird();
            if (triple.getFirst() == null) {
                text3 = text3 + "zzzz";
            }
        } else {
            text3 = "";
            text4 = "";
        }

        boolean referencedFromXml = classHierarchyNode.getProgramClass().isReferencedFromXml();
        boolean flag2 = flag;
        HashMap hashMap1 = hashMap;
        String text5 = text4;
        String text6 = text3;
        String text7 = text2;
        String text8 = text;
        return this.buildUniqueClassName(text8, text7, text6, text5, hashMap1, flag2, referencedFromXml);
    }

    @Override
    public String generateFallbackName(ClassHierarchyNode classHierarchyNode, boolean flag) throws IOException {
        ProgramClass programClass1 = classHierarchyNode.getProgramClass();
        Triple triple = super.exclusionSet.getClassLink(programClass1);
        String text;
        String text2;
        FileClassNameGenerator fileClassNameGenerator1;
        String text3;
        String className;
        if (triple != null) {
            text = (String) triple.getSecond();
            text2 = (String) triple.getThird();
            fileClassNameGenerator1 = this;
            text3 = "";
            className = classHierarchyNode.getClassName();
        } else {
            text = "";
            text2 = "";
            fileClassNameGenerator1 = this;
            text3 = "";
            className = classHierarchyNode.getClassName();
        }

        Boolean boolean2 = programClass1.isReferencedFromXml();
        Boolean boolean1 = flag;
        HashMap hashMap1 = (HashMap) null;
        boolean flag2 = boolean1;
        boolean flag3 = boolean2;
        boolean flag4 = flag2;
        HashMap hashMap = hashMap1;
        String text4 = text2;
        String text5 = text;
        String text6 = className;
        String text7 = text3;
        return fileClassNameGenerator1.buildUniqueClassName(text7, text6, text5, text4, hashMap, flag4, flag3);
    }

    public String nextNameInScope(String text, String text2, HashMap hashMap, boolean flag) {
        if (text2.equals("")) {
            UniqueNameGenerator uniqueNameGenerator1 = (UniqueNameGenerator) this.generatorsByPackage.get(text);
            if (uniqueNameGenerator1 == null) {
                uniqueNameGenerator1 = this.createNameGenerator(
                        this.firstChars, this.subsequentChars, this.archiveFirstChars, this.archiveSubsequentChars, this.nameFileNames
                );
                this.generatorsByPackage.put(text, uniqueNameGenerator1);
            }

            return uniqueNameGenerator1.nextUniqueName(this.namePrefix, flag);
        }
        UniqueNameGenerator uniqueNameGenerator = (UniqueNameGenerator) this.generatorsByOuterPrefix.get(text2);
        if (uniqueNameGenerator == null) {
            uniqueNameGenerator = this.createNameGenerator(
                    this.firstChars, this.subsequentChars, this.archiveFirstChars, this.archiveSubsequentChars, this.nameFileNames
            );
            this.generatorsByOuterPrefix.put(text2, uniqueNameGenerator);
        }
        UniqueNameGenerator uniqueNameGenerator2 = uniqueNameGenerator;
        String text3 = this.namePrefix;
        while (true) {
            String text4 = uniqueNameGenerator2.nextUniqueName(text3, flag);
            if (text4 != null && HiddenOptionFlags.MARK_GENERATED_CLASS_NAMES) {
                text4 = text4 + "__";
            }

            if (text4 != null) {
                if (hashMap == null || !hashMap.containsValue(text4)) {
                    return text4;
                }

                uniqueNameGenerator2 = uniqueNameGenerator;
                text3 = this.namePrefix;
            } else {
                uniqueNameGenerator2 = uniqueNameGenerator;
                text3 = this.namePrefix;
            }
        }
    }

    public String buildUniqueClassName(String text, String text2, String text3, String text4, HashMap hashMap,
            boolean flag, boolean flag2) throws IOException {
        String renamedPackagePrefix = "";
        if (text.equals("")) {
            renamedPackagePrefix = this.getRenamedPackagePrefix(text2);
        }

        boolean flag3 = flag2
                && text.length() == 0
                && text3.length() == 0
                && (
                this.namePrefix == null
                        || this.namePrefix.length() == 0
                        || !Character.isUpperCase(this.namePrefix.charAt(0)) && Character.isLetter(this.namePrefix.charAt(0))
        );

        String text5;
        do {
            String text6 = this.nextNameInScope(renamedPackagePrefix, text, hashMap, flag3 ? true : flag);
            if (flag3 && !Character.isUpperCase(text6.charAt(0)) && Character.isLetter(text6.charAt(0))) {
                StringBuilder stringBuilder = new StringBuilder(text6);
                char character = Character.toUpperCase(text6.charAt(0));
                stringBuilder.setCharAt(0, character);
                text6 = stringBuilder.toString();
            }

            text5 = renamedPackagePrefix + text + text3 + text6 + text4;
        } while (!this.isNameAvailable(text2, text5, flag, flag3));

        return text5;
    }
}
