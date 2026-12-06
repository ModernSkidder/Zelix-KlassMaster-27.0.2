package com.zelix.klassmaster.proguard.config.parser.ast;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.proguard.ProGuardConfigTranslator;
import com.zelix.klassmaster.proguard.config.parser.ProGuardConfigSimpleNode;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class ASTArgumentTypeList extends ProGuardConfigSimpleNode {
    public List argumentTypes = new ArrayList();

    public ASTArgumentTypeList() {
        super(83);
    }

    public void addArgumentType(Object context) {
        this.argumentTypes.add(context);
    }

    @Override
    public void translate(Object context, Object proGuardConfigTranslator2) throws ZKMException, IOException {
        ProGuardConfigTranslator proGuardConfigTranslator = (ProGuardConfigTranslator) proGuardConfigTranslator2;

        for (int i = 0; i < this.jjtGetNumChildren(); i++) {
            this.jjtGetChild(i).translate(this, proGuardConfigTranslator);
        }

        ASTMethodSpecification lparenClause = (ASTMethodSpecification) this.jjtGetParent();
        lparenClause.setArgumentTypes(this.argumentTypes);
    }
}
