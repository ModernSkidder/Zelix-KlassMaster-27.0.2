package com.zelix.klassmaster.log;

import com.zelix.klassmaster.exceptions.ZKMException;

import java.io.IOException;

public abstract class MessageReporter {
    private static final String SEPARATOR = " : ";
    public boolean exitOnFatal = true;

    public abstract void reportErrorWithDetail(Object context, String text,
            String text2) throws ZKMException, IOException;

    public abstract void reportFatalError(Object context, String text) throws ZKMException, IOException;

    public abstract void reportInfo(Object context, String text);

    public abstract void reportWarning(Object context, String text);

    public abstract void reportError(Object context, String text) throws ZKMException, IOException;

    public abstract void reportFatalErrorWithDetail(Object context, String text,
            String text2) throws ZKMException, IOException;

    public boolean isExitOnFatal() {
        return this.exitOnFatal;
    }

    public void setExitOnFatal(boolean exitOnFatal) {
        this.exitOnFatal = exitOnFatal;
    }

    public abstract void reportProblem(Object context, String text) throws ZKMException, IOException;

    public void reportSeriousError(Object context, String text) throws ZKMException, IOException {
        String text2 = (String) context;
        this.reportError(text2, text);
    }

    public final String getSeparatorFor(String text) {
        return text != null && text.trim().endsWith(":") ? " " : SEPARATOR;
    }
}
