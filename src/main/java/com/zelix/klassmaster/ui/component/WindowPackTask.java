package com.zelix.klassmaster.ui.component;

import java.awt.*;

public class WindowPackTask implements Runnable {
    public final Window window;

    public WindowPackTask(Window window1) {
        this.window = window1;
    }

    @Override
    public void run() {
        this.window.pack();
    }
}
