package com.zelix.klassmaster.ui.wizard;

import com.zelix.klassmaster.classfile.hierarchy.ZKMClasspath;
import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.ui.CallbackAdapter;

import java.io.IOException;

public class ScriptHelperCallback extends CallbackAdapter {
    public final ScriptHelperWizard wizard;

    public ScriptHelperCallback(ScriptHelperWizard scriptHelperWizard) {
        this.wizard = scriptHelperWizard;
    }

    @Override
    public void onDialogResult_v(Object zkmClasspath, Object integer) throws ZKMException, IOException {
        this.onClasspathResult((ZKMClasspath) zkmClasspath, (Integer) integer);
    }

    public void onClasspathResult(ZKMClasspath zkmClasspath, Integer integer) {
        ScriptHelperWizard.accessOnClasspathResult(this.wizard, zkmClasspath, integer);
    }

    @Override
    public void onDialogCancelled() throws ZKMException, IOException {
        this.wizard.finishWizard();
    }
}
