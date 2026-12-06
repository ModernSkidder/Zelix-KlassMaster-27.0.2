package com.zelix.klassmaster.proguard.config.parser.ast;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.proguard.ProGuardNameReceiver;
import com.zelix.klassmaster.proguard.config.parser.ProGuardConfigSimpleNode;

import java.io.IOException;

public class ASTFieldsClause extends ProGuardConfigSimpleNode {
    public ASTFieldsClause() {
        super(91);
    }

    @Override
    public void translate(Object context, Object context2) throws ZKMException, IOException {
        ((ProGuardNameReceiver) this.jjtGetParent()).setName("*");
    }
}
