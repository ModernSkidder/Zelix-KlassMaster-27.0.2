package com.zelix.klassmaster.script.parser.ast;

import com.zelix.klassmaster.exceptions.ZKMException;

import java.io.IOException;

public class ASTNegatedClassModifier extends ScriptValueNode {
    public ASTNegatedClassModifier() {
        super(141);
    }

    @Override
    public void execute(Object astRenameFilterParameter, Object context) throws ZKMException, IOException {
        ((ASTRenameFilterParameter) astRenameFilterParameter).addClassModifier("!" + this.value);
    }
}
