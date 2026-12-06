package com.zelix.klassmaster.proguard.config.parser.ast;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.proguard.ProGuardConfigTranslator;

import java.io.IOException;

public class ASTInvalidFieldTypeClause extends ProGuardValueNode {
    public ASTInvalidFieldTypeClause() {
        super(86);
    }

    @Override
    public final void translate(Object context, Object proGuardConfigTranslator) throws ZKMException, IOException {
        ((ProGuardConfigTranslator) proGuardConfigTranslator).logWarning("Invalid syntax. Field type '" + this.getValue() + "' appears with '<fields>'. Field type ignored.");
    }
}
