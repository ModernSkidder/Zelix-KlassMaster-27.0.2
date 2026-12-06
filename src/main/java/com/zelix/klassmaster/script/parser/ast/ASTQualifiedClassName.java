package com.zelix.klassmaster.script.parser.ast;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.obfuscator.exclude.QualifiedNameMatcher;
import com.zelix.klassmaster.script.ScriptEnvironment;
import com.zelix.klassmaster.script.TypeTextHolder;
import com.zelix.klassmaster.script.parser.ZKMScriptNode;
import com.zelix.klassmaster.script.parser.ZKMScriptSimpleNode;

import java.io.IOException;

public class ASTQualifiedClassName extends ZKMScriptSimpleNode {
    public StringBuilder nameBuilder = new StringBuilder();

    public ASTQualifiedClassName() {
        super(217);
    }

    @Override
    public void execute(Object zkmScriptNode2, Object scriptEnvironment) throws ZKMException, IOException {
        ZKMScriptNode zkmScriptNode = (ZKMScriptNode) zkmScriptNode2;
        ScriptEnvironment scriptEnvironment1 = (ScriptEnvironment) scriptEnvironment;
        int count = this.jjtGetNumChildren();

        for (int i = 0; i < count; i++) {
            ZKMScriptNode zkmScriptNode1 = this.jjtGetChild(i);
            zkmScriptNode1.execute(this, scriptEnvironment1);
            QualifiedNameMatcher qualifiedNameMatcher = (QualifiedNameMatcher) zkmScriptNode1;
            this.nameBuilder.append(qualifiedNameMatcher.getSpecText());
        }

        TypeTextHolder typeTextHolder = (TypeTextHolder) zkmScriptNode;
        typeTextHolder.setTypeText(this.getInternalName());
    }

    public String getInternalName() {
        return this.nameBuilder.toString().replace('.', '/');
    }
}
