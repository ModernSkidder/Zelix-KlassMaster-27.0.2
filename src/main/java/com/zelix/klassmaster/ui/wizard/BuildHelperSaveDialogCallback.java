package com.zelix.klassmaster.ui.wizard;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.ui.CallbackAdapter;

import java.io.File;
import java.io.IOException;

public class BuildHelperSaveDialogCallback extends CallbackAdapter {
    public final BuildHelperWizard wizard;

    public BuildHelperSaveDialogCallback(BuildHelperWizard buildHelperWizard) {
        this.wizard = buildHelperWizard;
    }

    @Override
    public void onDialogResult_v(Object file, Object integer) throws ZKMException, IOException {
        this.onSaveDirectoryResult((File) file, (Integer) integer);
    }

    public void onSaveDirectoryResult(File file1, Integer integer) {
        BuildHelperWizard.accessOnSaveDirectoryResult(this.wizard, file1, integer);
    }

    @Override
    public void onDialogCancelled() throws ZKMException, IOException {
        this.wizard.finishWizard();
    }
}
