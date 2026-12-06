package com.zelix.klassmaster.script.parser.ast;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.script.ScriptEnvironment;
import com.zelix.klassmaster.script.ScriptStatementInfo;
import com.zelix.klassmaster.script.parser.ZKMScriptSimpleNode;

import java.io.IOException;
import java.util.Enumeration;
import java.util.Vector;

public class ASTGrouping extends ZKMScriptSimpleNode implements ScriptStatementInfo {
    public Vector filterParameters = new Vector();

    public ASTGrouping() {
        super(42);
    }

    @Override
    public void execute(Object zkmScriptNode2, Object scriptEnvironment) throws ZKMException, IOException {
        ScriptEnvironment scriptEnvironment1 = (ScriptEnvironment) scriptEnvironment;
        int count = this.jjtGetNumChildren();

        for (int i = 0; i < count; i++) {
            ASTRenameFilterParameter renameFilterParameter = (ASTRenameFilterParameter) this.jjtGetChild(i);
            renameFilterParameter.execute(this, scriptEnvironment1);
            this.filterParameters.add(renameFilterParameter);
        }
    }

    @Override
    public int getStatementLine() {
        return ((ASTGroupingsStatement) super.parent).getStatementLine();
    }

    @Override
    public String getStatementName() {
        return ((ASTGroupingsStatement) super.parent).getStatementName();
    }

    public Enumeration getFilterParameters() {
        return this.filterParameters.elements();
    }
}
