package com.zelix.klassmaster.ui.wizard;

import com.zelix.klassmaster.config.TrimOptions;
import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.ui.CallbackAdapter;

import java.io.IOException;

public class TrimWizardStepCallback extends CallbackAdapter {
    public final TrimWizardMainClassCallback parentCallback;

    public TrimWizardStepCallback(TrimWizardMainClassCallback trimWizardMainClassCallback) {
        this.parentCallback = trimWizardMainClassCallback;
    }

    @Override
    public void onDialogResult_v(Object trimOptions, Object integer) throws ZKMException, IOException {
        this.handleTrimOptionsResult((TrimOptions) trimOptions, (Integer) integer);
    }

    public void handleTrimOptionsResult(TrimOptions trimOptions1, Integer integer) throws ZKMException, IOException {
        this.parentCallback.controller.onTrimOptionsClosed(trimOptions1, integer);
    }

    @Override
    public void onDialogCancelled() throws ZKMException, IOException {
        this.parentCallback.controller.restoreMainWindow();
    }
}
