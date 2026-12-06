package com.zelix.klassmaster.proguard.config.parser.ast;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.proguard.NegatableClause;
import com.zelix.klassmaster.proguard.ProGuardConfigTranslator;
import com.zelix.klassmaster.proguard.ProGuardNameReceiver;
import com.zelix.klassmaster.proguard.config.parser.ProGuardConfigNode;

import java.io.IOException;

public class ASTClassNamePattern extends ProGuardValueNode implements NegatableClause {
    public boolean negated;

    public ASTClassNamePattern() {
        super(89);
    }

    public boolean isNegated() {
        return this.negated;
    }

    @Override
    public void setNegated() {
        this.negated = true;
    }

    @Override
    public void translate(Object context, Object proGuardConfigTranslator2) throws ZKMException, IOException {
        ProGuardConfigTranslator proGuardConfigTranslator = (ProGuardConfigTranslator) proGuardConfigTranslator2;

        for (int i = 0; i < this.jjtGetNumChildren(); i++) {
            this.jjtGetChild(i).translate(this, proGuardConfigTranslator);
        }

        ProGuardConfigNode proGuardConfigNode = this.jjtGetParent();
        if (proGuardConfigNode instanceof ProGuardNameReceiver) {
            ((ProGuardNameReceiver) proGuardConfigNode).setName(this.getValue());
        }
    }
}
