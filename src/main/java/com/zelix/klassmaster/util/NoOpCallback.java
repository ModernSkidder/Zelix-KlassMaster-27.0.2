package com.zelix.klassmaster.util;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.ui.DefaultNoOpCallback;

import java.io.IOException;

public class NoOpCallback implements DialogCallback {
    public static NoOpCallback instance = new DefaultNoOpCallback();

    public static NoOpCallback getInstance() {
        return instance;
    }

    @Override
    public void onDialogResult_v(Object context, Object context2) throws ZKMException, IOException {}

    @Override
    public void onDialogResult(Object context, Object context2, Object context3, Object context4, Object context5,
            Object context6, Object context7, Object context8) throws ZKMException, IOException {}

    @Override
    public void onDialogResult(Object context) throws ZKMException, IOException {}

    @Override
    public void onDialogResult(Object context, Object context2) {}

    @Override
    public void onDialogCancelled() throws ZKMException, IOException {}

    @Override
    public void onDialogResult(Object context, Object context2, Object context3, Object context4, Object context5,
            Object context6) throws ZKMException, IOException {}
}
