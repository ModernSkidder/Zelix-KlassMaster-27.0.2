package com.zelix.klassmaster.ui;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.log.MessageReporter;
import com.zelix.klassmaster.script.ScriptEnvironment;
import com.zelix.klassmaster.ui.dialog.CopyableMessageDialog;
import com.zelix.klassmaster.ui.dialog.EscapeClosableFrame;
import com.zelix.klassmaster.ui.dialog.MessageBoxDialog;

import java.io.IOException;
import java.io.PrintStream;
import java.io.PrintWriter;

public class GuiMessageReporter extends MessageReporter {
    public final EscapeClosableFrame ownerFrame;
    public final ScriptEnvironment scriptEnvironment;

    public GuiMessageReporter(EscapeClosableFrame escapeClosableFrame, ScriptEnvironment scriptEnvironment1) {
        this.ownerFrame = escapeClosableFrame;
        this.scriptEnvironment = scriptEnvironment1;
    }

    @Override
    public void reportErrorWithDetail(Object context, String text, String message) throws ZKMException, IOException {
        String text2 = text;
        String text3 = (String) context;
        if (this.scriptEnvironment != null) {
            text2 = text2 + this.scriptEnvironment.takeMessageSuffix();
            PrintWriter printWriter = this.scriptEnvironment.getLogWriter();
            printWriter.println(text3 + " : " + text2);
            printWriter.println(message);
        }

        CopyableMessageDialog.showMessage(this.ownerFrame, text3, text2, message);
    }

    @Override
    public void reportFatalErrorWithDetail(Object context, String text, String message) throws ZKMException, IOException {
        String text2 = (String) context;
        String text3 = text;
        if (this.scriptEnvironment != null) {
            text3 = text3 + this.scriptEnvironment.takeMessageSuffix();
            PrintWriter printWriter = this.scriptEnvironment.getLogWriter();
            printWriter.println(text2 + " : " + text3);
            printWriter.println(message);
        }

        CopyableMessageDialog.showMessage(this.ownerFrame, text2, text3, message);
        System.err.println();
        System.err.println(text2 + " : " + text3);
        this.ownerFrame.closeFrame();
    }

    @Override
    public void reportInfo(Object context, String text) {
        String text2 = (String) context;
        String text3 = text;
        if (this.scriptEnvironment != null) {
            text3 = text3 + this.scriptEnvironment.takeMessageSuffix();
            this.scriptEnvironment.getLogWriter().println(text2 + " : " + text3);
        }

        if (text3.length() <= 90) {
            MessageBoxDialog.showMessage(this.ownerFrame, text2, text3, true);
        } else {
            CopyableMessageDialog.showMessage(this.ownerFrame, text2, text2, text3);
        }
    }

    @Override
    public void reportFatalError(Object context, String text) throws ZKMException, IOException {
        String text2 = (String) context;
        String text3 = text;
        if (this.scriptEnvironment != null) {
            text3 = text3 + this.scriptEnvironment.takeMessageSuffix();
            this.scriptEnvironment.getLogWriter().println(text2 + " : " + text3);
        }

        PrintStream printStream;
        if (text3.length() <= 90) {
            MessageBoxDialog.showMessage(this.ownerFrame, text2, text3, true);
            printStream = System.err;
        } else {
            CopyableMessageDialog.showMessage(this.ownerFrame, text2, text2, text3);
            printStream = System.err;
        }

        printStream.println();
        System.err.println(text2 + " : " + text3);
        this.ownerFrame.closeFrame();
    }

    @Override
    public void reportError(Object context, String text) throws ZKMException, IOException {
        String text2 = text;
        String text3 = (String) context;
        if (this.scriptEnvironment != null) {
            text2 = text2 + this.scriptEnvironment.takeMessageSuffix();
            this.scriptEnvironment.getLogWriter().println(text3 + " : " + text2);
        }

        if (text2.length() <= 90) {
            MessageBoxDialog.showMessage(this.ownerFrame, text3, text2, true);
        } else {
            CopyableMessageDialog.showMessage(this.ownerFrame, text3, text3, text2);
        }
    }

    @Override
    public void reportWarning(Object context, String text) {
        String text2 = text;
        String text3 = (String) context;
        if (this.scriptEnvironment != null) {
            text2 = text2 + this.scriptEnvironment.takeMessageSuffix();
            this.scriptEnvironment.getLogWriter().println(text3 + " : " + text2);
        }

        if (text2.length() <= 90) {
            MessageBoxDialog.showMessage(this.ownerFrame, text3, text2, true);
        } else {
            CopyableMessageDialog.showMessage(this.ownerFrame, text3, text3, text2);
        }
    }

    @Override
    public void reportProblem(Object context, String text) throws ZKMException, IOException {
        String text2 = (String) context;
        this.reportWarning(text2, text);
    }
}
