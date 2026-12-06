package com.zelix.klassmaster.ui.dialog;

import com.zelix.klassmaster.util.ZKMUtils;

import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

public class ChangeLogOptionsKeyListener extends KeyAdapter {
    static {
        try {
            staticInit();
        } catch (Exception exception) {
            throw new ExceptionInInitializerError(exception);
        }
    }

    public final ObfuscateOptionsDialogBase dialog;

    public ChangeLogOptionsKeyListener(ObfuscateOptionsDialogBase obfuscateOptionsDialogBase) {
        this.dialog = obfuscateOptionsDialogBase;
    }

    private static void staticInit() {}

    @Override
    public void keyPressed(KeyEvent keyEvent) {
        try {
            if (keyEvent.getKeyCode() == 10) {
                Object source = keyEvent.getSource();
                if (source == this.dialog.changeLogInBrowseBtn) {
                    ObfuscateOptionsDialogBase.accessBrowseInputChangeLog(this.dialog);
                } else if (source == this.dialog.changeLogOutBrowseBtn) {
                    ObfuscateOptionsDialogBase.accessBrowseOutputChangeLog(this.dialog);
                } else if (source == this.dialog.previousBtn) {
                    this.dialog.goPrevious();
                } else if (source == this.dialog.okBtn) {
                    this.dialog.acceptOptions();
                } else if (source == this.dialog.cancelBtn) {
                    this.dialog.cancelOptions();
                } else if (source == this.dialog.helpBtn) {
                    this.dialog.showHelp();
                }
            }
        } catch (Throwable throwable) {
            throw ZKMUtils.<RuntimeException>sneakyThrow(throwable);
        }
    }
}
