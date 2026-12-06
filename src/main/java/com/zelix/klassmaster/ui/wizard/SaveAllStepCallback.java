package com.zelix.klassmaster.ui.wizard;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.ui.CallbackAdapter;

import java.io.File;
import java.io.IOException;

public class SaveAllStepCallback extends CallbackAdapter {
    public final ScriptHelperWizard wizard;

    public SaveAllStepCallback(ScriptHelperWizard scriptHelperWizard) {
        this.wizard = scriptHelperWizard;
    }

    public void onSaveAllResult(File file1, Integer integer) throws ZKMException, IOException {
        ScriptHelperWizard.accessOnSaveAllResult(this.wizard, file1, integer);
    }

    @Override
    public void onDialogResult_v(Object file, Object integer) throws ZKMException, IOException {
        this.onSaveAllResult((File) file, (Integer) integer);
    }

    @Override
    public void onDialogCancelled() throws ZKMException, IOException {
        this.wizard.finishWizard();
    }
}
