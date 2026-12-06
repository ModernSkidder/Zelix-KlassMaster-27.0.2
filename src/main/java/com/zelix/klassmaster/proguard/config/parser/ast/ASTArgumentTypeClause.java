package com.zelix.klassmaster.proguard.config.parser.ast;

import com.zelix.klassmaster.exceptions.ZKMException;

import java.io.IOException;

public class ASTArgumentTypeClause extends ProGuardValueNode {
    public ASTArgumentTypeClause() {
        super(84);
    }

    @Override
    public void translate(Object context, Object context2) throws ZKMException, IOException {
        ((ASTArgumentTypeList) this.jjtGetParent()).addArgumentType(this.getValue());
    }
}
