package com.zelix.klassmaster.changelog.parser.ast;

import com.zelix.klassmaster.changelog.AbstractChangeLog;
import com.zelix.klassmaster.changelog.parser.ChangeLogNode;
import com.zelix.klassmaster.exceptions.ZKMException;

import java.io.IOException;

public class ChangeLogASTMethodSignature extends ChangeLogMethodSignatureNode {
    public ChangeLogASTMethodSignature() {
        super(26);
    }

    @Override
    public void interpret(ChangeLogNode changeLogNode, int index, int bd, int be,
            AbstractChangeLog abstractChangeLog) throws ZKMException, IOException {
        int count = this.jjtGetNumChildren();
        int bc = 0;

        while (bc < count) {
            this.jjtGetChild(bc).interpret(this, 30872, 34067, 41973, abstractChangeLog);
            if (index >= 0) {
                bc++;
            }
        }

        ((ChangeLogASTMethodNameChange) changeLogNode).setOldSignature(super.methodName, super.argumentTypes);
    }
}
