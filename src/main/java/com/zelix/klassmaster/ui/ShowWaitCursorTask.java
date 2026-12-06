package com.zelix.klassmaster.ui;

public class ShowWaitCursorTask implements Runnable {
    public final ZKMMainWindow mainWindow;

    public ShowWaitCursorTask(ZKMMainWindow zkmMainWindow) {
        this.mainWindow = zkmMainWindow;
    }

    @Override
    public void run() {
        ZKMMainWindow.applyWaitCursorOn(this.mainWindow);
    }
}
