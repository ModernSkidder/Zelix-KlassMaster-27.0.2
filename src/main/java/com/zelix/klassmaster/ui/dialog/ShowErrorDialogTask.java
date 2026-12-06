package com.zelix.klassmaster.ui.dialog;

import java.awt.*;

public class ShowErrorDialogTask implements Runnable {
    public final Frame ownerFrame;
    public final String title;
    public final String message;

    public ShowErrorDialogTask(Frame frame1, String text, String text2) {
        this.ownerFrame = frame1;
        this.title = text;
        this.message = text2;
    }

    @Override
    public void run() {
        new MessageBoxDialog(this.ownerFrame, this.title, this.message);
    }
}
