package com.zelix.klassmaster.script.parser.ast;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.script.ScriptEnvironment;
import com.zelix.klassmaster.script.parser.ZKMScriptNode;
import com.zelix.klassmaster.script.parser.ZKMScriptSimpleNode;

import java.io.IOException;

public class ASTParameterComplexAnnotationSpecifier extends ZKMScriptSimpleNode {
    public ASTParameterComplexAnnotationSpecifier() {
        super(174);
    }

    @Override
    public void execute(Object astMethodParameter, Object scriptEnvironment) throws ZKMException, IOException {
        ScriptEnvironment scriptEnvironment1 = (ScriptEnvironment) scriptEnvironment;
        ZKMScriptNode zkmScriptNode = this.jjtGetChild(0);
        zkmScriptNode.execute(this, scriptEnvironment1);
        ((ASTMethodParameter) astMethodParameter).setAnnotationSpecifier((ASTComplexAnnotationSpecifier) zkmScriptNode);
    }
}
