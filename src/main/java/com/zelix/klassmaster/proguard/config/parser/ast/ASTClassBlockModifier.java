package com.zelix.klassmaster.proguard.config.parser.ast;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.proguard.NegatableClause;
import com.zelix.klassmaster.proguard.ProGuardModifierReceiver;

import java.io.IOException;

public class ASTClassBlockModifier extends ProGuardValueNode implements NegatableClause {
    public boolean negated;

    public ASTClassBlockModifier() {
        super(94);
    }

    @Override
    public void translate(Object context, Object context2) throws ZKMException, IOException {
        ((ProGuardModifierReceiver) this.jjtGetParent()).addModifier((this.negated ? "!" : "") + this.getValue());
    }

    @Override
    public void setNegated() {
        this.negated = true;
    }
}
