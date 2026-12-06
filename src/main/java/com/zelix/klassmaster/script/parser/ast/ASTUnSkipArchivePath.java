package com.zelix.klassmaster.script.parser.ast;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.script.parser.ZKMScriptNode;

import java.io.IOException;

public class ASTUnSkipArchivePath extends ScriptValueNode {
    public ASTUnSkipArchivePath() {
        super(5);
    }

    @Override
    public void execute(Object context, Object context2) throws ZKMException, IOException {
        if (this.jjtGetNumChildren() == 1) {
            ZKMScriptNode zkmScriptNode = this.jjtGetChild(0);
            if (zkmScriptNode instanceof ZKMScriptASTStringLiteral) {
                ZKMScriptASTStringLiteral zkmScriptASTStringLiteral = (ZKMScriptASTStringLiteral) zkmScriptNode;
                this.value = zkmScriptASTStringLiteral.getValue();
            }
        }
    }
}
