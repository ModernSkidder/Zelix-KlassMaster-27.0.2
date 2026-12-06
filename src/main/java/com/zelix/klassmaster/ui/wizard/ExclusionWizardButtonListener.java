package com.zelix.klassmaster.ui.wizard;

import com.zelix.klassmaster.util.ZKMUtils;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class ExclusionWizardButtonListener implements ActionListener {
    public final ExcludeHelperDialog excludeHelperDialog;

    public ExclusionWizardButtonListener(ExcludeHelperDialog excludeHelperDialog1) {
        this.excludeHelperDialog = excludeHelperDialog1;
    }

    @Override
    public void actionPerformed(ActionEvent actionEvent) {
        try {
            Object source = actionEvent.getSource();
            if (source == this.excludeHelperDialog.previousBtn) {
                this.excludeHelperDialog.goPrevious();
            } else if (source == this.excludeHelperDialog.okBtn) {
                this.excludeHelperDialog.acceptParameters();
            } else if (source == this.excludeHelperDialog.cancelBtn) {
                this.excludeHelperDialog.cancelDialog();
            } else if (source == this.excludeHelperDialog.helpBtn) {
                this.excludeHelperDialog.showHelp();
            }
        } catch (Throwable throwable) {
            throw ZKMUtils.<RuntimeException>sneakyThrow(throwable);
        }
    }
}
