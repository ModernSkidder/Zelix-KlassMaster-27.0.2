package com.zelix.klassmaster.script.parser.ast;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.script.ScriptEnvironment;
import com.zelix.klassmaster.script.parser.ZKMScriptSimpleNode;

import java.io.IOException;
import java.io.PrintWriter;

public class ASTLongEncryptionExcludeStatement extends ParameterListStatement {
    public ASTLongEncryptionExcludeStatement() {
        super(24);
    }

    @Override
    public String getStatementName() {
        return "longEncryptionExclude";
    }

    @Override
    public void printStartMessage(Object scriptEnvironment) {
        PrintWriter printWriter = ((ScriptEnvironment) scriptEnvironment).getLogWriter();
        String message = ZKMScriptSimpleNode.getTimestampPrefix() + " Setting long constant encryption exclusions...";
        printWriter.println(message);
        System.out.println(message);
    }

    @Override
    public void executeStatement(Object scriptEnvironment, Object integer, Object integer2,
            Object integer3) throws ZKMException, IOException {
        ScriptEnvironment scriptEnvironment1 = (ScriptEnvironment) scriptEnvironment;
        int bc = (Integer) integer3;
        int value = (Integer) integer2;
        int value2 = (Integer) integer;
        scriptEnvironment1.addLongEncryptionExcludeStatement(this);
        this.printMessageSummary(scriptEnvironment1, value2, value, bc, "while executing");
    }
}
