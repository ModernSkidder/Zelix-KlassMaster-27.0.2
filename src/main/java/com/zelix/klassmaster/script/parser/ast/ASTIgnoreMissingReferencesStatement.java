package com.zelix.klassmaster.script.parser.ast;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.script.ScriptEnvironment;
import com.zelix.klassmaster.script.parser.ZKMScriptSimpleNode;

import java.io.IOException;

public class ASTIgnoreMissingReferencesStatement extends ParameterListStatement {
    public ASTIgnoreMissingReferencesStatement() {
        super(28);
    }

    @Override
    public String getStatementName() {
        return "ignoreMissingReferences";
    }

    @Override
    public void executeStatement(Object scriptEnvironment, Object integer, Object integer2,
            Object integer3) throws ZKMException, IOException {
        int value = (Integer) integer;
        int value2 = (Integer) integer3;
        int bc = (Integer) integer2;
        ScriptEnvironment scriptEnvironment1 = (ScriptEnvironment) scriptEnvironment;
        scriptEnvironment1.addIgnoreMissingReferencesStatement(this);
        this.printMessageSummary(scriptEnvironment1, value, bc, value2, "while executing");
    }

    @Override
    public void printStartMessage(Object scriptEnvironment) {
        ScriptEnvironment scriptEnvironment1 = (ScriptEnvironment) scriptEnvironment;
        String message = ZKMScriptSimpleNode.getTimestampPrefix() + " Setting references to be ignored...";
        scriptEnvironment1.getLogWriter().println(message);
        System.out.println(message);
    }
}
