package com.zelix.klassmaster.ui;

import com.zelix.klassmaster.exceptions.ZKMException;

import java.io.IOException;

public class TaskDoneCallback extends CallbackAdapter {
    public final ZKMMainWindow mainWindow;
    public final OperationStatusCallback statusCallback;

    public TaskDoneCallback(ZKMMainWindow zkmMainWindow, OperationStatusCallback operationStatusCallback) {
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
