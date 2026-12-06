package com.zelix.klassmaster.proguard.config.parser.ast;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.proguard.ProGuardConfigTranslator;
import com.zelix.klassmaster.proguard.config.parser.ProGuardConfigNode;

import java.io.IOException;

public class ASTAllowShrinkingClause extends ProGuardValueNode {
    public ASTAllowShrinkingClause() {
        super(15);
    }

    @Override
    public void translate(Object proGuardConfigNode2, Object proGuardConfigTranslator2) throws ZKMException, IOException {
        ProGuardConfigNode proGuardConfigNode = (ProGuardConfigNode) proGuardConfigNode2;
        ProGuardConfigTranslator proGuardConfigTranslator = (ProGuardConfigTranslator) proGuardConfigTranslator2;
        super.translate(proGuardConfigNode, proGuardConfigTranslator);
        ((ProGuardKeepOptionBase) this.jjtGetParent()).addItem(this.getValue());
    }
}
