package com.zelix.klassmaster.ui.wizard;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.ui.CallbackAdapter;

import java.io.IOException;

public class BuildHelperTrimExcludeCallback extends CallbackAdapter {
    public final BuildHelperWizard wizard;

    public BuildHelperTrimExcludeCallback(BuildHelperWizard buildHelperWizard) {
        this.wizard = buildHelperWizard;
    }

    @Override
    public void onDialogCancelled() throws ZKMException, IOException {
        this.wizard.finishWizard();
    }

    @Override
    public void onDialogResult(Object integer) throws ZKMException, IOException {
        this.onTrimExclusionsResult((Integer) integer);
    }

    public void onTrimExclusionsResult(Integer integer) {
        BuildHelperWizard.accessOnTrimExclusionsResult(this.wizard, integer);
    }
}
