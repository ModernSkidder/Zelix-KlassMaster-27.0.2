package com.zelix.klassmaster.script.parser.ast;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.script.ScriptEnvironment;
import com.zelix.klassmaster.script.parser.ZKMScriptNode;

import java.io.IOException;

public class ZKMScriptASTMethodSignature extends MethodSpecifierChildNode {
    public ZKMScriptASTMethodSignature() {
        super(206);
    }

    @Override
    public void execute(Object zkmScriptNode2, Object scriptEnvironment) throws ZKMException, IOException {
        ZKMScriptNode zkmScriptNode = (ZKMScriptNode) zkmScriptNode2;
        ScriptEnvironment scriptEnvironment1 = (ScriptEnvironment) scriptEnvironment;
        int count = this.jjtGetNumChildren();

        for (int i = 0; i < count; i++) {
            this.jjtGetChild(i).execute(this, scriptEnvironment1);
        }

        ASTRenameFilterParameter renameFilterParameter = (ASTRenameFilterParameter) zkmScriptNode;
        renameFilterParameter.setMethodSpecifier(super.methodSpecifier);
        renameFilterParameter.setParameterAnnotations(super.parameterAnnotations);
        renameFilterParameter.setArgsPattern(super.argsPattern);
    }

    public void setPlusSignatureClasses() {
        ((ASTRenameFilterParameter) this.jjtGetParent()).setPlusSignatureClasses();
    }
}
