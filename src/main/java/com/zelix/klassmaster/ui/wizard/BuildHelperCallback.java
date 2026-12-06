package com.zelix.klassmaster.ui.wizard;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.ui.CallbackAdapter;

import java.io.IOException;

public class BuildHelperCallback extends CallbackAdapter {
    public final BuildHelperWizard wizard;

    public BuildHelperCallback(BuildHelperWizard buildHelperWizard) {
        this.wizard = buildHelperWizard;
    }

    public void onScriptDialogResult(Integer integer) {
        BuildHelperWizard.accessOnScriptDialogResult(this.wizard, integer);
    }

    @Override
    public void onDialogCancelled() throws ZKMException, IOException {
        this.wizard.finishWizard();
    }

    @Override
    public void onDialogResult(Object integer) throws ZKMException, IOException {
        this.onScriptDialogResult((Integer) integer);
    }
}
