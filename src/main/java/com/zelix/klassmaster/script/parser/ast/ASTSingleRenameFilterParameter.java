package com.zelix.klassmaster.script.parser.ast;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.script.ScriptEnvironment;

import java.io.IOException;

public class ASTSingleRenameFilterParameter extends ParameterListStatement {
    private static final String STATEMENT_NAME = "Single exclude parameter";

    public ASTSingleRenameFilterParameter() {
        super(52);
    }

    @Override
    public void executeStatement(Object context, Object context2, Object context3,
            Object context4) throws ZKMException, IOException {}

    @Override
    public String getStatementName() {
        return STATEMENT_NAME;
    }

    public ASTRenameFilterParameter getRenameFilterParameter() {
        return (ASTRenameFilterParameter) this.jjtGetChild(0);
    }

    @Override
    public void printStartMessage(Object context) {}

    @Override
    public void execute(Object context, Object scriptEnvironment) throws ZKMException, IOException {
        ScriptEnvironment scriptEnvironment1 = (ScriptEnvironment) scriptEnvironment;
        this.jjtGetChild(0).execute(this, scriptEnvironment1);
    }
}
