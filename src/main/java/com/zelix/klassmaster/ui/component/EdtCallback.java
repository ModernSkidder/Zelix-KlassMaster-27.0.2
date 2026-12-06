package com.zelix.klassmaster.ui.component;

import com.zelix.klassmaster.exceptions.ZKMException;

import java.io.IOException;

public interface EdtCallback {
    void handleChangeOnEdt(Object context, Object context2, Object context3,
            Object context4) throws ZKMException, IOException;
}
