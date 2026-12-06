package com.zelix.klassmaster.ui.dialog;

import com.zelix.klassmaster.util.ZKMUtils;

import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public class ParamDialogWindowCloser extends WindowAdapter {
    public final ParameterListDialog parameterListDialog;

    public ParamDialogWindowCloser(ParameterListDialog parameterListDialog1) {
        this.parameterListDialog = parameterListDialog1;
    }

    @Override
    public void windowClosing(WindowEvent windowEvent) {
        try {
            this.parameterListDialog.closeFrame();
            this.parameterListDialog.callback.onDialogCancelled();
        } catch (Throwable throwable) {
            throw ZKMUtils.<RuntimeException>sneakyThrow(throwable);
        }
    }
}
