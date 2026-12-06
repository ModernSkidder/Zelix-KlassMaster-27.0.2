package com.zelix.klassmaster.script.parser.ast;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.script.ScriptEnvironment;
import com.zelix.klassmaster.script.parser.ZKMScriptSimpleNode;

import java.io.IOException;
import java.io.PrintWriter;

public class ASTObfuscateFlowUnexcludeStatement extends ParameterListStatement {
    public ASTObfuscateFlowUnexcludeStatement() {
        super(17);
    }

    @Override
    public void executeStatement(Object scriptEnvironment, Object integer, Object integer2,
            Object integer3) throws ZKMException, IOException {
        ScriptEnvironment scriptEnvironment1 = (ScriptEnvironment) scriptEnvironment;
        int value = (Integer) integer2;
        int bc = (Integer) integer;
        int value2 = (Integer) integer3;
        scriptEnvironment1.addObfuscateFlowUnexcludeStatement(this);
        this.printMessageSummary(scriptEnvironment1, bc, value, value2, "while executing");
    }

    @Override
    public void printStartMessage(Object scriptEnvironment) {
        PrintWriter printWriter = ((ScriptEnvironment) scriptEnvironment).getLogWriter();
        String message = ZKMScriptSimpleNode.getTimestampPrefix() + " Setting flow obfuscation unexclusions...";
        printWriter.println(message);
        System.out.println(message);
    }

    @Override
    public String getStatementName() {
        return "obfuscateFlowUnexclude";
    }
}
