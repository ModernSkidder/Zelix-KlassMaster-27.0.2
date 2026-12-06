package com.zelix.klassmaster.ui.wizard;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.ui.CallbackAdapter;

import java.io.IOException;

public class ScriptHelperIntroCallback extends CallbackAdapter {
    public final ScriptHelperWizard wizard;

    public ScriptHelperIntroCallback(ScriptHelperWizard scriptHelperWizard) {
        this.wizard = scriptHelperWizard;
    }

    public void onIntroResult() {
        ScriptHelperWizard.accessShowClasspathStep(this.wizard);
    }

    @Override
    public void onDialogResult(Object context) throws ZKMException, IOException {
        this.onIntroResult();
    }

    @Override
    public void onDialogCancelled() throws ZKMException, IOException {
        this.wizard.finishWizard();
    }
}
