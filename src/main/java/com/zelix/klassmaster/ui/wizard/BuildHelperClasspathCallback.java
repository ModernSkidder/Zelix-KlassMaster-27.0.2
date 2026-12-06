package com.zelix.klassmaster.ui.wizard;

import com.zelix.klassmaster.classfile.hierarchy.ZKMClasspath;
import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.ui.CallbackAdapter;

import java.io.IOException;

public class BuildHelperClasspathCallback extends CallbackAdapter {
    public final BuildHelperWizard wizard;

    public BuildHelperClasspathCallback(BuildHelperWizard buildHelperWizard) {
        this.wizard = buildHelperWizard;
    }

    public void onClasspathResult(ZKMClasspath zkmClasspath, Integer integer) {
        BuildHelperWizard.accessOnClasspathResult(this.wizard, zkmClasspath, integer);
    }

    @Override
    public void onDialogCancelled() throws ZKMException, IOException {
        this.wizard.finishWizard();
    }

    @Override
    public void onDialogResult_v(Object zkmClasspath, Object integer) throws ZKMException, IOException {
        this.onClasspathResult((ZKMClasspath) zkmClasspath, (Integer) integer);
    }
}
