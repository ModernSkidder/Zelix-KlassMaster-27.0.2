package com.zelix.klassmaster.ui;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.util.DialogCallback;

import java.io.IOException;

public class OperationStatusCallback implements DialogCallback {
    public String statusMessage;
    public boolean successful = true;

    public boolean isSuccessful() {
        return this.successful;
    }

    public void setStatus(String text) {
        this.successful = false;
        this.statusMessage = text;
    }

    @Override
    public void onDialogResult(Object context, Object context2, Object context3, Object context4, Object context5,
            Object context6) throws ZKMException, IOException {}

    @Override
    public void onDialogResult(Object context, Object context2) {}

    @Override
    public void onDialogResult_v(Object context, Object context2) throws ZKMException, IOException {}

    @Override
    public void onDialogResult(Object context) throws ZKMException, IOException {}

    @Override
    public void onDialogCancelled() throws ZKMException, IOException {}

    public String getStatusMessage() {
        return this.statusMessage;
    }

    @Override
    public void onDialogResult(Object context, Object context2, Object context3, Object context4, Object context5,
            Object context6, Object context7, Object context8) throws ZKMException, IOException {}
}
