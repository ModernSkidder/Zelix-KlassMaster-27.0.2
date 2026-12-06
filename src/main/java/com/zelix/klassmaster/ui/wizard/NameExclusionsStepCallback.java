package com.zelix.klassmaster.ui.wizard;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.ui.CallbackAdapter;

import java.io.IOException;

public class NameExclusionsStepCallback extends CallbackAdapter {
    public final BuildHelperWizard wizard;

    public NameExclusionsStepCallback(BuildHelperWizard buildHelperWizard) {
        this.wizard = buildHelperWizard;
    }

    @Override
    public void onDialogCancelled() throws ZKMException, IOException {
        this.wizard.finishWizard();
    }

    public void onNameExclusionsResult(Integer integer) {
        BuildHelperWizard.accessOnNameExclusionsResult(this.wizard, integer);
    }

    @Override
    public void onDialogResult(Object integer) throws ZKMException, IOException {
        this.onNameExclusionsResult((Integer) integer);
    }
}
