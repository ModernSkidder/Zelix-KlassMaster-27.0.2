package com.zelix.klassmaster.proguard.config.parser.ast;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.proguard.NamePatternEntry;
import com.zelix.klassmaster.proguard.ProGuardClassNameListOwner;
import com.zelix.klassmaster.proguard.ProGuardConfigTranslator;
import com.zelix.klassmaster.proguard.config.parser.ProGuardConfigSimpleNode;

import java.io.IOException;

public class ASTClassNamePatternList extends ProGuardConfigSimpleNode {
    public ASTClassNamePatternList() {
        super(88);
    }

    @Override
    public void translate(Object context, Object proGuardConfigTranslator2) throws ZKMException, IOException {
        ProGuardConfigTranslator proGuardConfigTranslator = (ProGuardConfigTranslator) proGuardConfigTranslator2;
        int count = this.jjtGetNumChildren();

        for (int i = 0; i < this.jjtGetNumChildren(); i++) {
            this.jjtGetChild(i).translate(this, proGuardConfigTranslator);
        }

        ProGuardClassNameListOwner proGuardClassNameListOwner = (ProGuardClassNameListOwner) this.jjtGetParent();

        for (int i = 0; i < count; i++) {
            ASTClassNamePattern starClause2 = (ASTClassNamePattern) this.jjtGetChild(i);
            String value = starClause2.getValue();
            boolean negated = starClause2.isNegated();
            boolean flag = count > 1;
            boolean flag2 = negated;
            String text = value;
            proGuardClassNameListOwner.addClassNamePattern(new NamePatternEntry(text, flag2, flag));
        }
    }
}
