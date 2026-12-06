package com.zelix.klassmaster.script.parser.ast;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.script.ScriptEnvironment;
import com.zelix.klassmaster.script.parser.ZKMScriptNode;
import com.zelix.klassmaster.util.ListMultimap;

import java.io.IOException;

public abstract class KeyValueStatementNode extends SummarizingStatementNode {
    static {
        try {
            staticInit();
        } catch (Exception exception) {
            throw new ExceptionInInitializerError(exception);
        }
    }

    public ListMultimap parameterValues = new ListMultimap(11, 3);

    public KeyValueStatementNode(int value) {
        super(value);
    }

    private static void staticInit() {}

    public boolean isParameterAccepted(Object context, Object context2) {
        return true;
    }

    @Override
    public final void execute(Object context, Object scriptEnvironment) throws ZKMException, IOException {
        ScriptEnvironment scriptEnvironment1 = (ScriptEnvironment) scriptEnvironment;
        int count = this.jjtGetNumChildren();
        int messageCount = scriptEnvironment1.getMessageCount();
        int warningCount = scriptEnvironment1.getWarningCount();
        int errorCount = scriptEnvironment1.getErrorCount();

        for (int i = 0; i < count; i++) {
            ZKMScriptNode zkmScriptNode = this.jjtGetChild(i);
            if (zkmScriptNode instanceof DelegatingParameterNode) {
                DelegatingParameterNode delegatingParameterNode = (DelegatingParameterNode) zkmScriptNode;
                delegatingParameterNode.execute(this, scriptEnvironment1);
                String parameterName = delegatingParameterNode.getParameterName();
                if (this.parameterValues.containsKey(parameterName)) {
                    scriptEnvironment1.logWarning(
                            "\""
                                    + parameterName
                                    + "\" appears more than once in \""
                                    + this.getStatementName()
                                    + "\" statement at line "
                                    + this.getStatementLine()
                                    + ".  First occurrence will be used."
                    );
                } else if (this.isParameterAccepted(delegatingParameterNode, scriptEnvironment1)) {
                    int valueCount = delegatingParameterNode.getValueCount();

                    for (int j = 0; j < valueCount; j++) {
                        this.parameterValues.addValue(parameterName, delegatingParameterNode.getValue(j));
                    }
                }
            } else {
                scriptEnvironment1.logFatalError(
                        this.getClass().getName() + " had " + zkmScriptNode.getClass().getName() + " as child " + i + " at line " + this.getStatementLine() + "."
                );
            }
        }

        Integer integer1 = errorCount;
        Integer integer = warningCount;
        this.executeStatement(scriptEnvironment1, messageCount, integer, integer1);
    }
}
