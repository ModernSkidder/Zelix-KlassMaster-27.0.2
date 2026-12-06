package com.zelix.klassmaster.ui.dialog;

import com.zelix.klassmaster.classfile.hierarchy.ZKMClasspath;
import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.ui.CallbackAdapter;

import java.io.IOException;

public class StackTraceClasspathCallback extends CallbackAdapter {
    public final StackTraceTranslateDialog translateDialog;

    public StackTraceClasspathCallback(StackTraceTranslateDialog stackTraceTranslateDialog) {
        this.translateDialog = stackTraceTranslateDialog;
    }

    public void onClasspathSelected(ZKMClasspath zkmClasspath) {
        if (zkmClasspath != null) {
            ZKMClasspath zkmClasspath1 = zkmClasspath;
            this.translateDialog.bytecodePathFld.setText(zkmClasspath1.getClasspath());
            this.translateDialog.bytecodePathFld.setCaretPosition(0);
        }
    }

    @Override
    public void onDialogCancelled() throws ZKMException, IOException {}

    @Override
    public void onDialogResult_v(Object zkmClasspath, Object context) throws ZKMException, IOException {
        this.onClasspathSelected((ZKMClasspath) zkmClasspath);
    }
}
