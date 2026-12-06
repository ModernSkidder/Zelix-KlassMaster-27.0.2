package com.zelix.klassmaster.ui.dialog;

import com.zelix.klassmaster.util.ZKMUtils;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class InclusionParamsButtonListener implements ActionListener {
    public final InclusionParametersDialog inclusionParametersDialog;

    public InclusionParamsButtonListener(InclusionParametersDialog inclusionParametersDialog1) {
        this.inclusionParametersDialog = inclusionParametersDialog1;
    }

    @Override
    public void actionPerformed(ActionEvent actionEvent) {
        try {
            Object source = actionEvent.getSource();
            if (source == InclusionParametersDialog.accessPreviousButton(this.inclusionParametersDialog)) {
                this.inclusionParametersDialog.goPrevious();
            } else if (source == this.inclusionParametersDialog.okBtn) {
                this.inclusionParametersDialog.acceptParameters();
            } else if (source == this.inclusionParametersDialog.cancelBtn) {
                this.inclusionParametersDialog.cancelDialog();
            } else if (source == this.inclusionParametersDialog.helpBtn) {
                this.inclusionParametersDialog.showHelp();
            }
        } catch (Throwable throwable) {
            throw ZKMUtils.<RuntimeException>sneakyThrow(throwable);
        }
    }
}
