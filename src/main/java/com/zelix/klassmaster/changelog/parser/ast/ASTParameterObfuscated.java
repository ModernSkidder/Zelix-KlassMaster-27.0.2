package com.zelix.klassmaster.changelog.parser.ast;

import com.zelix.klassmaster.changelog.AbstractChangeLog;
import com.zelix.klassmaster.changelog.parser.ChangeLogNode;
import com.zelix.klassmaster.changelog.parser.ChangeLogSimpleNode;
import com.zelix.klassmaster.exceptions.ZKMException;

import java.io.IOException;

public class ASTParameterObfuscated extends ChangeLogSimpleNode {
    public ASTParameterObfuscated() {
        super(32);
    }

    @Override
    public void interpret(ChangeLogNode changeLogNode, int bd, int be, int index,
            AbstractChangeLog abstractChangeLog) throws ZKMException, IOException {
        int count = this.jjtGetNumChildren();

        for (int i = 0; i < count; i++) {
            ChangeLogNode changeLogNode1 = this;
            if (index >= 0) {
                changeLogNode1 = this.jjtGetChild(i);
            }

            changeLogNode1.interpret(this, 30872, 34067, 41973, abstractChangeLog);
        }

        ASTNewMethodSignature newMethodSignature = (ASTNewMethodSignature) changeLogNode;
        newMethodSignature.setParametersObfuscated();
    }
}
