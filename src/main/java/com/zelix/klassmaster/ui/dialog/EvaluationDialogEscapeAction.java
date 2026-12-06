package com.zelix.klassmaster.ui.dialog;

import com.zelix.klassmaster.util.ZKMUtils;

import javax.swing.*;
import java.awt.event.ActionEvent;

public class EvaluationDialogEscapeAction extends AbstractAction {
    public final EvaluationLicenseDialog dialog;

    public EvaluationDialogEscapeAction(EvaluationLicenseDialog evaluationLicenseDialog) {
        this.dialog = evaluationLicenseDialog;
    }

    @Override
    public void actionPerformed(ActionEvent actionEvent) {
        try {
            this.dialog.closeDialog();
            this.dialog.dialogCallback.onDialogCancelled();
        } catch (Throwable throwable) {
            throw ZKMUtils.<RuntimeException>sneakyThrow(throwable);
        }
    }
}
