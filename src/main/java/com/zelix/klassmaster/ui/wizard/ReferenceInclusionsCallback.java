package com.zelix.klassmaster.ui.wizard;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.ui.CallbackAdapter;

import java.io.IOException;

public class ReferenceInclusionsCallback extends CallbackAdapter {
    public final ObfuscateWizardFlow wizardFlow;

    public ReferenceInclusionsCallback(ObfuscateWizardFlow obfuscateWizardFlow) {
        this.wizardFlow = obfuscateWizardFlow;
    }

    public void onReferenceInclusionsResult(Integer integer) throws ZKMException, IOException {
        ObfuscateWizardFlow.accessOnReferenceInclusionsResult(this.wizardFlow, integer);
    }

    @Override
    public void onDialogCancelled() throws ZKMException, IOException {
        this.wizardFlow.restoreMainWindow();
    }

    @Override
    public void onDialogResult(Object integer) throws ZKMException, IOException {
        this.onReferenceInclusionsResult((Integer) integer);
    }
}
