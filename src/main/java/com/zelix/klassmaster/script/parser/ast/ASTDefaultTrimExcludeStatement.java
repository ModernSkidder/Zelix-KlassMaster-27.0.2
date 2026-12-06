package com.zelix.klassmaster.script.parser.ast;

import com.zelix.klassmaster.exceptions.ZKMException;

import java.io.IOException;

public class ASTDefaultTrimExcludeStatement extends ParameterListStatement {
    private static final String STATEMENT_NAME = "default trim exclude";

    public ASTDefaultTrimExcludeStatement() {
        super(46);
    }

    @Override
    public void executeStatement(Object context, Object context2, Object context3,
            Object context4) throws ZKMException, IOException {}

    @Override
    public String getStatementName() {
        return STATEMENT_NAME;
    }

    @Override
    public void printStartMessage(Object context) {}
}
