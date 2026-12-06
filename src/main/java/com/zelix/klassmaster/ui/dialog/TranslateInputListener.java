package com.zelix.klassmaster.ui.dialog;

import com.zelix.klassmaster.ui.component.AbstractDocumentListener;

public class TranslateInputListener extends AbstractDocumentListener {
    public final ProGuardTranslateDialog translateDialog;

    public TranslateInputListener(ProGuardTranslateDialog proGuardTranslateDialog) {
        this.translateDialog = proGuardTranslateDialog;
    }

    @Override
    public void onDocumentChanged(Object context) {
        if (this.translateDialog.proGuardArea.getText().trim().length() > 0) {
            this.translateDialog.translateBtn.setEnabled(true);
        } else {
            this.translateDialog.translateBtn.setEnabled(false);
        }
    }
}
