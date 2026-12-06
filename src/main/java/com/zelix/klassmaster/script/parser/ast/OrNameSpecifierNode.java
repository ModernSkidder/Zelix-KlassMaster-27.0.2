package com.zelix.klassmaster.script.parser.ast;

import com.zelix.klassmaster.obfuscator.exclude.QualifiedNameMatcher;

public abstract class OrNameSpecifierNode extends OrSpecifierNode implements QualifiedNameMatcher {
    public OrNameSpecifierNode(int value) {
        super(value);
    }

    @Override
    public boolean matchesName(String text) {
        boolean flag = false;
        int count = this.children.length;

        for (int i = 0; i < count; i++) {
            if (((QualifiedNameMatcher) this.children[i]).matchesName(text)) {
                flag = true;
                break;
            }
        }

        return super.negated ^ flag;
    }
}
