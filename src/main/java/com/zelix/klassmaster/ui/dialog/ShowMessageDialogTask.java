package com.zelix.klassmaster.ui.dialog;

import javax.swing.*;

public class ShowMessageDialogTask implements Runnable {
    public final JFrame ownerFrame;
    public final String title;
    public final String message;
    public final String details;

    public ShowMessageDialogTask(JFrame jFrame, String text, String text2, String text3) {
        this.ownerFrame = jFrame;
        this.title = text;
        this.message = text2;
        this.details = text3;
    }

    @Override
    public void run() {
        new CopyableMessageDialog(this.ownerFrame, this.title, this.message, this.details);
    }
}
