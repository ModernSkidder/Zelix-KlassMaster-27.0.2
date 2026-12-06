package com.zelix.klassmaster.script.parser.ast;

import com.zelix.klassmaster.obfuscator.exclude.QualifiedNameMatcher;
import com.zelix.klassmaster.util.ZKMStringUtils;

public class WildcardNameNode extends ScriptValueNode implements QualifiedNameMatcher {
    public WildcardNameNode(int value) {
        super(value);
    }

    @Override
    public final boolean matchesName(String text) {
        return ZKMStringUtils.matchesWildcard(text, this.value);
    }

    @Override
    public final String getSpecText() {
        return this.value;
    }

    public boolean isExactName() {
        return this.value.indexOf("*") == -1;
    }
}
