package com.zelix.klassmaster.ui.wizard;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.ui.CallbackAdapter;

import java.io.IOException;

public class ScriptHelperRefIncludeCallback extends CallbackAdapter {
    public final ScriptHelperWizard wizard;

    public ScriptHelperRefIncludeCallback(ScriptHelperWizard scriptHelperWizard) {
        this.wizard = scriptHelperWizard;
    }

    @Override
    public void onDialogResult(Object integer) throws ZKMException, IOException {
        this.onReferenceInclusionsResult((Integer) integer);
    }

    @Override
    public void onDialogCancelled() throws ZKMException, IOException {
        this.wizard.finishWizard();
    }

    public void onReferenceInclusionsResult(Integer integer) throws ZKMException, IOException {
        this.wizard.onReferenceInclusionsResult(integer);
    }
}
