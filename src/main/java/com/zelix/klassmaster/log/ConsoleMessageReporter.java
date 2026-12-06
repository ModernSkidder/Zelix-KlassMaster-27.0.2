package com.zelix.klassmaster.log;

import com.zelix.klassmaster.exceptions.ZKMException;

import java.io.IOException;

public class ConsoleMessageReporter extends MessageReporter {
    @Override
    public void reportWarning(Object context, String text) {
        String text2 = (String) context;
        System.out.println();
        System.out.println(text2 + this.getSeparatorFor(text2) + text);
    }

    @Override
    public void reportInfo(Object context, String text) {
        String text2 = (String) context;
        System.out.println();
        System.out.println(text2 + this.getSeparatorFor(text2) + text);
    }

    @Override
    public void reportFatalError(Object context, String text) throws ZKMException, IOException {
        String text2 = (String) context;
        System.err.println();
        System.err.println(text2 + this.getSeparatorFor(text2) + text);
        System.exit(1);
    }

    @Override
    public void reportProblem(Object context, String text) throws ZKMException, IOException {
        String text2 = (String) context;
        this.reportWarning(text2, text);
    }

    @Override
    public void reportError(Object context, String text) throws ZKMException, IOException {
        String text2 = (String) context;
        this.reportFatalError(text2, text);
    }

    @Override
    public void reportErrorWithDetail(Object context, String text, String text2) throws ZKMException, IOException {
        String text3 = (String) context;
        this.reportFatalErrorWithDetail(text3, text, text2);
    }

    @Override
    public void reportFatalErrorWithDetail(Object context, String text, String message) throws ZKMException, IOException {
        String text2 = (String) context;
        System.err.println();
        System.err.println(text2 + this.getSeparatorFor(text2) + text);
        System.err.println(message);
        System.exit(1);
    }
}
