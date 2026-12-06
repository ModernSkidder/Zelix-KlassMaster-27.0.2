package com.zelix.klassmaster.ui;

import com.zelix.klassmaster.KlassMaster;
import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.util.NoOpCallback;

import java.awt.*;
import java.io.IOException;

public class StartupDialogCallback extends NoOpCallback {
    public final KlassMaster application;

    public StartupDialogCallback(KlassMaster klassMaster) {
        this.application = klassMaster;
    }

    @Override
    public void onDialogCancelled() throws ZKMException, IOException {
        System.exit(0);
    }

    @Override
    public void onDialogResult(Object frame) throws ZKMException, IOException {
        this.startMainWindow((Frame) frame);
    }

    public void startMainWindow(Frame frame1) throws ZKMException, IOException {
        this.application.showMainWindow((ZKMMainWindow) frame1);
    }
}
