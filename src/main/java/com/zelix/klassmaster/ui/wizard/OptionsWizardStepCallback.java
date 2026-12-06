package com.zelix.klassmaster.ui.wizard;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.ui.CallbackAdapter;

import java.io.IOException;

public class OptionsWizardStepCallback extends CallbackAdapter {
    public final OptionsDialogCallback optionsDialogCallback;

    public OptionsWizardStepCallback(OptionsDialogCallback optionsDialogCallback1) {
        this.optionsDialogCallback = optionsDialogCallback1;
    }

    @Override
    public void onDialogCancelled() throws ZKMException, IOException {
        this.optionsDialogCallback.controller.restoreMainWindow();
    }

    @Override
    public void onDialogResult_v(Object context, Object integer2) throws ZKMException, IOException {
        Integer integer = (Integer) integer2;
        this.onOptionsResult(integer);
    }

    public void onOptionsResult(Integer integer) throws ZKMException, IOException {
        this.optionsDialogCallback.controller.onOptionsResult(integer);
    }
}
