package com.zelix.klassmaster.proguard.config.parser.ast;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.proguard.ProGuardConfigTranslator;
import com.zelix.klassmaster.proguard.config.parser.ProGuardConfigSimpleNode;

import java.io.IOException;

public class ASTProGuardConfigRoot extends ProGuardConfigSimpleNode {
    public ASTProGuardConfigRoot() {
        super(1);
    }

    public ProGuardConfigOptionBase getPreviousOption() {
        return ((ASTBomClause) this.jjtGetParent()).getLastOption();
    }

    @Override
    public void translate(Object context, Object proGuardConfigTranslator2) throws ZKMException, IOException {
        ProGuardConfigTranslator proGuardConfigTranslator = (ProGuardConfigTranslator) proGuardConfigTranslator2;
        ((ProGuardConfigOptionBase) this.jjtGetChild(0)).translate(this, proGuardConfigTranslator);
    }
}
