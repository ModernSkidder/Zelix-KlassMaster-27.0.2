package com.zelix.klassmaster.script.parser.ast;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.script.ScriptEnvironment;
import com.zelix.klassmaster.script.parser.ZKMScriptNode;

import java.io.IOException;

public class ASTLinkMethodSignature extends MethodSignatureNodeBase {
    public String linkMethodName;

    public ASTLinkMethodSignature() {
        super(207);
    }

    public void setLinkMethodName(String text) {
        this.linkMethodName = text;
    }

    @Override
    public void execute(Object zkmScriptNode2, Object scriptEnvironment) throws ZKMException, IOException {
        ScriptEnvironment scriptEnvironment1 = (ScriptEnvironment) scriptEnvironment;
        ZKMScriptNode zkmScriptNode = (ZKMScriptNode) zkmScriptNode2;
        int count = this.jjtGetNumChildren();

        for (int i = 0; i < count; i++) {
            this.jjtGetChild(i).execute(this, scriptEnvironment1);
        }

        ASTRenameFilterParameter renameFilterParameter = (ASTRenameFilterParameter) zkmScriptNode;
        renameFilterParameter.setLinkMethodSignature(this.linkMethodName);
        renameFilterParameter.setParameterAnnotations(super.parameterAnnotations);
        renameFilterParameter.setArgsPattern(super.argsPattern);
    }
}
