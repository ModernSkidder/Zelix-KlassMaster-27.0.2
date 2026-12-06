package com.zelix.klassmaster.script.parser.ast;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.script.ScriptEnvironment;
import com.zelix.klassmaster.script.parser.ZKMScriptSimpleNode;

import java.io.IOException;
import java.io.PrintWriter;

public class ASTObfuscateFlowExcludeStatement extends ParameterListStatement {
    public ASTObfuscateFlowExcludeStatement() {
        super(16);
    }

    @Override
    public void printStartMessage(Object scriptEnvironment) {
        PrintWriter printWriter = ((ScriptEnvironment) scriptEnvironment).getLogWriter();
        String message = ZKMScriptSimpleNode.getTimestampPrefix() + " Setting flow obfuscation exclusions...";
        printWriter.println(message);
        System.out.println(message);
    }

    @Override
    public void executeStatement(Object scriptEnvironment, Object integer, Object integer2,
            Object integer3) throws ZKMException, IOException {
        int value = (Integer) integer2;
        int bc = (Integer) integer3;
        ScriptEnvironment scriptEnvironment1 = (ScriptEnvironment) scriptEnvironment;
        int value2 = (Integer) integer;
        scriptEnvironment1.addObfuscateFlowExcludeStatement(this);
        this.printMessageSummary(scriptEnvironment1, value2, value, bc, "while executing");
    }

    @Override
    public String getStatementName() {
        return "obfuscateFlowExclude";
    }
}
