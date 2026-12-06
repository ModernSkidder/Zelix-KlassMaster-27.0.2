package com.zelix.klassmaster.script.parser.ast;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.script.parser.ZKMScriptSimpleNode;

import java.io.IOException;

public class ZKMScriptASTArrayLevel extends ZKMScriptSimpleNode {
    public ZKMScriptASTArrayLevel() {
        super(220);
    }

    @Override
    public void execute(Object zkmScriptASTQualifiedType, Object context) throws ZKMException, IOException {
        ((ZKMScriptASTQualifiedType) zkmScriptASTQualifiedType).incrementArrayDimensions();
    }
}
