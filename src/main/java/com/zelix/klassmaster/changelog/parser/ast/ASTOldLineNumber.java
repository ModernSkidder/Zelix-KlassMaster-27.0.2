package com.zelix.klassmaster.changelog.parser.ast;

import com.zelix.klassmaster.changelog.AbstractChangeLog;
import com.zelix.klassmaster.changelog.parser.ChangeLogNode;
import com.zelix.klassmaster.changelog.parser.ChangeLogSimpleNode;
import com.zelix.klassmaster.exceptions.ZKMException;

import java.io.IOException;

public class ASTOldLineNumber extends ChangeLogSimpleNode {
    public ASTOldLineNumber() {
        super(36);
    }

    @Override
    public void interpret(ChangeLogNode changeLogNode, int value, int value2, int bc,
            AbstractChangeLog abstractChangeLog) throws ZKMException, IOException {
        ((ASTLineNumberChange) changeLogNode).setNewLineNumber(((ChangeLogValueNode) this.jjtGetChild(0)).getValue());
    }
}
