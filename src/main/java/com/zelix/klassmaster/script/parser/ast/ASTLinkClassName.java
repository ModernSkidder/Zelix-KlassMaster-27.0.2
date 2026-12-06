package com.zelix.klassmaster.script.parser.ast;

import com.zelix.klassmaster.exceptions.ZKMException;

import java.io.IOException;

public class ASTLinkClassName extends ScriptValueNode {
    public ASTLinkClassName() {
        super(199);
    }

    @Override
    public void execute(Object astRenameFilterParameter, Object context) throws ZKMException, IOException {
        ((ASTRenameFilterParameter) astRenameFilterParameter).setLinkClassName(this.getValue());
    }
}
