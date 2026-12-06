package com.zelix.klassmaster.script.parser.ast;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.script.parser.ZKMScriptSimpleNode;

import java.io.IOException;

public class ASTJarQualifier extends ZKMScriptSimpleNode {
    public ASTJarQualifier() {
        super(188);
    }

    @Override
    public void execute(Object astRenameFilterParameter, Object context) throws ZKMException, IOException {
        this.jjtGetNumChildren();
        String value = ((ZKMScriptASTStringLiteral) this.jjtGetChild(0)).getValue();
        ((ASTRenameFilterParameter) astRenameFilterParameter).setArchivePathPattern(value);
    }
}
