package com.zelix.klassmaster.ui.wizard;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.ui.CallbackAdapter;
import com.zelix.klassmaster.util.DialogCallback;

import java.io.IOException;

public class ScriptHelperMainClassesCallback extends CallbackAdapter {
    public final ScriptHelperWizard wizard;

    public ScriptHelperMainClassesCallback(ScriptHelperWizard scriptHelperWizard) {
        this.wizard = scriptHelperWizard;
    }

    @Override
    public void onDialogResult(Object dialogCallback) throws ZKMException, IOException {
        this.onMainClassesFound((DialogCallback) dialogCallback);
    }

    public void onMainClassesFound(DialogCallback dialogCallback1) throws ZKMException, IOException {
        ScriptHelperWizard.accessShowTrimExcludeDialog(this.wizard, dialogCallback1);
    }
}
