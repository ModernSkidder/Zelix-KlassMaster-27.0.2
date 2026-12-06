package com.zelix.klassmaster.script.parser.ast;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.script.ScriptEnvironment;
import com.zelix.klassmaster.script.parser.ZKMScriptSimpleNode;

import java.io.IOException;
import java.io.PrintWriter;

public class ASTIntegerEncryptionUnexcludeStatement extends ParameterListStatement {
    public ASTIntegerEncryptionUnexcludeStatement() {
        super(23);
    }

    @Override
    public String getStatementName() {
        return "integerEncryptionUnexclude";
    }

    @Override
    public void executeStatement(Object scriptEnvironment, Object integer, Object integer2,
            Object integer3) throws ZKMException, IOException {
        int value = (Integer) integer;
        int bc = (Integer) integer3;
        int value2 = (Integer) integer2;
        ScriptEnvironment scriptEnvironment1 = (ScriptEnvironment) scriptEnvironment;
        scriptEnvironment1.addIntegerEncryptionUnexcludeStatement(this);
        this.printMessageSummary(scriptEnvironment1, value, value2, bc, "while executing");
    }

    @Override
    public void printStartMessage(Object scriptEnvironment) {
        PrintWriter printWriter = ((ScriptEnvironment) scriptEnvironment).getLogWriter();
        String message = ZKMScriptSimpleNode.getTimestampPrefix() + " Setting integer constant encryption unexclusions...";
        printWriter.println(message);
        System.out.println(message);
    }
}
