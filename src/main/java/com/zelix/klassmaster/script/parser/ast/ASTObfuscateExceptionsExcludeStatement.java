package com.zelix.klassmaster.script.parser.ast;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.script.ScriptEnvironment;
import com.zelix.klassmaster.script.parser.ZKMScriptSimpleNode;

import java.io.IOException;
import java.io.PrintWriter;

public class ASTObfuscateExceptionsExcludeStatement extends ParameterListStatement {
    public ASTObfuscateExceptionsExcludeStatement() {
        super(18);
    }

    @Override
    public void executeStatement(Object scriptEnvironment, Object integer, Object integer2,
            Object integer3) throws ZKMException, IOException {
        int value = (Integer) integer3;
        ScriptEnvironment scriptEnvironment1 = (ScriptEnvironment) scriptEnvironment;
        int bc = (Integer) integer;
        int value2 = (Integer) integer2;
        scriptEnvironment1.addObfuscateExceptionsExcludeStatement(this);
        this.printMessageSummary(scriptEnvironment1, bc, value2, value, "while executing");
    }

    @Override
    public void printStartMessage(Object scriptEnvironment) {
        PrintWriter printWriter = ((ScriptEnvironment) scriptEnvironment).getLogWriter();
        String message = ZKMScriptSimpleNode.getTimestampPrefix() + " Setting exception obfuscation exclusions...";
        printWriter.println(message);
        System.out.println(message);
    }

    @Override
    public String getStatementName() {
        return "obfuscateExceptionsExclude";
    }
}
