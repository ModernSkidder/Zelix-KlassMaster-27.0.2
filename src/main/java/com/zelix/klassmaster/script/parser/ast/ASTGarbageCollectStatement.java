package com.zelix.klassmaster.script.parser.ast;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.script.ScriptEnvironment;
import com.zelix.klassmaster.script.parser.ZKMScriptSimpleNode;

import java.io.IOException;
import java.io.PrintWriter;

public class ASTGarbageCollectStatement extends SummarizingStatementNode {
    public int sleepMillis;

    public ASTGarbageCollectStatement() {
        super(80);
    }

    @Override
    public String getStatementName() {
        return "gc";
    }

    @Override
    public void executeStatement(Object scriptEnvironment, Object context, Object context2,
            Object context3) throws ZKMException, IOException {
        ScriptEnvironment scriptEnvironment1 = (ScriptEnvironment) scriptEnvironment;
        PrintWriter printWriter = scriptEnvironment1.getLogWriter();
        String message = ZKMScriptSimpleNode.getTimestampPrefix() + " Garbage collecting...";
        printWriter.println(message);
        System.out.println(message);
        Runtime runtime1 = Runtime.getRuntime();
        int value = (int) (runtime1.totalMemory() - runtime1.freeMemory()) / 1024;
        runtime1.gc();
        if (scriptEnvironment1.isVerbose()) {
            printWriter.println("\tSleeping for " + this.sleepMillis + " milliseconds");
        }

        long bd;
        label21:
        {
            try {
                Thread.sleep(this.sleepMillis);
            } catch (InterruptedException interruptedException) {
                bd = runtime1.totalMemory();
                break label21;
            }

            bd = runtime1.totalMemory();
        }

        int value2 = (int) (bd - runtime1.freeMemory()) / 1024;
        long bc = runtime1.maxMemory();
        if (bc > -1L) {
            printWriter.println("\tMaximum memory is " + bc / 1024L + "K. " + value2 + "K in use. Changed by " + (value2 - value) + "K.");
        } else {
            printWriter.println("\t" + value2 + "K in use. Changed by " + (value2 - value) + "K.");
        }
    }

    @Override
    public void execute(Object context, Object scriptEnvironment) throws ZKMException, IOException {
        ScriptEnvironment scriptEnvironment1 = (ScriptEnvironment) scriptEnvironment;
        int count = this.jjtGetNumChildren();
        int messageCount = scriptEnvironment1.getMessageCount();
        int warningCount = scriptEnvironment1.getWarningCount();
        int errorCount = scriptEnvironment1.getErrorCount();
        if (count == 1) {
            ASTIntegerLiteral integerLiteral = (ASTIntegerLiteral) this.jjtGetChild(0);
            integerLiteral.execute(this, scriptEnvironment1);
            String value = integerLiteral.getValue();

            try {
                this.sleepMillis = Integer.parseInt(value);
            } catch (NumberFormatException numberFormatException) {
                this.sleepMillis = 500;
                if (this.sleepMillis < 0) {
                    this.sleepMillis = 500;
                }
            }
        } else {
            this.sleepMillis = 500;
        }

        Integer integer1 = errorCount;
        Integer integer = warningCount;
        this.executeStatement(scriptEnvironment1, messageCount, integer, integer1);
    }
}
