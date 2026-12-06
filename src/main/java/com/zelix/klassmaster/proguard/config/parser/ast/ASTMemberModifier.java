package com.zelix.klassmaster.proguard.config.parser.ast;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.proguard.NegatableClause;
import com.zelix.klassmaster.proguard.ProGuardConfigTranslator;
import com.zelix.klassmaster.proguard.ProGuardModifierReceiver;
import com.zelix.klassmaster.proguard.config.parser.ProGuardConfigNode;

import java.io.IOException;

public class ASTMemberModifier extends ProGuardValueNode implements NegatableClause {
    public boolean negated;

    public ASTMemberModifier() {
        super(95);
    }

    @Override
    public void translate(Object proGuardConfigNode2, Object proGuardConfigTranslator2) throws ZKMException, IOException {
        ProGuardConfigNode proGuardConfigNode = (ProGuardConfigNode) proGuardConfigNode2;
        ProGuardConfigTranslator proGuardConfigTranslator = (ProGuardConfigTranslator) proGuardConfigTranslator2;
        super.translate(proGuardConfigNode, proGuardConfigTranslator);
        ((ProGuardModifierReceiver) this.jjtGetParent()).addModifier((this.negated ? "!" : "") + this.getValue());
    }

    @Override
    public void setNegated() {
        this.negated = true;
    }
}
