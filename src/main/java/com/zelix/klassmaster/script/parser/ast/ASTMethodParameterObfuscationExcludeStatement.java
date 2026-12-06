package com.zelix.klassmaster.script.parser.ast;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.script.ScriptEnvironment;
import com.zelix.klassmaster.script.parser.ZKMScriptSimpleNode;

import java.io.IOException;
import java.io.PrintWriter;

public class ASTMethodParameterObfuscationExcludeStatement extends ASTMethodParameterChangesExcludeStatement {
    public ASTMethodParameterObfuscationExcludeStatement() {
        super(40);
    }

    @Override
    public void printStartMessage(Object scriptEnvironment) {
        PrintWriter printWriter = ((ScriptEnvironment) scriptEnvironment).getLogWriter();
        String message = ZKMScriptSimpleNode.getTimestampPrefix() + " Setting method parameter obfuscation exclusions...";
        printWriter.println(message);
        System.out.println(message);
    }

    @Override
    public void executeStatement(Object scriptEnvironment, Object integer, Object integer2,
            Object integer3) throws ZKMException, IOException {
        int value = (Integer) integer3;
        ScriptEnvironment scriptEnvironment1 = (ScriptEnvironment) scriptEnvironment;
        int bc = (Integer) integer2;
        int value2 = (Integer) integer;
        scriptEnvironment1.addParamObfuscationExcludeStatement(this);
        this.printMessageSummary(scriptEnvironment1, value2, bc, value, "while executing");
    }

    @Override
    public String getStatementName() {
        return "methodParameterObfuscationExclude";
    }
}
