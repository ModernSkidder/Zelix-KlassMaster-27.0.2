package com.zelix.klassmaster.proguard.config.parser.ast;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.proguard.config.parser.ProGuardConfigSimpleNode;

import java.io.IOException;
import java.util.ArrayList;

public class ASTAnyMemberWildcard extends ProGuardConfigSimpleNode {
    public ASTAnyMemberWildcard() {
        super(76);
    }

    @Override
    public void translate(Object context, Object context2) throws ZKMException, IOException {
        ASTMemberSpecification production6 = (ASTMemberSpecification) this.jjtGetParent();
        production6.markAsMethod();
        production6.markAsField();
        production6.setName("*");
        ArrayList arrayList = new ArrayList(1);
        arrayList.add("*");
        production6.setArgumentTypes(arrayList);
    }
}
