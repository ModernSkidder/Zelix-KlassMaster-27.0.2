package com.zelix.klassmaster.script.parser.ast;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.script.ScriptEnvironment;
import com.zelix.klassmaster.script.parser.ZKMScriptSimpleNode;

import java.io.IOException;
import java.io.PrintWriter;

public class ASTRemoveMethodCallsIncludeStatement extends ContainedInStatementBase {
    public ASTRemoveMethodCallsIncludeStatement() {
        super(35);
    }

    @Override
    public String getStatementName() {
        return "removeMethodCallsInclude";
    }

    @Override
    public void executeStatement(Object scriptEnvironment, Object integer, Object integer2,
            Object integer3) throws ZKMException, IOException {
        int value = (Integer) integer2;
        int bc = (Integer) integer;
        ScriptEnvironment scriptEnvironment1 = (ScriptEnvironment) scriptEnvironment;
        int value2 = (Integer) integer3;
        scriptEnvironment1.addRemoveMethodCallsIncludeStatement(this);
        this.printMessageSummary(scriptEnvironment1, bc, value, value2, "while executing");
    }

    @Override
    public void printStartMessage(Object scriptEnvironment) {
        PrintWriter printWriter = ((ScriptEnvironment) scriptEnvironment).getLogWriter();
        String message = ZKMScriptSimpleNode.getTimestampPrefix() + " Setting remove method calls inclusions...";
        printWriter.println(message);
        System.out.println(message);
    }
}
