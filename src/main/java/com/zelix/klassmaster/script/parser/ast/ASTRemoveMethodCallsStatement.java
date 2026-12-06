package com.zelix.klassmaster.script.parser.ast;

import com.zelix.klassmaster.classfile.hierarchy.ClassRepository;
import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.exceptions.ZKMProcessingException;
import com.zelix.klassmaster.log.LogMessageReporter;
import com.zelix.klassmaster.script.ScriptEnvironment;
import com.zelix.klassmaster.script.parser.ZKMScriptSimpleNode;
import com.zelix.klassmaster.util.NoOpCallback;

import java.io.IOException;
import java.io.PrintWriter;

public class ASTRemoveMethodCallsStatement extends SummarizingStatementNode {
    public ASTRemoveMethodCallsStatement() {
        super(54);
    }

    @Override
    public void executeStatement(Object scriptEnvironment, Object integer, Object integer2,
            Object integer3) throws ZKMException, IOException {
        int value = (Integer) integer2;
        int value2 = (Integer) integer;
        ScriptEnvironment scriptEnvironment1 = (ScriptEnvironment) scriptEnvironment;
        int bc = (Integer) integer3;
        ClassRepository classRepository1 = scriptEnvironment1.getClassRepository();
        if (!classRepository1.isOpened()) {
            scriptEnvironment1.logFatalError(
                    "Attempt to use \"" + this.getStatementName() + "\" statement at line " + this.getStatementLine() + " before opening classes"
            );
        } else if (classRepository1.hasNoClassesOpened()) {
            scriptEnvironment1.logFatalError(
                    "Attempt to use \"" + this.getStatementName() + "\" statement at line " + this.getStatementLine() + " with no classes opened"
            );
        } else if (!classRepository1.isOpenedWithoutErrors()) {
            scriptEnvironment1.logFatalError(
                    "Attempt to use \""
                            + this.getStatementName()
                            + "\" statement at line "
                            + this.getStatementLine()
                            + " with unusable classes : "
                            + classRepository1.getOpenErrorMessage()
            );
        } else if (!classRepository1.hasProgramClasses()) {
            scriptEnvironment1.logMessage(
                    "Only module-info.class classes opened. Statement \""
                            + this.getStatementName()
                            + "\" statement at line "
                            + this.getStatementLine()
                            + " will have no effect."
            );
            return;
        }

        PrintWriter printWriter = scriptEnvironment1.getLogWriter();
        String message = ZKMScriptSimpleNode.getTimestampPrefix() + " Removing method calls...";
        printWriter.println(message);
        System.out.println(message);
        new LogMessageReporter(scriptEnvironment1, ZKMScriptSimpleNode.getTimestampPrefix().length());
        NoOpCallback.getInstance();

        ASTRemoveMethodCallsStatement removeMethodCallsStatement1;
        ScriptEnvironment scriptEnvironment2;
        int bd;
        int be;
        int bf;
        String text;
        label28:
        {
            try {
                classRepository1.removeMethodCalls(
                        scriptEnvironment1.getRemoveMethodCallsIncludeStatements(), scriptEnvironment1.getRemoveMethodCallsExcludeStatements(), scriptEnvironment1
                );
            } catch (ZKMProcessingException zkmProcessingException) {
                scriptEnvironment1.logFatalError(zkmProcessingException.getMessage());
                removeMethodCallsStatement1 = this;
                scriptEnvironment2 = scriptEnvironment1;
                bd = value2;
                be = value;
                bf = bc;
                text = "while executing";
                break label28;
            }

            removeMethodCallsStatement1 = this;
            scriptEnvironment2 = scriptEnvironment1;
            bd = value2;
            be = value;
            bf = bc;
            text = "while executing";
        }

        removeMethodCallsStatement1.printMessageSummary(scriptEnvironment2, bd, be, bf, text);
    }

    @Override
    public String getStatementName() {
        return "removeMethodCalls";
    }

    @Override
    public void execute(Object context, Object scriptEnvironment) throws ZKMException, IOException {
        ScriptEnvironment scriptEnvironment1 = (ScriptEnvironment) scriptEnvironment;
        int messageCount = scriptEnvironment1.getMessageCount();
        int warningCount = scriptEnvironment1.getWarningCount();
        int errorCount = scriptEnvironment1.getErrorCount();
        Integer integer1 = errorCount;
        Integer integer = warningCount;
        this.executeStatement(scriptEnvironment1, messageCount, integer, integer1);
    }
}
