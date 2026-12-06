package com.zelix.klassmaster.script.parser.ast;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.script.ScriptEnvironment;
import com.zelix.klassmaster.script.parser.ZKMScriptSimpleNode;

import java.io.IOException;
import java.io.PrintWriter;

public class ASTExistingSerializedClassesStatement extends ParameterListStatement {
    public ASTExistingSerializedClassesStatement() {
        super(26);
    }

    @Override
    public String getStatementName() {
        return "existingSerializedClasses";
    }

    @Override
    public void executeStatement(Object scriptEnvironment, Object integer, Object integer2,
            Object integer3) throws ZKMException, IOException {
        ScriptEnvironment scriptEnvironment1 = (ScriptEnvironment) scriptEnvironment;
        int value = (Integer) integer3;
        int bc = (Integer) integer;
        int value2 = (Integer) integer2;
        scriptEnvironment1.addExistingSerializedClassesStatement(this);
        this.printMessageSummary(scriptEnvironment1, bc, value2, value, "while executing");
    }

    @Override
    public void printStartMessage(Object scriptEnvironment) {
        PrintWriter printWriter = ((ScriptEnvironment) scriptEnvironment).getLogWriter();
        String message = ZKMScriptSimpleNode.getTimestampPrefix() + " Setting existing serialized classes...";
        printWriter.println(message);
        System.out.println(message);
    }
}
