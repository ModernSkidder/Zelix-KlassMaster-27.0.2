package com.zelix.klassmaster.proguard.config.parser.ast;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.proguard.ProGuardConfigTranslator;

import java.io.IOException;

public class ASTReturnTypeClause extends ProGuardValueNode {
    public ASTReturnTypeClause() {
        super(87);
    }

    @Override
    public void translate(Object context, Object proGuardConfigTranslator2) throws ZKMException, IOException {
        ProGuardConfigTranslator proGuardConfigTranslator = (ProGuardConfigTranslator) proGuardConfigTranslator2;
        ((ASTMethodSpecification) this.jjtGetParent()).setReturnType(this.getValue());
        if (!this.getValue().equals("***")) {
            proGuardConfigTranslator.logWarning("Method return types other than '***' are not supported in a method specification : '" + this.getValue() + "'");
        }
    }
}
