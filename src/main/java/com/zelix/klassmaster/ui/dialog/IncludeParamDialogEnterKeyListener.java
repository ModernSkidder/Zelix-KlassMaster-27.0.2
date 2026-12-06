package com.zelix.klassmaster.ui.dialog;

import com.zelix.klassmaster.util.ZKMUtils;

import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

public class IncludeParamDialogEnterKeyListener extends KeyAdapter {
    static {
        try {
            staticInit();
        } catch (Exception exception) {
            throw new ExceptionInInitializerError(exception);
        }
    }

    public final InclusionParametersDialog inclusionParametersDialog;

    public IncludeParamDialogEnterKeyListener(InclusionParametersDialog inclusionParametersDialog1) {
        this.inclusionParametersDialog = inclusionParametersDialog1;
    }

    private static void staticInit() {}

    @Override
    public void keyPressed(KeyEvent keyEvent) {
        try {
            if (keyEvent.getKeyCode() == 10) {
                if (keyEvent.getSource() == InclusionParametersDialog.accessPreviousButton(this.inclusionParametersDialog)) {
                    this.inclusionParametersDialog.goPrevious();
                } else if (keyEvent.getSource() == this.inclusionParametersDialog.okBtn) {
                    this.inclusionParametersDialog.acceptParameters();
                } else if (keyEvent.getSource() == this.inclusionParametersDialog.cancelBtn) {
                    this.inclusionParametersDialog.cancelDialog();
                } else if (keyEvent.getSource() == this.inclusionParametersDialog.helpBtn) {
                    this.inclusionParametersDialog.showHelp();
                }
            }
        } catch (Throwable throwable) {
            throw ZKMUtils.<RuntimeException>sneakyThrow(throwable);
        }
    }
}
