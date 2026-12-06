package com.zelix.klassmaster.script.parser.ast;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.script.ScriptEnvironment;
import com.zelix.klassmaster.script.parser.ZKMScriptSimpleNode;

import java.io.IOException;
import java.io.PrintWriter;

public class ASTRemoveMethodCallsExcludeStatement extends ContainedInStatementBase {
    public ASTRemoveMethodCallsExcludeStatement() {
        super(36);
    }

    @Override
    public String getStatementName() {
        return "removeMethodCallsExclude";
    }

    @Override
    public void printStartMessage(Object scriptEnvironment) {
        PrintWriter printWriter = ((ScriptEnvironment) scriptEnvironment).getLogWriter();
        String message = ZKMScriptSimpleNode.getTimestampPrefix() + " Setting remove method calls exclusions...";
        printWriter.println(message);
        System.out.println(message);
    }

    @Override
    public void executeStatement(Object scriptEnvironment, Object integer, Object integer2,
            Object integer3) throws ZKMException, IOException {
        ScriptEnvironment scriptEnvironment1 = (ScriptEnvironment) scriptEnvironment;
        int bc = (Integer) integer2;
        int value = (Integer) integer3;
        int value2 = (Integer) integer;
        scriptEnvironment1.addRemoveMethodCallsExcludeStatement(this);
        this.printMessageSummary(scriptEnvironment1, value2, bc, value, "while executing");
    }
}
