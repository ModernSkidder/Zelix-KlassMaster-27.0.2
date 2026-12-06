package com.zelix.klassmaster.obfuscator.rename;

import com.zelix.klassmaster.changelog.ChangeLogMapping;
import com.zelix.klassmaster.classfile.hierarchy.ClassPathResolver;
import com.zelix.klassmaster.config.MixedCaseNamesMode;
import com.zelix.klassmaster.obfuscator.exclude.NameExclusionSet;
import com.zelix.klassmaster.util.ListMultimap;
import com.zelix.klassmaster.util.TwoKeyMap;

import java.io.IOException;
import java.util.Set;

public abstract class PackageNameGeneratorBase {
    private final MixedCaseNamesMode mixedCaseNamesMode;
    public ClassPathResolver classPathResolver;
    public boolean randomizeNames;

    public PackageNameGeneratorBase(ClassPathResolver classPathResolver1, MixedCaseNamesMode mixedCaseNamesMode1,
            boolean randomizeNames) {
        this.classPathResolver = classPathResolver1;
        this.mixedCaseNamesMode = mixedCaseNamesMode1;
        this.randomizeNames = randomizeNames;
    }

    public abstract String generatePackageName(String text, boolean flag, boolean flag2, ListMultimap listMultimap,
            TwoKeyMap twoKeyMap, Set set1, ChangeLogMapping changeLogMapping1,
            NameExclusionSet nameExclusionSet) throws IOException;

    public boolean isRandomizeNames() {
        return this.randomizeNames;
    }

    public final boolean isPackageNameAvailable(String text, String text2, boolean flag, ListMultimap listMultimap,
            TwoKeyMap twoKeyMap, Set set1, ChangeLogMapping changeLogMapping1,
            NameExclusionSet nameExclusionSet) throws IOException {
        String text3 = text2 + (text2.length() > 0 ? "/" : "") + text;
        if (listMultimap.containsKey(text3)) {
            return false;
        } else if (changeLogMapping1 != null && changeLogMapping1.isNewPackageName(text3)) {
            return false;
        } else if (changeLogMapping1 != null && changeLogMapping1.isNewClassName(text3)) {
            return false;
        } else if (twoKeyMap.containsKeys(text2, text)) {
            return false;
        } else if (set1 != null && set1.contains(text)) {
            return false;
        } else {
            return flag && !Character.isLowerCase(text.charAt(0))
                    ? false
                    : !nameExclusionSet.isPackageExcluded(text3) || !this.classPathResolver.hasPackageDirectory(text3);
        }
    }
}
