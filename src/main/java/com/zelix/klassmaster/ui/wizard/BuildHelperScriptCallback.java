package com.zelix.klassmaster.ui.wizard;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.ui.CallbackAdapter;

import java.io.IOException;

public class BuildHelperScriptCallback extends CallbackAdapter {
    private static final String HELPER_TITLE = "Build Helper";
    public final BuildHelperWizard wizard;

    public BuildHelperScriptCallback(BuildHelperWizard buildHelperWizard) {
        this.wizard = buildHelperWizard;
    }

    public void showEquivalentScript() {
        BuildHelperWizard.accessShowScriptDialog(this.wizard, this.wizard.buildEquivalentScript(HELPER_TITLE, this.wizard.inputRoots));
    }

    @Override
    public void onDialogResult(Object context) throws ZKMException, IOException {
        this.showEquivalentScript();
    }

    @Override
    public void onDialogCancelled() throws ZKMException, IOException {
        this.wizard.finishWizard();
    }
}
