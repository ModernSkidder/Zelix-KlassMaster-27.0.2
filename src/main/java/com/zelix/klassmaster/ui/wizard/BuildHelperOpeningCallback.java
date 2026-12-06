package com.zelix.klassmaster.ui.wizard;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.ui.OperationStatusCallback;

import java.io.IOException;

public class BuildHelperOpeningCallback extends OperationStatusCallback {
    public final BuildHelperWizard wizard;

    public BuildHelperOpeningCallback(BuildHelperWizard buildHelperWizard) {
        this.wizard = buildHelperWizard;
    }

    @Override
    public void onDialogCancelled() throws ZKMException, IOException {
        this.wizard.finishWizard();
    }

    public void onOpeningInfoResult(Integer integer) throws ZKMException, IOException {
        BuildHelperWizard.accessOnOpeningInfoResult(this.wizard, integer);
    }

    @Override
    public void onDialogResult(Object integer) throws ZKMException, IOException {
        this.onOpeningInfoResult((Integer) integer);
    }
}
