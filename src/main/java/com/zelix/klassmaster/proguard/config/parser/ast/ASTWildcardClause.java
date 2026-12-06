package com.zelix.klassmaster.proguard.config.parser.ast;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.proguard.ProGuardNameReceiver;

import java.io.IOException;

public class ASTWildcardClause extends ProGuardValueNode {
    public ASTWildcardClause() {
        super(90);
    }

    @Override
    public void translate(Object context, Object context2) throws ZKMException, IOException {
        ((ProGuardNameReceiver) this.jjtGetParent()).setName(this.getValue());
    }
}
