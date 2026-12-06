package com.zelix.klassmaster.changelog.parser.ast;

import com.zelix.klassmaster.changelog.AbstractChangeLog;
import com.zelix.klassmaster.changelog.parser.ChangeLogNode;
import com.zelix.klassmaster.changelog.parser.ChangeLogSimpleNode;
import com.zelix.klassmaster.exceptions.ZKMException;

import java.io.IOException;

public class ASTNewLineNumber extends ChangeLogSimpleNode {
    public ASTNewLineNumber() {
        super(37);
    }

    @Override
    public void interpret(ChangeLogNode changeLogNode, int value, int value2, int bc,
            AbstractChangeLog abstractChangeLog) throws ZKMException, IOException {
        ASTLineNumberChange lineNumberChange = (ASTLineNumberChange) changeLogNode;
        String value3 = ((ChangeLogValueNode) this.jjtGetChild(0)).getValue();
        String text = value3;
        lineNumberChange.addOldLineNumber(text);
    }
}
