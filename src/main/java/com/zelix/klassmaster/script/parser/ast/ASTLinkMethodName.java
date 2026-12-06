package com.zelix.klassmaster.script.parser.ast;

import com.zelix.klassmaster.exceptions.ZKMException;

import java.io.IOException;

public class ASTLinkMethodName extends ScriptValueNode {
    public ASTLinkMethodName() {
        super(208);
    }

    @Override
    public void execute(Object astLinkMethodSignature, Object context) throws ZKMException, IOException {
        ((ASTLinkMethodSignature) astLinkMethodSignature).setLinkMethodName(this.getValue());
    }
}
