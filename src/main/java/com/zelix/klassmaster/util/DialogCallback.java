package com.zelix.klassmaster.util;

import com.zelix.klassmaster.exceptions.ZKMException;

import java.io.IOException;

public interface DialogCallback {
    void onDialogCancelled() throws ZKMException, IOException;

    void onDialogResult(Object context, Object context2, Object context3, Object context4, Object context5,
            Object context6) throws ZKMException, IOException;

    void onDialogResult(Object context) throws ZKMException, IOException;

    void onDialogResult_v(Object context, Object context2) throws ZKMException, IOException;

    void onDialogResult(Object context, Object context2, Object context3, Object context4, Object context5,
            Object context6, Object context7, Object context8) throws ZKMException, IOException;

    void onDialogResult(Object context, Object context2);
}
