package com.zelix.klassmaster.log;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.script.ScriptEnvironment;

import java.io.IOException;

public class LogMessageReporter extends MessageReporter {
    public ScriptEnvironment scriptEnvironment;
    public int prefixLength;

    public LogMessageReporter(ScriptEnvironment scriptEnvironment1, int prefixLength) {
        this.scriptEnvironment = scriptEnvironment1;
        this.prefixLength = prefixLength;
        this.setExitOnFatal(!scriptEnvironment1.throwsOnFatalError());
    }

    @Override
    public void reportProblem(Object context, String text) throws ZKMException, IOException {
        this.scriptEnvironment.logWarning(text);
    }

    @Override
    public void reportError(Object context, String text) throws ZKMException, IOException {
        this.scriptEnvironment.logError(text);
    }

    @Override
    public void reportSeriousError(Object context, String text) throws ZKMException, IOException {
        this.scriptEnvironment.logSeriousError_v(text);
    }

    @Override
    public void reportInfo(Object context, String text) {
        this.scriptEnvironment.logMessage(text);
    }

    @Override
    public void reportFatalErrorWithDetail(Object context, String text, String text2) throws ZKMException, IOException {
        String text3 = text + this.getSeparatorFor(text) + text2;
        this.scriptEnvironment.logFatalError(text3);
    }

    @Override
    public void reportFatalError(Object context, String text) throws ZKMException, IOException {
        this.scriptEnvironment.logFatalError(text);
    }

    @Override
    public void reportErrorWithDetail(Object context, String text, String text2) throws ZKMException, IOException {
        String text3 = text + this.getSeparatorFor(text) + text2;
        this.scriptEnvironment.logError(text3);
    }

    @Override
    public void reportWarning(Object context, String text) {
        this.scriptEnvironment.logWarning(text);
    }
}
