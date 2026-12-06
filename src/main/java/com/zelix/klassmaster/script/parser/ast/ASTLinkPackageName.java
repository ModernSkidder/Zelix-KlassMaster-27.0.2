package com.zelix.klassmaster.script.parser.ast;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.script.parser.ZKMScriptSimpleNode;

import java.io.IOException;

public class ASTLinkPackageName extends ZKMScriptSimpleNode {
    public ASTLinkPackageName() {
        super(193);
    }

    @Override
    public void execute(Object astRenameFilterParameter, Object context) throws ZKMException, IOException {
        ASTRenameFilterParameter renameFilterParameter = (ASTRenameFilterParameter) astRenameFilterParameter;
        int count = this.jjtGetNumChildren();
        StringBuffer stringBuffer = new StringBuffer();

        for (int i = 0; i < count; i++) {
            stringBuffer.append(((ScriptValueNode) this.jjtGetChild(i)).getValue());
            if (i < count - 1) {
                stringBuffer.append("/");
            }
        }

        renameFilterParameter.addLinkPackageName(stringBuffer.toString());
    }
}
