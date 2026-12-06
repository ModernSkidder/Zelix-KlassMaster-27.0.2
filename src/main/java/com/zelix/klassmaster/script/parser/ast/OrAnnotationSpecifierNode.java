package com.zelix.klassmaster.script.parser.ast;

import com.zelix.klassmaster.obfuscator.exclude.AnnotationMatcher;

import java.util.Set;

public abstract class OrAnnotationSpecifierNode extends OrSpecifierNode implements AnnotationMatcher {
    public OrAnnotationSpecifierNode() {
        super(176);
    }

    @Override
    public boolean matchesAnyAnnotation(Set set1) {
        boolean flag = false;
        int count = this.children.length;

        for (int i = 0; i < count; i++) {
            if (((AnnotationMatcher) this.children[i]).matchesAnyAnnotation(set1)) {
                flag = true;
                break;
            }
        }

        return super.negated ^ flag;
    }
}
