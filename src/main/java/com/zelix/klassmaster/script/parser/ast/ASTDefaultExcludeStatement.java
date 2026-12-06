package com.zelix.klassmaster.script.parser.ast;

import com.zelix.klassmaster.exceptions.ZKMException;

import java.io.IOException;

public class ASTDefaultExcludeStatement extends ParameterListStatement {
    private static final String STATEMENT_NAME = "default exclude";

    public ASTDefaultExcludeStatement() {
        super(44);
    }

    @Override
    public void executeStatement(Object context, Object context2, Object context3,
            Object context4) throws ZKMException, IOException {}

    @Override
    public void printStartMessage(Object context) {}

    @Override
    public String getStatementName() {
        return STATEMENT_NAME;
    }
}
