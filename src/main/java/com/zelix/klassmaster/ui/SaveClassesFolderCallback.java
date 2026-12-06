package com.zelix.klassmaster.ui;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.util.DialogCallback;

import java.io.File;
import java.io.IOException;

public class SaveClassesFolderCallback extends CallbackAdapter {
    public final ZKMMainWindow mainWindow;

    public SaveClassesFolderCallback(ZKMMainWindow zkmMainWindow) {
        this.mainWindow = zkmMainWindow;
    }

    @Override
    public void onDialogResult_v(Object file, Object context) throws ZKMException, IOException {
        this.saveToFolder((File) file);
    }

    public void ignoreResult() {}

    @Override
    public void onDialogCancelled() throws ZKMException, IOException {
        this.mainWindow.setBusy(false);
    }

    public void saveToFolder(File file1) {
        if (file1 != null) {
            this.mainWindow.saveClasses(file1, (DialogCallback) null);
        }
    }

    @Override
    public void onDialogResult(Object context) throws ZKMException, IOException {
        this.ignoreResult();
    }
}
