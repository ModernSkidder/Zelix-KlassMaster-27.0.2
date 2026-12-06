package com.zelix.klassmaster.ui;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.script.ScriptEnvironment;
import com.zelix.klassmaster.ui.dialog.EscapeClosableFrame;

import java.io.IOException;

public class MainWindowErrorReporter extends GuiMessageReporter {
    public final ZKMMainWindow mainWindow;

    public MainWindowErrorReporter(ZKMMainWindow zkmMainWindow, EscapeClosableFrame escapeClosableFrame,
            ScriptEnvironment scriptEnvironment1) {
        super(escapeClosableFrame, scriptEnvironment1);
        this.mainWindow = zkmMainWindow;
    }

    @Override
    public void reportErrorWithDetail(Object context, String text, String message) throws ZKMException, IOException {
        String text2 = (String) context;
        super.reportErrorWithDetail(text2, text, message);
        String message2 = text2 + this.getSeparatorFor(text2) + text;
        ZKMMainWindow.getLogWriter(this.mainWindow).println(message2);
        ZKMMainWindow.getLogWriter(this.mainWindow).println(message);
        ZKMMainWindow.getLogWriter(this.mainWindow).flush();
        this.mainWindow.closeFrame();
    }

    @Override
    public void reportError(Object context, String text) throws ZKMException, IOException {
        String text2 = (String) context;
        super.reportError(text2, text);
        String message = text2 + this.getSeparatorFor(text2) + text;
        ZKMMainWindow.getLogWriter(this.mainWindow).println(message);
        ZKMMainWindow.getLogWriter(this.mainWindow).flush();
        this.mainWindow.closeFrame();
    }
}
