package com.zelix.klassmaster.script.parser.ast;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.script.ScriptEnvironment;

import java.io.IOException;

public class ASTNTStatement extends ScriptStatementNode {
    public SummarizingStatementNode statement;

    public ASTNTStatement() {
        super(1);
    }

    @Override
    public void execute(Object context, Object scriptEnvironment) throws ZKMException, IOException {
        ScriptEnvironment scriptEnvironment1 = (ScriptEnvironment) scriptEnvironment;
        this.statement = (SummarizingStatementNode) this.jjtGetChild(0);
        this.statement.execute(this, scriptEnvironment1);
    }
}
