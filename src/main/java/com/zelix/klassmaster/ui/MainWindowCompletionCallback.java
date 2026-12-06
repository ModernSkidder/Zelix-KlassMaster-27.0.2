package com.zelix.klassmaster.ui;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.util.DialogCallback;

import java.io.IOException;

public class MainWindowCompletionCallback extends CallbackAdapter {
    public final ZKMMainWindow mainWindow;
    public final DialogCallback dialogCallback;

    public MainWindowCompletionCallback(ZKMMainWindow zkmMainWindow, DialogCallback dialogCallback1) {
        this.mainWindow = zkmMainWindow;
        this.dialogCallback = dialogCallback1;
    }

    @Override
    public void onDialogCancelled() throws ZKMException, IOException {
        this.mainWindow.restoreDefaultCursor();
        if (this.dialogCallback == null) {
            this.mainWindow.setBusy(false);
        }
    }
}
