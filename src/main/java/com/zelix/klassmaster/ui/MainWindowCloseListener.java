package com.zelix.klassmaster.ui;

import com.zelix.klassmaster.util.ZKMUtils;

import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public class MainWindowCloseListener extends WindowAdapter {
    public final ZKMMainWindow mainWindow;

    public MainWindowCloseListener(ZKMMainWindow zkmMainWindow) {
        this.mainWindow = zkmMainWindow;
    }

    @Override
    public void windowClosing(WindowEvent windowEvent) {
        try {
            this.mainWindow.closeFrame();
        } catch (Throwable throwable) {
            throw ZKMUtils.<RuntimeException>sneakyThrow(throwable);
        }
    }

    @Override
    public void windowClosed(WindowEvent windowEvent) {
        System.gc();
    }
}
