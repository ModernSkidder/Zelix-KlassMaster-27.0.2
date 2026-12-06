package com.zelix.klassmaster.script.parser.ast;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.script.ScriptEnvironment;

import java.io.IOException;

public class ASTNegatedMemberSpecifierModifier extends ScriptValueNode {
    public ASTNegatedMemberSpecifierModifier() {
        super(145);
    }

    @Override
    public void execute(Object astMemberSpecifier, Object scriptEnvironment) throws ZKMException, IOException {
        ScriptEnvironment scriptEnvironment1 = (ScriptEnvironment) scriptEnvironment;
        ASTMemberModifierHelper memberModifierHelper = (ASTMemberModifierHelper) this.jjtGetChild(0);
        memberModifierHelper.execute(this, scriptEnvironment1);
        String value = memberModifierHelper.getValue();
        ((ASTMemberSpecifier) astMemberSpecifier).addModifier("!" + value);
    }
}
