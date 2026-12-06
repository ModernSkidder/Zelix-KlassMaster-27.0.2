package com.zelix.klassmaster.ui.wizard;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.ui.CallbackAdapter;

import java.io.IOException;

public class ScriptTrimExcludeCallback extends CallbackAdapter {
    public final ScriptHelperWizard wizard;

    public ScriptTrimExcludeCallback(ScriptHelperWizard scriptHelperWizard) {
        this.wizard = scriptHelperWizard;
    }

    @Override
    public void onDialogCancelled() throws ZKMException, IOException {
        this.wizard.finishWizard();
    }

    @Override
    public void onDialogResult(Object integer) throws ZKMException, IOException {
        this.onTrimExcludeResult((Integer) integer);
    }

    public void onTrimExcludeResult(Integer integer) {
        ScriptHelperWizard.accessOnTrimExcludeResult(this.wizard, integer);
    }
}
