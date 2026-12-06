package com.zelix.klassmaster.script.parser.ast;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.script.ScriptEnvironment;
import com.zelix.klassmaster.script.parser.ZKMScriptSimpleNode;

import java.io.IOException;

public class ASTAccessedByReflectionStatement extends ParameterListStatement {
    public ASTAccessedByReflectionStatement() {
        super(33);
    }

    @Override
    public void executeStatement(Object scriptEnvironment, Object integer, Object integer2,
            Object integer3) throws ZKMException, IOException {
        int bc = (Integer) integer3;
        ScriptEnvironment scriptEnvironment1 = (ScriptEnvironment) scriptEnvironment;
        int value = (Integer) integer2;
        int value2 = (Integer) integer;
        scriptEnvironment1.addAccessedByReflectionStatement(this);
        this.printMessageSummary(scriptEnvironment1, value2, value, bc, "while executing");
    }

    @Override
    public String getStatementName() {
        return "accessedByReflection";
    }

    @Override
    public void printStartMessage(Object scriptEnvironment) {
        ScriptEnvironment scriptEnvironment1 = (ScriptEnvironment) scriptEnvironment;
        String message = ZKMScriptSimpleNode.getTimestampPrefix() + " Creating or adding to 'accessed by Reflection' set...";
        scriptEnvironment1.getLogWriter().println(message);
        System.out.println(message);
    }
}
