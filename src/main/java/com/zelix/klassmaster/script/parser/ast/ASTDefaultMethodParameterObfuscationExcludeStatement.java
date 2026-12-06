package com.zelix.klassmaster.script.parser.ast;

import com.zelix.klassmaster.exceptions.ZKMException;

import java.io.IOException;

public class ASTDefaultMethodParameterObfuscationExcludeStatement extends ParameterListStatement {
    private static final String STATEMENT_NAME = "default method parameter obfuscation exclude";

    public ASTDefaultMethodParameterObfuscationExcludeStatement() {
        super(50);
    }

    @Override
    public void printStartMessage(Object context) {}

    @Override
    public String getStatementName() {
        return STATEMENT_NAME;
    }

    @Override
    public void executeStatement(Object context, Object context2, Object context3,
            Object context4) throws ZKMException, IOException {}
}
