package com.zelix.klassmaster.script.parser.ast;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.script.ScriptEnvironment;
import com.zelix.klassmaster.script.parser.ZKMScriptSimpleNode;

import java.io.IOException;

public class ZKMScriptASTInput extends ZKMScriptSimpleNode {
    public ZKMScriptASTInput() {
        super(0);
    }

    public int countSaveStatements() {
        int index = 0;
        int count = this.jjtGetNumChildren();

        for (int i = 0; i < count; i++) {
            if ((ScriptStatementNode) ((ASTNTStatement) this.jjtGetChild(i)).jjtGetChild(0) instanceof SaveStatementNode) {
                index++;
            }
        }

        return index;
    }

    public int countLoadStatements() {
        int index = 0;
        int count = this.jjtGetNumChildren();

        for (int i = 0; i < count; i++) {
            if ((ScriptStatementNode) ((ASTNTStatement) this.jjtGetChild(i)).jjtGetChild(0) instanceof ASTLoadStatement) {
                index++;
            }
        }

        return index;
    }

    @Override
    public void execute(Object context, Object scriptEnvironment) throws ZKMException, IOException {
        ScriptEnvironment scriptEnvironment1 = (ScriptEnvironment) scriptEnvironment;
        int count = this.jjtGetNumChildren();

        for (int i = 0; i < count; i++) {
            this.jjtGetChild(i).execute(this, scriptEnvironment1);
        }
    }
}
