package com.zelix.klassmaster.proguard.config.parser.ast;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.proguard.ProGuardConfigTranslator;
import com.zelix.klassmaster.proguard.config.parser.ProGuardConfigSimpleNode;

import java.io.IOException;

public class ASTBomClause extends ProGuardConfigSimpleNode {
    public ProGuardConfigOptionBase lastOption;

    public ASTBomClause() {
        super(0);
    }

    @Override
    public void translate(Object context, Object proGuardConfigTranslator2) throws ZKMException, IOException {
        ProGuardConfigTranslator proGuardConfigTranslator = (ProGuardConfigTranslator) proGuardConfigTranslator2;
        int count = this.jjtGetNumChildren();

        for (int i = 0; i < count; i++) {
            ASTProGuardConfigRoot production8 = (ASTProGuardConfigRoot) this.jjtGetChild(i);
            production8.translate(this, proGuardConfigTranslator);
            this.lastOption = (ProGuardConfigOptionBase) production8.jjtGetChild(0);
        }
    }

    public ProGuardConfigOptionBase getLastOption() {
        return this.lastOption;
    }
}
