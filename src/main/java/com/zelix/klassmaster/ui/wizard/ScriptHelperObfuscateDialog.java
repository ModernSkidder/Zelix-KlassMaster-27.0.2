package com.zelix.klassmaster.ui.wizard;

import com.zelix.klassmaster.config.ExclusionWizardSettings;
import com.zelix.klassmaster.config.ObfuscateOptions;
import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.script.ScriptEnvironment;
import com.zelix.klassmaster.ui.ZKMMainWindow;
import com.zelix.klassmaster.util.DialogCallback;

public class ScriptHelperObfuscateDialog extends BuildHelperObfuscateOptionsDialog {
    public ScriptHelperObfuscateDialog(String text, ZKMMainWindow zkmMainWindow, ObfuscateOptions obfuscateOptions1,
            ExclusionWizardSettings exclusionWizardSettings, ScriptEnvironment scriptEnvironment1,
            DialogCallback dialogCallback1) {
        super(
                "ZKM Script Helper - \"obfuscate\" Statement", text, zkmMainWindow, obfuscateOptions1, exclusionWizardSettings, scriptEnvironment1, dialogCallback1
        );
    }

    @Override
    public boolean openOutputChangeLog(Object context) {
        return true;
    }

    @Override
    public boolean loadInputChangeLog(Object context, Object context2) throws ZKMException {
        return true;
    }
}
