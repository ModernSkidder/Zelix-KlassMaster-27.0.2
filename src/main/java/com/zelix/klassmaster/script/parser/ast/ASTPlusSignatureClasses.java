package com.zelix.klassmaster.script.parser.ast;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.script.parser.ZKMScriptSimpleNode;

import java.io.IOException;

public class ASTPlusSignatureClasses extends ZKMScriptSimpleNode {
    public ASTPlusSignatureClasses() {
        super(156);
    }

    @Override
    public void execute(Object zkmScriptASTMethodSignature, Object context) throws ZKMException, IOException {
        ((ZKMScriptASTMethodSignature) zkmScriptASTMethodSignature).setPlusSignatureClasses();
    }
}
