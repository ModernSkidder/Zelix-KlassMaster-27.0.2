package com.zelix.klassmaster.ui.dialog;

import com.zelix.klassmaster.util.ZKMUtils;

import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

public class TrimExclusionsKeyListener extends KeyAdapter {
    static {
        try {
            staticInit();
        } catch (Exception exception) {
            throw new ExceptionInInitializerError(exception);
        }
    }

    public final TrimExclusionsDialog trimExclusionsDialog;

    public TrimExclusionsKeyListener(TrimExclusionsDialog trimExclusionsDialog1) {
        this.trimExclusionsDialog = trimExclusionsDialog1;
    }

    private static void staticInit() {}

    @Override
    public void keyPressed(KeyEvent keyEvent) {
        try {
            if (keyEvent.getKeyCode() == 10) {
                if (keyEvent.getSource() == this.trimExclusionsDialog.okBtn) {
                    this.trimExclusionsDialog.acceptParameters();
                } else if (keyEvent.getSource() == this.trimExclusionsDialog.testBtn) {
                    this.trimExclusionsDialog.runTestTrim();
                } else if (keyEvent.getSource() == this.trimExclusionsDialog.cancelBtn) {
                    this.trimExclusionsDialog.cancelDialog();
                } else if (keyEvent.getSource() == this.trimExclusionsDialog.helpBtn) {
                    this.trimExclusionsDialog.showHelp();
                }
            }
        } catch (Throwable throwable) {
            throw ZKMUtils.<RuntimeException>sneakyThrow(throwable);
        }
    }
}
