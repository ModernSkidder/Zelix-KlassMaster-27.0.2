package com.zelix.klassmaster.ui.wizard;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.ui.CallbackAdapter;

import java.io.IOException;

public class OptionsDialogCallback extends CallbackAdapter {
    public final ExclusionOptionsController controller;

    public OptionsDialogCallback(ExclusionOptionsController exclusionOptionsController) {
        this.controller = exclusionOptionsController;
    }

    @Override
    public void onDialogResult(Object integer) throws ZKMException, IOException {
        this.onNameExclusionsResult((Integer) integer);
    }

    public void onNameExclusionsResult(Integer integer) {
        OptionsWizardStepCallback optionsWizardStepCallback = new OptionsWizardStepCallback(this);
        OptionsWizardStepCallback optionsWizardStepCallback1 = optionsWizardStepCallback;
        this.controller.onNameExclusionsResult(integer, optionsWizardStepCallback1);
    }

    @Override
    public void onDialogCancelled() throws ZKMException, IOException {
        this.controller.restoreMainWindow();
    }
}
