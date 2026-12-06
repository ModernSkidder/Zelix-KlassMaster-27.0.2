package com.zelix.klassmaster.script.parser.ast;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.script.ScriptEnvironment;
import com.zelix.klassmaster.script.TypeTextHolder;
import com.zelix.klassmaster.script.parser.ZKMScriptNode;
import com.zelix.klassmaster.script.parser.ZKMScriptSimpleNode;

import java.io.IOException;

public class ASTClassInitializationOrder extends ZKMScriptSimpleNode implements TypeTextHolder {
    public String precedingClassName;
    public String followingClassName;

    public ASTClassInitializationOrder() {
        super(84);
    }

    @Override
    public void execute(Object zkmScriptNode2, Object scriptEnvironment) throws ZKMException, IOException {
        ScriptEnvironment scriptEnvironment1 = (ScriptEnvironment) scriptEnvironment;
        ZKMScriptNode zkmScriptNode = (ZKMScriptNode) zkmScriptNode2;
        int count = this.jjtGetNumChildren();

        for (int i = 0; i < count; i++) {
            this.jjtGetChild(i).execute(this, scriptEnvironment1);
        }

        ASTClassInitializationOrderStatement classInitializationOrderStatement = (ASTClassInitializationOrderStatement) zkmScriptNode;
        classInitializationOrderStatement.addInitializationOrder(this.precedingClassName, this.followingClassName);
    }

    @Override
    public void setTypeText(Object context) {
        String text = (String) context;
        if (this.precedingClassName == null) {
            this.precedingClassName = text;
        } else {
            this.followingClassName = text;
        }
    }
}
