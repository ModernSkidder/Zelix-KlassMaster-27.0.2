package com.zelix.klassmaster.script.parser.ast;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.script.ScriptEnvironment;
import com.zelix.klassmaster.script.parser.ZKMScriptSimpleNode;

import java.io.IOException;
import java.io.PrintWriter;

public class ASTLongEncryptionUnexcludeStatement extends ParameterListStatement {
    public ASTLongEncryptionUnexcludeStatement() {
        super(25);
    }

    @Override
    public void printStartMessage(Object scriptEnvironment) {
        PrintWriter printWriter = ((ScriptEnvironment) scriptEnvironment).getLogWriter();
        String message = ZKMScriptSimpleNode.getTimestampPrefix() + " Setting long constant encryption unexclusions...";
        printWriter.println(message);
        System.out.println(message);
    }

    @Override
    public String getStatementName() {
        return "longEncryptionUnexclude";
    }

    @Override
    public void executeStatement(Object scriptEnvironment, Object integer, Object integer2,
            Object integer3) throws ZKMException, IOException {
        ScriptEnvironment scriptEnvironment1 = (ScriptEnvironment) scriptEnvironment;
        int bc = (Integer) integer3;
        int value = (Integer) integer;
        int value2 = (Integer) integer2;
        scriptEnvironment1.addLongEncryptionUnexcludeStatement(this);
        this.printMessageSummary(scriptEnvironment1, value, value2, bc, "while executing");
    }
}
