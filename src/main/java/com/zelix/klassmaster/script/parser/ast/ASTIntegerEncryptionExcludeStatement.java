package com.zelix.klassmaster.script.parser.ast;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.script.ScriptEnvironment;
import com.zelix.klassmaster.script.parser.ZKMScriptSimpleNode;

import java.io.IOException;
import java.io.PrintWriter;

public class ASTIntegerEncryptionExcludeStatement extends ParameterListStatement {
    public ASTIntegerEncryptionExcludeStatement() {
        super(22);
    }

    @Override
    public void printStartMessage(Object scriptEnvironment) {
        PrintWriter printWriter = ((ScriptEnvironment) scriptEnvironment).getLogWriter();
        String message = ZKMScriptSimpleNode.getTimestampPrefix() + " Setting integer constant encryption exclusions...";
        printWriter.println(message);
        System.out.println(message);
    }

    @Override
    public String getStatementName() {
        return "integerEncryptionExclude";
    }

    @Override
    public void executeStatement(Object scriptEnvironment, Object integer, Object integer2,
            Object integer3) throws ZKMException, IOException {
        int value = (Integer) integer2;
        int value2 = (Integer) integer;
        int bc = (Integer) integer3;
        ScriptEnvironment scriptEnvironment1 = (ScriptEnvironment) scriptEnvironment;
        scriptEnvironment1.addIntegerEncryptionExcludeStatement(this);
        this.printMessageSummary(scriptEnvironment1, value2, value, bc, "while executing");
    }
}
