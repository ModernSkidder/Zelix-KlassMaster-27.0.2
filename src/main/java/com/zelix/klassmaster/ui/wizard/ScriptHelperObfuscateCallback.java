package com.zelix.klassmaster.ui.wizard;

import com.zelix.klassmaster.config.ObfuscateOptions;
import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.ui.CallbackAdapter;

import java.io.IOException;

public class ScriptHelperObfuscateCallback extends CallbackAdapter {
    public final ScriptHelperWizard wizard;

    public ScriptHelperObfuscateCallback(ScriptHelperWizard scriptHelperWizard) {
        this.wizard = scriptHelperWizard;
    }

    @Override
    public void onDialogResult_v(Object obfuscateOptions, Object integer) throws ZKMException, IOException {
        this.onObfuscateOptionsResult((ObfuscateOptions) obfuscateOptions, (Integer) integer);
    }

    @Override
    public void onDialogCancelled() throws ZKMException, IOException {
        this.wizard.finishWizard();
    }

    public void onObfuscateOptionsResult(ObfuscateOptions obfuscateOptions1,
            Integer integer) throws ZKMException, IOException {
        ScriptHelperWizard.accessOnObfuscateOptionsResult(this.wizard, obfuscateOptions1, integer);
    }
}
