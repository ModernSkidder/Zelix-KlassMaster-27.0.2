package com.zelix.klassmaster.script.parser.ast;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.script.ScriptEnvironment;
import com.zelix.klassmaster.script.parser.ZKMScriptSimpleNode;
import com.zelix.klassmaster.util.LinkedSetMultimap;

import java.io.IOException;
import java.io.PrintWriter;

public class ASTClassInitializationOrderStatement extends SummarizingStatementNode {
    public LinkedSetMultimap initializationOrders = new LinkedSetMultimap();

    public ASTClassInitializationOrderStatement() {
        super(83);
    }

    @Override
    public String getStatementName() {
        return "classInitializationOrder";
    }

    public void addInitializationOrder(Object context, Object context2) {
        this.initializationOrders.addValue(context, context2);
    }

    @Override
    public void execute(Object context, Object scriptEnvironment) throws ZKMException, IOException {
        ScriptEnvironment scriptEnvironment1 = (ScriptEnvironment) scriptEnvironment;
        int messageCount = scriptEnvironment1.getMessageCount();
        int warningCount = scriptEnvironment1.getWarningCount();
        int errorCount = scriptEnvironment1.getErrorCount();
        PrintWriter printWriter = scriptEnvironment1.getLogWriter();
        String message = ZKMScriptSimpleNode.getTimestampPrefix() + " Setting class initialization order...";
        printWriter.println(message);
        System.out.println(message);
        int bd = this.jjtGetNumChildren();

        for (int i = 0; i < bd; i++) {
            this.jjtGetChild(i).execute(this, scriptEnvironment1);
        }

        Integer integer1 = errorCount;
        Integer integer = warningCount;
        this.executeStatement(scriptEnvironment1, messageCount, integer, integer1);
    }

    @Override
    public void executeStatement(Object scriptEnvironment, Object integer, Object integer2,
            Object integer3) throws ZKMException, IOException {
        int bc = (Integer) integer3;
        int value = (Integer) integer;
        ScriptEnvironment scriptEnvironment1 = (ScriptEnvironment) scriptEnvironment;
        int value2 = (Integer) integer2;
        scriptEnvironment1.addClassInitializationOrder(this.initializationOrders);
        this.printMessageSummary(scriptEnvironment1, value, value2, bc, "while executing");
    }
}
