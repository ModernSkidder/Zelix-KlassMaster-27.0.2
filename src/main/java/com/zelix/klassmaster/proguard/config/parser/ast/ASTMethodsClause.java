package com.zelix.klassmaster.proguard.config.parser.ast;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.proguard.config.parser.ProGuardConfigSimpleNode;

import java.io.IOException;
import java.util.ArrayList;

public class ASTMethodsClause extends ProGuardConfigSimpleNode {
    public ASTMethodsClause() {
        super(92);
    }

    @Override
    public void translate(Object context, Object context2) throws ZKMException, IOException {
        ASTMethodSpecification lparenClause = (ASTMethodSpecification) this.jjtGetParent();
        lparenClause.setName("*");
        ArrayList arrayList = new ArrayList(1);
        arrayList.add("*");
        lparenClause.setArgumentTypes(arrayList);
    }
}
