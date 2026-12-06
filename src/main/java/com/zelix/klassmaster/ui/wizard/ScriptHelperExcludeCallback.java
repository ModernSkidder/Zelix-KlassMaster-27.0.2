package com.zelix.klassmaster.ui.wizard;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.ui.CallbackAdapter;

import java.io.IOException;

public class ScriptHelperExcludeCallback extends CallbackAdapter {
    public final ScriptHelperWizard wizard;

    public ScriptHelperExcludeCallback(ScriptHelperWizard scriptHelperWizard) {
        this.wizard = scriptHelperWizard;
    }

    @Override
    public void onDialogResult(Object integer) throws ZKMException, IOException {
        this.onExcludeResult((Integer) integer);
    }

    public void onExcludeResult(Integer integer) {
        ScriptHelperWizard.accessOnExcludeResult(this.wizard, integer);
    }

    @Override
    public void onDialogCancelled() throws ZKMException, IOException {
        this.wizard.finishWizard();
    }
}
