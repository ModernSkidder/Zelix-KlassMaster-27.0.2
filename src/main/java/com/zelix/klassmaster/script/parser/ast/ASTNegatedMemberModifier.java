package com.zelix.klassmaster.script.parser.ast;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.script.ScriptEnvironment;
import com.zelix.klassmaster.script.parser.ZKMScriptSimpleNode;

import java.io.IOException;

public class ASTNegatedMemberModifier extends ZKMScriptSimpleNode {
    public ASTNegatedMemberModifier() {
        super(143);
    }

    @Override
    public void execute(Object astRenameFilterParameter, Object scriptEnvironment) throws ZKMException, IOException {
        ScriptEnvironment scriptEnvironment1 = (ScriptEnvironment) scriptEnvironment;
        ASTMemberModifierHelper memberModifierHelper = (ASTMemberModifierHelper) this.jjtGetChild(0);
        memberModifierHelper.execute(this, scriptEnvironment1);
        String value = memberModifierHelper.getValue();
        ((ASTRenameFilterParameter) astRenameFilterParameter).addMemberModifier("!" + value);
    }
}
