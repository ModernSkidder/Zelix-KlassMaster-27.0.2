package com.zelix.klassmaster.ui.wizard;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.ui.CallbackAdapter;

import java.io.IOException;

public class BuildHelperStepCallback extends CallbackAdapter {
    public final BuildHelperWizard wizard;

    public BuildHelperStepCallback(BuildHelperWizard buildHelperWizard) {
        this.wizard = buildHelperWizard;
    }

    public void onReferenceInclusionsResult(Integer integer) throws ZKMException, IOException {
        this.wizard.onReferenceInclusionsResult(integer);
    }

    @Override
    public void onDialogResult(Object integer) throws ZKMException, IOException {
        this.onReferenceInclusionsResult((Integer) integer);
    }

    @Override
    public void onDialogCancelled() throws ZKMException, IOException {
        this.wizard.finishWizard();
    }
}
