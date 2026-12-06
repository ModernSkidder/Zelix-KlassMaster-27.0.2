package com.zelix.klassmaster.script.parser.ast;

import com.zelix.klassmaster.exceptions.ZKMException;

import java.io.IOException;

public class ZKMScriptASTClassModifier extends ScriptValueNode {
    public ZKMScriptASTClassModifier() {
        super(140);
    }

    @Override
    public void execute(Object astRenameFilterParameter, Object context) throws ZKMException, IOException {
        ((ASTRenameFilterParameter) astRenameFilterParameter).addClassModifier(this.value);
    }
}
