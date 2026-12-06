package com.zelix.klassmaster.ui.wizard;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.ui.CallbackAdapter;

import java.io.IOException;

public class BuildHelperSaveCallback extends CallbackAdapter {
    public final BuildHelperWizard wizard;

    public BuildHelperSaveCallback(BuildHelperWizard buildHelperWizard) {
        this.wizard = buildHelperWizard;
    }

    @Override
    public void onDialogCancelled() throws ZKMException, IOException {
        BuildHelperWizard.accessShowScriptPrompt(this.wizard);
    }
}
