package com.zelix.klassmaster.script.parser.ast;

import com.zelix.klassmaster.obfuscator.exclude.AnnotationMatcher;

import java.util.Set;

public abstract class AnnotationConjunctionNode extends AndSpecifierNode implements AnnotationMatcher {
    public AnnotationConjunctionNode() {
        super(177);
    }

    @Override
    public boolean matchesAnyAnnotation(Set set1) {
        int count = this.children.length;

        for (int i = 0; i < count; i++) {
            if (!((AnnotationMatcher) this.children[i]).matchesAnyAnnotation(set1)) {
                return false;
            }
        }

        return true;
    }
}
