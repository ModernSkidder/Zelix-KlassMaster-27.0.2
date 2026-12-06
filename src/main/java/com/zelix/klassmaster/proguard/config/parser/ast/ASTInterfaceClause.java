package com.zelix.klassmaster.proguard.config.parser.ast;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.proguard.NegatableClause;
import com.zelix.klassmaster.proguard.ProGuardConfigTranslator;
import com.zelix.klassmaster.proguard.config.parser.ProGuardConfigNode;

import java.io.IOException;

public class ASTInterfaceClause extends ProGuardValueNode implements NegatableClause {
    public boolean negated;

    public ASTInterfaceClause() {
        super(93);
    }

    @Override
    public void setNegated() {
        this.negated = true;
    }

    @Override
    public void translate(Object proGuardConfigNode2, Object proGuardConfigTranslator2) throws ZKMException, IOException {
        ProGuardConfigNode proGuardConfigNode = (ProGuardConfigNode) proGuardConfigNode2;
        ProGuardConfigTranslator proGuardConfigTranslator = (ProGuardConfigTranslator) proGuardConfigTranslator2;
        super.translate(proGuardConfigNode, proGuardConfigTranslator);
        ASTLbraceClause lbraceClause = (ASTLbraceClause) this.jjtGetParent();
        String value = this.getValue();
        if (value.equals("interface") || value.equals("enum")) {
            lbraceClause.addModifier((this.negated ? "!" : "") + value);
        } else if (value.equals("@interface")) {
            lbraceClause.addModifier((this.negated ? "!" : "") + "annotation");
        } else if (this.negated) {
            proGuardConfigTranslator.logWarning("'!" + this.getValue() + "' is not directly supported");
        }
    }
}
