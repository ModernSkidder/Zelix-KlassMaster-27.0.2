package com.zelix.klassmaster.script.parser.ast;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.script.ScriptEnvironment;
import com.zelix.klassmaster.script.parser.ZKMScriptNode;

import java.io.IOException;
import java.util.List;

public abstract class ContainedInStatementBase extends ParameterListStatement {
    public ContainedInStatementBase(int value) {
        super(value);
    }

    @Override
    public void processParameters(int count, ScriptEnvironment scriptEnvironment1) throws ZKMException, IOException {
        ASTContainedInClause containedInClause = null;

        for (int i = 0; i < count; i++) {
            ZKMScriptNode zkmScriptNode = this.jjtGetChild(i);
            if (zkmScriptNode instanceof ASTContainedInClause) {
                containedInClause = (ASTContainedInClause) zkmScriptNode;
            } else {
                ASTRenameFilterParameter renameFilterParameter = (ASTRenameFilterParameter) zkmScriptNode;
                List list1;
                if (containedInClause != null) {
                    renameFilterParameter.setContainedInClause(containedInClause);
                    containedInClause = null;
                    list1 = super.parameters;
                } else {
                    list1 = super.parameters;
                }

                list1.add(renameFilterParameter);
            }

            zkmScriptNode.execute(this, scriptEnvironment1);
        }
    }
}
