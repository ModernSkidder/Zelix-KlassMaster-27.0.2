package com.zelix.klassmaster.ui.dialog;

import com.zelix.klassmaster.util.ZKMUtils;

import javax.swing.*;
import java.awt.event.ActionEvent;

public class EscapeCloseAction extends AbstractAction {
    public final EscapeClosingDialogBase dialog;

    public EscapeCloseAction(EscapeClosingDialogBase escapeClosingDialogBase) {
        this.dialog = escapeClosingDialogBase;
    }

    @Override
    public void actionPerformed(ActionEvent actionEvent) {
        try {
            if (this.dialog.isEnabled()) {
                this.dialog.closeDialog();
            }
        } catch (Throwable throwable) {
            throw ZKMUtils.<RuntimeException>sneakyThrow(throwable);
        }
    }
}
