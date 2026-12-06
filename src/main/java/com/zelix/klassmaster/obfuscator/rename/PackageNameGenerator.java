package com.zelix.klassmaster.obfuscator.rename;

import com.zelix.klassmaster.changelog.ChangeLogMapping;
import com.zelix.klassmaster.classfile.hierarchy.ClassPathResolver;
import com.zelix.klassmaster.config.MixedCaseNamesMode;
import com.zelix.klassmaster.obfuscator.exclude.NameExclusionSet;
import com.zelix.klassmaster.util.ListMultimap;
import com.zelix.klassmaster.util.TwoKeyMap;
import com.zelix.klassmaster.util.ZKMUtils;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class PackageNameGenerator extends PackageNameGeneratorBase {
    public final Map generatorsByParent = ZKMUtils.createHashMap();
    public final String namePrefix;
    public List nameFileNames;
    public char[] firstChars;
    public char[] subsequentChars;
    public char[] archiveFirstChars;
    public char[] archiveSubsequentChars;

    public PackageNameGenerator(ClassPathResolver classPathResolver1, boolean flag, boolean flag2, boolean flag3,
            String text, MixedCaseNamesMode mixedCaseNamesMode1, List list1) {
        super(classPathResolver1, mixedCaseNamesMode1, flag3);
        this.namePrefix = text;
        this.nameFileNames = list1;
        switch (mixedCaseNamesMode1.getValue()) {
            case 0:
                if (!flag) {
                    this.firstChars = SequentialNameGenerator.UNICODE_MIXED_CASE_CHARS;
                    this.subsequentChars = SequentialNameGenerator.UNICODE_MIXED_CASE_CHARS;
                    this.archiveFirstChars = SequentialNameGenerator.UNICODE_MIXED_CASE_CHARS;
                    this.archiveSubsequentChars = SequentialNameGenerator.UNICODE_MIXED_CASE_CHARS;
                } else if (flag2) {
                    this.firstChars = SequentialNameGenerator.LETTER_UNDERSCORE_CHARS;
                    this.subsequentChars = SequentialNameGenerator.IDENTIFIER_CHARS;
                    this.archiveFirstChars = SequentialNameGenerator.LETTER_UNDERSCORE_CHARS;
                    this.archiveSubsequentChars = SequentialNameGenerator.IDENTIFIER_CHARS;
                } else {
                    this.firstChars = SequentialNameGenerator.DIGIT_CHARS;
                    this.subsequentChars = SequentialNameGenerator.IDENTIFIER_CHARS;
                    this.archiveFirstChars = SequentialNameGenerator.DIGIT_CHARS;
                    this.archiveSubsequentChars = SequentialNameGenerator.IDENTIFIER_CHARS;
                }
                break;
            case 1:
                if (!flag) {
                    this.firstChars = SequentialNameGenerator.UNICODE_LOWER_CHARS;
                    this.subsequentChars = SequentialNameGenerator.UNICODE_LOWER_CHARS;
                    this.archiveFirstChars = SequentialNameGenerator.UNICODE_LOWER_CHARS;
                    this.archiveSubsequentChars = SequentialNameGenerator.UNICODE_LOWER_CHARS;
                } else if (flag2) {
                    this.firstChars = SequentialNameGenerator.LOWER_UNDERSCORE_CHARS;
                    this.subsequentChars = SequentialNameGenerator.LOWER_DIGIT_UNDERSCORE_CHARS;
                    this.archiveFirstChars = SequentialNameGenerator.LOWER_UNDERSCORE_CHARS;
                    this.archiveSubsequentChars = SequentialNameGenerator.LOWER_DIGIT_UNDERSCORE_CHARS;
                } else {
                    this.firstChars = SequentialNameGenerator.DIGIT_CHARS;
                    this.subsequentChars = SequentialNameGenerator.LOWER_DIGIT_UNDERSCORE_CHARS;
                    this.archiveFirstChars = SequentialNameGenerator.DIGIT_CHARS;
                    this.archiveSubsequentChars = SequentialNameGenerator.LOWER_DIGIT_UNDERSCORE_CHARS;
                }
                break;
            case 2:
                if (!flag) {
                    this.firstChars = SequentialNameGenerator.UNICODE_LOWER_CHARS;
                    this.subsequentChars = SequentialNameGenerator.UNICODE_LOWER_CHARS;
                    this.archiveFirstChars = SequentialNameGenerator.UNICODE_MIXED_CASE_CHARS;
                    this.archiveSubsequentChars = SequentialNameGenerator.UNICODE_MIXED_CASE_CHARS;
                } else if (flag2) {
                    this.firstChars = SequentialNameGenerator.LOWER_UNDERSCORE_CHARS;
                    this.subsequentChars = SequentialNameGenerator.LOWER_DIGIT_UNDERSCORE_CHARS;
                    this.archiveFirstChars = SequentialNameGenerator.LETTER_UNDERSCORE_CHARS;
                    this.archiveSubsequentChars = SequentialNameGenerator.IDENTIFIER_CHARS;
                } else {
                    this.firstChars = SequentialNameGenerator.DIGIT_CHARS;
                    this.subsequentChars = SequentialNameGenerator.LOWER_DIGIT_UNDERSCORE_CHARS;
                    this.archiveFirstChars = SequentialNameGenerator.DIGIT_CHARS;
                    this.archiveSubsequentChars = SequentialNameGenerator.IDENTIFIER_CHARS;
                }
        }
    }

    @Override
    public String generatePackageName(String text, boolean flag, boolean flag2, ListMultimap listMultimap,
            TwoKeyMap twoKeyMap, Set set1, ChangeLogMapping changeLogMapping1,
            NameExclusionSet nameExclusionSet) throws IOException {
        UniqueNameGenerator uniqueNameGenerator = (UniqueNameGenerator) this.generatorsByParent.get(text);
        if (uniqueNameGenerator == null) {
            uniqueNameGenerator = new UniqueNameGenerator(
                    this.firstChars, this.subsequentChars, this.archiveFirstChars, this.archiveSubsequentChars, this.nameFileNames, this.isRandomizeNames()
            );
            this.generatorsByParent.put(text, uniqueNameGenerator);
        }

        boolean flag3 = flag2 && (this.namePrefix == null || this.namePrefix.length() == 0 || Character.isLetter(this.namePrefix.charAt(0)));

        String text2;
        do {
            text2 = this.nextName(uniqueNameGenerator, flag3 ? false : flag);
            if (flag3 && !Character.isLowerCase(text2.charAt(0))) {
                StringBuilder stringBuilder = new StringBuilder(text2);
                char character = Character.toLowerCase(text2.charAt(0));
                stringBuilder.setCharAt(0, character);
                text2 = stringBuilder.toString();
            }
        } while (!this.isPackageNameAvailable(text2, text, flag3, listMultimap, twoKeyMap, set1, changeLogMapping1, nameExclusionSet));

        return text2;
    }

    public String nextName(UniqueNameGenerator uniqueNameGenerator, boolean flag) {
        return uniqueNameGenerator.nextUniqueName(this.namePrefix, flag);
    }
}
