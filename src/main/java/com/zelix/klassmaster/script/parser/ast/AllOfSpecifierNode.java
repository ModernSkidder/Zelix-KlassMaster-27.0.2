package com.zelix.klassmaster.script.parser.ast;

import com.zelix.klassmaster.obfuscator.exclude.QualifiedNameMatcher;

public abstract class AllOfSpecifierNode extends AndSpecifierNode implements QualifiedNameMatcher {
    public AllOfSpecifierNode(int value) {
        super(value);
    }

    @Override
    public boolean matchesName(String text) {
        int count = this.children.length;

        for (int i = 0; i < count; i++) {
            if (!((QualifiedNameMatcher) this.children[i]).matchesName(text)) {
                return false;
            }
        }

        return true;
    }
}
