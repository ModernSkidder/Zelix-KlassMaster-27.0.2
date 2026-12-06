package com.zelix.klassmaster.ui;

import com.zelix.klassmaster.exceptions.ZKMException;

import java.io.IOException;

public class OpenClassesDoneCallback extends CallbackAdapter {
    public final ZKMMainWindow mainWindow;
    public final OperationStatusCallback statusCallback;

    public OpenClassesDoneCallback(ZKMMainWindow zkmMainWindow, OperationStatusCallback operationStatusCallback) {
        this.mainWindow = zkmMainWindow;
        this.statusCallback = operationStatusCallback;
    }

    @Override
    public void onDialogCancelled() throws ZKMException, IOException {
        this.mainWindow.restoreDefaultCursor();
        ZKMMainWindow.getStatusHolder(this.mainWindow).setValue(" ");
        if (this.statusCallback == null) {
            this.mainWindow.setBusy(false);
        }
    }
}
