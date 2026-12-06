package com.zelix.klassmaster.proguard.config.parser.ast;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.proguard.NegatableClause;
import com.zelix.klassmaster.proguard.config.parser.ProGuardConfigSimpleNode;

import java.io.IOException;

public class ASTBangClause extends ProGuardConfigSimpleNode {
    public ASTBangClause() {
        super(79);
    }

    @Override
    public final void translate(Object context, Object context2) throws ZKMException, IOException {
        ((NegatableClause) this.jjtGetParent()).setNegated();
    }
}
