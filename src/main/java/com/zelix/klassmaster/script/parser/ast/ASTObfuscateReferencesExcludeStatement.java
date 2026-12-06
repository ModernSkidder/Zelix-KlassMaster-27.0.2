package com.zelix.klassmaster.script.parser.ast;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.script.ScriptEnvironment;
import com.zelix.klassmaster.script.parser.ZKMScriptSimpleNode;

import java.io.IOException;

public class ASTObfuscateReferencesExcludeStatement extends ContainedInStatementBase {
    public ASTObfuscateReferencesExcludeStatement() {
        super(32);
    }

    @Override
    public void printStartMessage(Object scriptEnvironment) {
        ScriptEnvironment scriptEnvironment1 = (ScriptEnvironment) scriptEnvironment;
        String message = ZKMScriptSimpleNode.getTimestampPrefix() + " Setting obfuscate reference exclusions...";
        scriptEnvironment1.getLogWriter().println(message);
        System.out.println(message);
    }

    @Override
    public String getStatementName() {
        return "obfuscateReferencesExclude";
    }

    @Override
    public void executeStatement(Object scriptEnvironment, Object integer, Object integer2,
            Object integer3) throws ZKMException, IOException {
        int value = (Integer) integer;
        int bc = (Integer) integer2;
        int value2 = (Integer) integer3;
        ScriptEnvironment scriptEnvironment1 = (ScriptEnvironment) scriptEnvironment;
        scriptEnvironment1.addObfuscateReferencesExcludeStatement(this);
        this.printMessageSummary(scriptEnvironment1, value, bc, value2, "while executing");
    }
}
