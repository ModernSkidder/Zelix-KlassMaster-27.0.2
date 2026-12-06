package com.zelix.klassmaster.script.parser.ast;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.script.ScriptEnvironment;
import com.zelix.klassmaster.script.parser.ZKMScriptSimpleNode;

import java.io.IOException;
import java.io.PrintWriter;

public class ASTResetMethodParameterObfuscationExclusionsStatement extends SummarizingStatementNode {
    public ASTResetMethodParameterObfuscationExclusionsStatement() {
        super(79);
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
    public void executeStatement(Object scriptEnvironment, Object context, Object context2,
            Object context3) throws ZKMException, IOException {
        ScriptEnvironment scriptEnvironment1 = (ScriptEnvironment) scriptEnvironment;
        PrintWriter printWriter = scriptEnvironment1.getLogWriter();
        String message = ZKMScriptSimpleNode.getTimestampPrefix() + " Resetting method parameter obfuscation exclusions...";
        printWriter.println(message);
        System.out.println(message);
        scriptEnvironment1.resetParamObfuscationExclusions();
    }

    @Override
    public String getStatementName() {
        return "resetMethodParameterObfuscationExclusions";
    }
}
