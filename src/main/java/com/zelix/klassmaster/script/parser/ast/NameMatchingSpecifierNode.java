package com.zelix.klassmaster.script.parser.ast;

import com.zelix.klassmaster.obfuscator.exclude.QualifiedNameMatcher;

public abstract class NameMatchingSpecifierNode extends ComplexSpecifierNode implements QualifiedNameMatcher {
    public NameMatchingSpecifierNode(int value) {
        super(value);
    }

    @Override
    public final boolean matchesName(String text) {
        return ((QualifiedNameMatcher) this.jjtGetChild(0)).matchesName(text);
    }
}
