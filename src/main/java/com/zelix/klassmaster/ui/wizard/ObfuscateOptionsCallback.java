package com.zelix.klassmaster.ui.wizard;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.ui.CallbackAdapter;

import java.io.IOException;

public class ObfuscateOptionsCallback extends CallbackAdapter {
    public final ObfuscateWizardFlow wizardFlow;

    public ObfuscateOptionsCallback(ObfuscateWizardFlow obfuscateWizardFlow) {
        this.wizardFlow = obfuscateWizardFlow;
    }

    @Override
    public void onDialogCancelled() throws ZKMException, IOException {
        this.wizardFlow.restoreMainWindow();
    }

    public void onObfuscateOptionsResult(Integer integer) throws ZKMException, IOException {
        this.wizardFlow.onOptionsResult(integer);
    }

    @Override
    public void onDialogResult_v(Object context, Object integer2) throws ZKMException, IOException {
        Integer integer = (Integer) integer2;
        this.onObfuscateOptionsResult(integer);
    }
}
