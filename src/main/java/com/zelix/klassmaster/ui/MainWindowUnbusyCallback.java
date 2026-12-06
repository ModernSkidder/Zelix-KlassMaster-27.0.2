package com.zelix.klassmaster.ui;

import com.zelix.klassmaster.exceptions.ZKMException;

import java.io.IOException;

public class MainWindowUnbusyCallback extends CallbackAdapter {
    public final ZKMMainWindow mainWindow;

    public MainWindowUnbusyCallback(ZKMMainWindow zkmMainWindow) {
        this.mainWindow = zkmMainWindow;
    }

    public void clearBusyState() {
        this.mainWindow.setBusy(false);
    }

    @Override
    public void onDialogResult_v(Object context, Object context2) throws ZKMException, IOException {
        this.clearBusyState();
    }

    @Override
    public void onDialogCancelled() throws ZKMException, IOException {
        this.mainWindow.setBusy(false);
    }
}
