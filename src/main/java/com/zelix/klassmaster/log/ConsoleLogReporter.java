package com.zelix.klassmaster.log;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.exceptions.ZKMRuntimeException;
import com.zelix.klassmaster.script.ScriptEnvironment;

import java.io.IOException;
import java.io.PrintWriter;

public class ConsoleLogReporter extends MessageReporter {
    public final PrintWriter logWriter;
    public final ScriptEnvironment scriptEnvironment;
    private final int prefixLength;

    public ConsoleLogReporter(PrintWriter printWriter, int prefixLength, ScriptEnvironment scriptEnvironment1) {
        this.logWriter = printWriter;
        this.prefixLength = prefixLength;
        this.setExitOnFatal(false);
        this.scriptEnvironment = scriptEnvironment1;
    }

    @Override
    public void reportFatalError(Object context, String text) throws ZKMException, IOException {
        String text2 = (String) context;
        String message = text2 + this.getSeparatorFor(text2) + text + this.scriptEnvironment.takeMessageSuffix();
        System.err.println();
        System.err.println(message);
        this.logWriter.println(message);
        this.logWriter.close();
        if (this.isExitOnFatal()) {
            System.exit(1);
        } else {
            throw new ZKMRuntimeException(message);
        }
    }

    @Override
    public void reportWarning(Object context, String text) {
        String text2 = (String) context;
        String message = text2 + this.getSeparatorFor(text2) + text + this.scriptEnvironment.takeMessageSuffix();
        System.out.println();
        System.out.println(message);
        this.logWriter.println(message);
    }

    @Override
    public void reportErrorWithDetail(Object context, String text, String text2) throws ZKMException, IOException {
        String text3 = (String) context;
        this.reportFatalErrorWithDetail(text3, text, text2);
    }

    @Override
    public void reportInfo(Object context, String text) {
        String text2 = (String) context;
        String message = text2 + this.getSeparatorFor(text2) + text + this.scriptEnvironment.takeMessageSuffix();
        System.out.println();
        System.out.println(message);
        this.logWriter.println(message);
    }

    @Override
    public void reportError(Object context, String text) throws ZKMException, IOException {
        String text2 = (String) context;
        this.reportFatalError(text2, text);
    }

    @Override
    public void reportFatalErrorWithDetail(Object context, String text, String message) throws ZKMException, IOException {
        String text2 = (String) context;
        String message2 = text2 + this.getSeparatorFor(text2) + text + this.scriptEnvironment.takeMessageSuffix();
        System.err.println();
        System.err.println(message2);
        System.err.println(message);
        this.logWriter.println(message2);
        this.logWriter.println(message);
        this.logWriter.close();
        if (this.isExitOnFatal()) {
            System.exit(1);
        } else {
            throw new ZKMRuntimeException(message2);
        }
    }

    @Override
    public void reportProblem(Object context, String text) throws ZKMException, IOException {
        String text2 = (String) context;
        this.reportFatalError(text2, text);
    }
}
