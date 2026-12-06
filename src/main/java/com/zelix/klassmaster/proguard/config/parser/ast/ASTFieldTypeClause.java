package com.zelix.klassmaster.proguard.config.parser.ast;

import com.zelix.klassmaster.exceptions.ZKMException;

import java.io.IOException;

public class ASTFieldTypeClause extends ProGuardValueNode {
    public ASTFieldTypeClause() {
        super(85);
    }

    @Override
    public void translate(Object context, Object context2) throws ZKMException, IOException {
        ((ASTFieldSpecification) this.jjtGetParent()).setFieldType(this.getValue());
    }
}
