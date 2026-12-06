package com.zelix.klassmaster.script.parser.ast;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.script.ScriptEnvironment;
import com.zelix.klassmaster.script.parser.ZKMScriptSimpleNode;

import java.io.IOException;
import java.io.PrintWriter;

public class ASTMethodParameterChangesIncludeStatement extends ParameterListStatement {
    public ASTMethodParameterChangesIncludeStatement(int value) {
        super(value);
    }

    @Override
    public void printStartMessage(Object scriptEnvironment) {
        PrintWriter printWriter = ((ScriptEnvironment) scriptEnvironment).getLogWriter();
        String message = ZKMScriptSimpleNode.getTimestampPrefix() + " Setting method parameter changes inclusions...";
        printWriter.println(message);
        System.out.println(message);
    }

    @Override
    public String getStatementName() {
        return "methodParameterChangesInclude";
    }

    @Override
    public void executeStatement(Object scriptEnvironment, Object integer, Object integer2,
            Object integer3) throws ZKMException, IOException {
        int value = (Integer) integer;
        int value2 = (Integer) integer2;
        int bc = (Integer) integer3;
        ScriptEnvironment scriptEnvironment1 = (ScriptEnvironment) scriptEnvironment;
        scriptEnvironment1.addParamChangesIncludeStatement(this);
        this.printMessageSummary(scriptEnvironment1, value, value2, bc, "while executing");
    }
}
