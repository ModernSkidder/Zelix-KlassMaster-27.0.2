package com.zelix.klassmaster.script.parser.ast;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.script.ScriptEnvironment;
import com.zelix.klassmaster.script.parser.ZKMScriptSimpleNode;

import java.io.IOException;
import java.io.PrintWriter;

public class ASTMethodParameterObfuscationIncludeStatement extends ASTMethodParameterChangesIncludeStatement {
    public ASTMethodParameterObfuscationIncludeStatement() {
        super(39);
    }

    @Override
    public void executeStatement(Object scriptEnvironment, Object integer, Object integer2,
            Object integer3) throws ZKMException, IOException {
        int value = (Integer) integer;
        int value2 = (Integer) integer3;
        int bc = (Integer) integer2;
        ScriptEnvironment scriptEnvironment1 = (ScriptEnvironment) scriptEnvironment;
        scriptEnvironment1.addParamObfuscationIncludeStatement(this);
        this.printMessageSummary(scriptEnvironment1, value, bc, value2, "while executing");
    }

    @Override
    public String getStatementName() {
        return "methodParameterObfuscationInclude";
    }

    @Override
    public void printStartMessage(Object scriptEnvironment) {
        PrintWriter printWriter = ((ScriptEnvironment) scriptEnvironment).getLogWriter();
        String message = ZKMScriptSimpleNode.getTimestampPrefix() + " Setting method parameter obfuscation inclusions...";
        printWriter.println(message);
        System.out.println(message);
    }
}
