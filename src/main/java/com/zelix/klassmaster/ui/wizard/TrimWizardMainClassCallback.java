package com.zelix.klassmaster.ui.wizard;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.ui.CallbackAdapter;

import java.io.IOException;

public class TrimWizardMainClassCallback extends CallbackAdapter {
    public final TrimWizardController controller;

    public TrimWizardMainClassCallback(TrimWizardController trimWizardController) {
        this.controller = trimWizardController;
    }

    @Override
    public void onDialogCancelled() throws ZKMException, IOException {
        this.controller.restoreMainWindow();
    }

    public void handleExclusionsResult(Integer integer) {
        TrimWizardStepCallback trimWizardStepCallback = new TrimWizardStepCallback(this);
        TrimWizardStepCallback trimWizardStepCallback1 = trimWizardStepCallback;
        this.controller.onTrimExclusionsClosed(integer, trimWizardStepCallback1);
    }

    @Override
    public void onDialogResult(Object integer) throws ZKMException, IOException {
        this.handleExclusionsResult((Integer) integer);
    }
}
