package com.zelix.klassmaster.ui.wizard;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.ui.CallbackAdapter;

import java.io.IOException;

public class ScriptHelperStepCallback extends CallbackAdapter {
    public final ScriptHelperWizard wizard;

    public ScriptHelperStepCallback(ScriptHelperWizard scriptHelperWizard) {
        this.wizard = scriptHelperWizard;
    }

    @Override
    public void onDialogCancelled() throws ZKMException, IOException {
        this.wizard.finishWizard();
    }

    @Override
    public void onDialogResult(Object integer) throws ZKMException, IOException {
        this.onScriptDialogResult((Integer) integer);
    }

    public void onScriptDialogResult(Integer integer) {
        ScriptHelperWizard.accessOnScriptDialogResult(this.wizard, integer);
    }
}
