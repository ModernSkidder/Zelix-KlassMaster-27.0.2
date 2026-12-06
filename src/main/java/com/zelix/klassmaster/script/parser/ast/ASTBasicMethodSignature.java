package com.zelix.klassmaster.script.parser.ast;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.script.ScriptEnvironment;
import com.zelix.klassmaster.script.parser.ZKMScriptNode;

import java.io.IOException;

public class ASTBasicMethodSignature extends MethodSpecifierChildNode {
    public ASTBasicMethodSignature() {
        super(205);
    }

    @Override
    public void execute(Object zkmScriptNode2, Object scriptEnvironment) throws ZKMException, IOException {
        ScriptEnvironment scriptEnvironment1 = (ScriptEnvironment) scriptEnvironment;
        ZKMScriptNode zkmScriptNode = (ZKMScriptNode) zkmScriptNode2;
        int count = this.jjtGetNumChildren();

        for (int i = 0; i < count; i++) {
            this.jjtGetChild(i).execute(this, scriptEnvironment1);
        }

        ASTMemberSpecifier memberSpecifier = (ASTMemberSpecifier) zkmScriptNode;
        memberSpecifier.setMethodSpecifier(super.methodSpecifier);
        memberSpecifier.setParameterAnnotations(super.parameterAnnotations);
        memberSpecifier.setMethodArgsPattern(super.argsPattern);
    }
}
