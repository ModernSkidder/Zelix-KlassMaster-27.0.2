package com.zelix.klassmaster.script.parser.ast;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.script.ScriptEnvironment;
import com.zelix.klassmaster.script.parser.ZKMScriptSimpleNode;

import java.io.IOException;

public class ASTTrimUnexcludeStatement extends ParameterListStatement {
    public ASTTrimUnexcludeStatement() {
        super(30);
    }

    @Override
    public void printStartMessage(Object scriptEnvironment) {
        ScriptEnvironment scriptEnvironment1 = (ScriptEnvironment) scriptEnvironment;
        String message = ZKMScriptSimpleNode.getTimestampPrefix() + " Setting trim unexclusions...";
        scriptEnvironment1.getLogWriter().println(message);
        System.out.println(message);
    }

    @Override
    public void executeStatement(Object scriptEnvironment, Object integer, Object integer2,
            Object integer3) throws ZKMException, IOException {
        int value = (Integer) integer;
        int bc = (Integer) integer3;
        ScriptEnvironment scriptEnvironment1 = (ScriptEnvironment) scriptEnvironment;
        int value2 = (Integer) integer2;
        scriptEnvironment1.addTrimUnexcludeStatement(this);
        this.printMessageSummary(scriptEnvironment1, value, value2, bc, "while executing");
    }

    @Override
    public String getStatementName() {
        return "trimUnexclude";
    }
}
