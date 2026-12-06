package com.zelix.klassmaster.proguard.config.parser.ast;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.proguard.ProGuardConfigTranslator;
import com.zelix.klassmaster.proguard.config.parser.ProGuardConfigSimpleNode;

import java.io.IOException;

public class ASTArchiveFilterList extends ProGuardConfigSimpleNode {
    public ASTArchiveFilterList() {
        super(72);
    }

    @Override
    public void translate(Object context, Object proGuardConfigTranslator2) throws ZKMException, IOException {
        ProGuardConfigTranslator proGuardConfigTranslator = (ProGuardConfigTranslator) proGuardConfigTranslator2;
        ASTFilterSpecification lparenClause2 = (ASTFilterSpecification) this.jjtGetParent();
        int count = this.jjtGetNumChildren();

        for (int i = 0; i < count; i++) {
            ASTQuote122Clause quote122Clause = (ASTQuote122Clause) this.jjtGetChild(i);
            quote122Clause.translate(this, proGuardConfigTranslator);
            lparenClause2.addArchiveFilter(quote122Clause.getValue());
        }
    }
}
