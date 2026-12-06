package com.zelix.klassmaster.obfuscator.exclude;

import com.zelix.klassmaster.util.ZKMStringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.StringTokenizer;

public class PackageNamePattern implements PackagePatternSpec {
    public String packageName;

    public PackageNamePattern(String text) {
        this.packageName = text;
    }

    @Override
    public boolean hasDotSuffix() {
        return false;
    }

    @Override
    public String getSpecText() {
        return this.packageName.replace('/', '.') + '.';
    }

    @Override
    public List getNameSegments() {
        ArrayList arrayList = new ArrayList();
        StringTokenizer stringTokenizer = new StringTokenizer("/");

        while (stringTokenizer.hasMoreTokens()) {
            arrayList.add(stringTokenizer.nextToken());
        }

        return arrayList;
    }

    @Override
    public String getNamePattern() {
        return this.getSpecText();
    }

    @Override
    public boolean matchesName(String text) {
        return ZKMStringUtils.matchesWildcard(text, this.packageName);
    }

    @Override
    public boolean isLiteralName() {
        return this.packageName.indexOf("*") == -1;
    }

    @Override
    public boolean hasCaretTag() {
        return false;
    }

    @Override
    public double computeSpecificity() {
        int index = this.packageName.lastIndexOf("*");
        if (this.packageName.equals("*")) {
            return 1.0;
        }
        return index > -1 ? 0.5 : 0.1;
    }
}
