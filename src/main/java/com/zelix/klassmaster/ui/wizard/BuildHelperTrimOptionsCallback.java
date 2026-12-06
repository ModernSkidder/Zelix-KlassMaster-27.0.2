package com.zelix.klassmaster.ui.wizard;

import com.zelix.klassmaster.config.TrimOptions;
import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.ui.CallbackAdapter;

import java.io.IOException;

public class BuildHelperTrimOptionsCallback extends CallbackAdapter {
    public final BuildHelperWizard wizard;

    public BuildHelperTrimOptionsCallback(BuildHelperWizard buildHelperWizard) {
        this.wizard = buildHelperWizard;
    }

    @Override
    public void onDialogResult_v(Object trimOptions, Object integer) throws ZKMException, IOException {
        this.onTrimOptionsResult((TrimOptions) trimOptions, (Integer) integer);
    }

    public void onTrimOptionsResult(TrimOptions trimOptions1, Integer integer) throws ZKMException, IOException {
        BuildHelperWizard.accessOnTrimOptionsResult(this.wizard, trimOptions1, integer);
    }

    @Override
    public void onDialogCancelled() throws ZKMException, IOException {
        this.wizard.finishWizard();
    }
}
