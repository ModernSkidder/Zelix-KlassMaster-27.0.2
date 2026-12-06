package com.zelix.klassmaster.script.parser.ast;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.script.ScriptEnvironment;
import com.zelix.klassmaster.script.parser.ZKMScriptSimpleNode;

import java.io.IOException;

public class ASTAccessedByReflectionExcludeStatement extends ParameterListStatement {
    public ASTAccessedByReflectionExcludeStatement() {
        super(34);
    }

    @Override
    public void executeStatement(Object scriptEnvironment, Object integer, Object integer2,
            Object integer3) throws ZKMException, IOException {
        int value = (Integer) integer2;
        int value2 = (Integer) integer;
        int bc = (Integer) integer3;
        ScriptEnvironment scriptEnvironment1 = (ScriptEnvironment) scriptEnvironment;
        scriptEnvironment1.addAccessedByReflectionExcludeStatement(this);
        this.printMessageSummary(scriptEnvironment1, value2, value, bc, "while executing");
    }

    @Override
    public String getStatementName() {
        return "accessedByReflectionExclude";
    }

    @Override
    public void printStartMessage(Object scriptEnvironment) {
        ScriptEnvironment scriptEnvironment1 = (ScriptEnvironment) scriptEnvironment;
        String message = ZKMScriptSimpleNode.getTimestampPrefix() + " Excluding from 'accessed by Reflection' set...";
        scriptEnvironment1.getLogWriter().println(message);
        System.out.println(message);
    }
}
