package com.zelix.klassmaster.script.parser.ast;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.script.ScriptEnvironment;
import com.zelix.klassmaster.script.ScriptStatementInfo;
import com.zelix.klassmaster.script.parser.ZKMScriptSimpleNode;
import com.zelix.klassmaster.util.ZKMStringUtils;

import java.io.IOException;
import java.io.PrintStream;

public abstract class SummarizingStatementNode extends ScriptStatementNode implements ScriptStatementInfo {
    static {
        try {
            staticInit();
        } catch (Exception exception) {
            throw new ExceptionInInitializerError(exception);
        }
    }

    public int lineNumber;

    public SummarizingStatementNode(int value) {
        super(value);
    }

    private static void staticInit() {}

    public void setLineNumber(int lineNumber) {
        this.lineNumber = lineNumber;
    }

    @Override
    public int getStatementLine() {
        return this.lineNumber;
    }

    @Override
    public SummarizingStatementNode getSummarizingStatement() {
        return this;
    }

    @Override
    public abstract String getStatementName();

    public abstract void executeStatement(Object context, Object context2, Object context3,
            Object context4) throws ZKMException, IOException;

    public final void printMessageSummary(ScriptEnvironment scriptEnvironment1, int value, int value2, int bc,
            String text) {
        StringBuilder stringBuilder = new StringBuilder();
        int bd = scriptEnvironment1.getMessageCount() - value;
        if (bd > 0) {
            if (stringBuilder.length() > 0) {
                stringBuilder.append(" and ");
            }

            stringBuilder.append(bd + (bd > 1 ? " messages" : " message"));
        }

        int be = scriptEnvironment1.getWarningCount() - value2;
        if (be > 0) {
            if (stringBuilder.length() > 0) {
                stringBuilder.append(" and ");
            }

            stringBuilder.append(be + (be > 1 ? " warnings" : " warning"));
        }

        int bf = scriptEnvironment1.getErrorCount() - bc;
        if (bf > 0) {
            if (stringBuilder.length() > 0) {
                stringBuilder.append(" and ");
            }

            stringBuilder.append(bf + (bf > 1 ? " errors" : " error"));
        }

        if (stringBuilder.length() > 0) {
            PrintStream printStream = System.out;
            StringBuilder stringBuilder1 = new StringBuilder();
            int bg = ZKMScriptSimpleNode.getTimestampPrefix().length() + 1;
            Integer integer = 32;
            printStream.println(
                    stringBuilder1.append(ZKMStringUtils.repeatChar(bg, integer))
                            .append(stringBuilder.toString())
                            .append(" detected ")
                            .append(text)
                            .append(" \"")
                            .append(this.getStatementName())
                            .append("\" statement")
                            .toString()
            );
        }
    }
}
