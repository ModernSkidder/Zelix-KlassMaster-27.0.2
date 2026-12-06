package com.zelix.klassmaster.script.parser.ast;

import com.zelix.klassmaster.exceptions.ZKMException;

import java.io.IOException;

public class ZKMScriptASTType extends ScriptValueNode {
    public ZKMScriptASTType() {
        super(218);
    }

    @Override
    public void execute(Object context, Object context2) throws ZKMException, IOException {
        ((ZKMScriptASTQualifiedType) super.parent).addNamePart(this.getValue());
    }
}
