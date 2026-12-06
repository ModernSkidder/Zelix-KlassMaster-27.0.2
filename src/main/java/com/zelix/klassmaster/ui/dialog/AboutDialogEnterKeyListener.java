package com.zelix.klassmaster.ui.dialog;

import com.zelix.klassmaster.util.ZKMUtils;

import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

public class AboutDialogEnterKeyListener extends KeyAdapter {
    static {
        try {
            staticInit();
        } catch (Exception exception) {
            throw new ExceptionInInitializerError(exception);
        }
    }

    public final AboutDialog aboutDialog;

    public AboutDialogEnterKeyListener(AboutDialog aboutDialog1) {
        this.aboutDialog = aboutDialog1;
    }

    private static void staticInit() {}

    @Override
    public void keyPressed(KeyEvent keyEvent) {
        try {
            if (keyEvent.getKeyCode() == 10) {
                this.aboutDialog.closeDialog();
            }
        } catch (Throwable throwable) {
            throw ZKMUtils.<RuntimeException>sneakyThrow(throwable);
        }
    }
}
