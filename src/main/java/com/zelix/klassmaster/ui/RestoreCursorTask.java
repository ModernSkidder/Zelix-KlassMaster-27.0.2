package com.zelix.klassmaster.ui;

public class RestoreCursorTask implements Runnable {
    public final ZKMMainWindow mainWindow;

    public RestoreCursorTask(ZKMMainWindow zkmMainWindow) {
        this.mainWindow = zkmMainWindow;
    }

    @Override
    public void run() {
        this.mainWindow.applyDefaultCursor();
    }
}
