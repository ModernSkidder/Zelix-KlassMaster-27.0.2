package com.zelix.klassmaster.script.parser.ast;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.script.ScriptEnvironment;
import com.zelix.klassmaster.script.parser.ZKMScriptSimpleNode;

import java.io.IOException;
import java.io.PrintWriter;

public class ASTResetClassInitializationOrderStatement extends SummarizingStatementNode {
    public ASTResetClassInitializationOrderStatement() {
        super(85);
    }

    @Override
    public void execute(Object context, Object scriptEnvironment) throws ZKMException, IOException {
        ScriptEnvironment scriptEnvironment1 = (ScriptEnvironment) scriptEnvironment;
        int messageCount = scriptEnvironment1.getMessageCount();
        Integer integer1 = scriptEnvironment1.getErrorCount();
        Integer integer = scriptEnvironment1.getWarningCount();
        this.executeStatement(scriptEnvironment1, messageCount, integer, integer1);
    }

    @Override
    public String getStatementName() {
        return "resetClassInitializationOrder";
    }

    @Override
    public void executeStatement(Object scriptEnvironment, Object context, Object context2,
            Object context3) throws ZKMException, IOException {
        ScriptEnvironment scriptEnvironment1 = (ScriptEnvironment) scriptEnvironment;
        PrintWriter printWriter = scriptEnvironment1.getLogWriter();
        String message = ZKMScriptSimpleNode.getTimestampPrefix() + " Resetting class initialization order...";
        printWriter.println(message);
        System.out.println(message);
        scriptEnvironment1.resetClassInitializationOrder();
    }
}
