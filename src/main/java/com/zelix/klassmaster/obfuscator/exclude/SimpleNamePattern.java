package com.zelix.klassmaster.obfuscator.exclude;

import com.zelix.klassmaster.script.parser.ast.ASTRenameFilterParameter;
import com.zelix.klassmaster.util.ZKMStringUtils;

public class SimpleNamePattern implements ClassNamePattern {
    public String namePattern;

    public SimpleNamePattern(String text) {
        this.namePattern = text;
    }

    @Override
    public String getSpecText() {
        return this.namePattern;
    }

    @Override
    public boolean hasPlusTag() {
        return false;
    }

    @Override
    public boolean isLiteralName() {
        return this.namePattern.indexOf("*") == -1;
    }

    @Override
    public boolean hasCaretTag() {
        return false;
    }

    @Override
    public boolean matchesName(String text) {
        return ZKMStringUtils.matchesWildcard(text, this.namePattern);
    }

    @Override
    public double computeSpecificity(Object context, Object context2) {
        double number = 1.0;
        if (!ASTRenameFilterParameter.isAnyWildcard(this.namePattern)) {
            if (!ASTRenameFilterParameter.containsWildcard(this.namePattern)) {
                number *= 0.1;
            } else {
                number *= 0.5;
            }
        }

        return number;
    }

    @Override
    public String getNamePattern() {
        return this.namePattern;
    }
}
