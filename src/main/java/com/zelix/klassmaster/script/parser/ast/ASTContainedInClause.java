package com.zelix.klassmaster.script.parser.ast;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.script.ScriptEnvironment;
import com.zelix.klassmaster.script.ScriptStatementInfo;
import com.zelix.klassmaster.script.parser.ZKMScriptSimpleNode;

import java.io.IOException;

public class ASTContainedInClause extends ZKMScriptSimpleNode implements ScriptStatementInfo {
    private static final String KEYWORD = "containedIn";
    public ASTRenameFilterParameter filterParameter;

    public ASTContainedInClause() {
        super(148);
    }

    @Override
    public int getStatementLine() {
        return ((ContainedInStatementBase) super.parent).getStatementLine();
    }

    @Override
    public String getStatementName() {
        return ((ContainedInStatementBase) super.parent).getStatementName();
    }

    @Override
    public void execute(Object context, Object scriptEnvironment) throws ZKMException, IOException {
        ScriptEnvironment scriptEnvironment1 = (ScriptEnvironment) scriptEnvironment;
        if (this.jjtGetNumChildren() > 0) {
            this.filterParameter = (ASTRenameFilterParameter) this.jjtGetChild(0);
            this.filterParameter.execute(this, scriptEnvironment1);
        }
    }

    public String toScriptText() {
        int flowControlKey = ZKMScriptSimpleNode.getFlowControlKey();
        StringBuilder stringBuilder = new StringBuilder();
        int count = this.jjtGetNumChildren();
        int value = flowControlKey;
        stringBuilder.append(KEYWORD);
        StringBuilder stringBuilder1 = stringBuilder;
        if (value != 0) {
            stringBuilder.append('{');
            if (count > 0) {
                ASTRenameFilterParameter renameFilterParameter = (ASTRenameFilterParameter) this.jjtGetChild(0);
                stringBuilder.append(renameFilterParameter.toScriptText());
            }

            stringBuilder.append('}');
            stringBuilder1 = stringBuilder;
        }

        return stringBuilder1.toString();
    }

    public ASTRenameFilterParameter getFilterParameter() {
        return this.filterParameter;
    }
}
