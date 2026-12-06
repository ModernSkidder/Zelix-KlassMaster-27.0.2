package com.zelix.klassmaster.ui.dialog;

import javax.swing.*;
import java.awt.event.ActionEvent;

public class EscapeDialogCancelAction extends AbstractAction {
    public final EscapeClosableDialog dialog;

    public EscapeDialogCancelAction(EscapeClosableDialog escapeClosableDialog) {
        this.dialog = escapeClosableDialog;
    }

    @Override
    public void actionPerformed(ActionEvent actionEvent) {
        if (this.dialog.isEnabled()) {
            this.dialog.closeDialog();
        }
    }
}
