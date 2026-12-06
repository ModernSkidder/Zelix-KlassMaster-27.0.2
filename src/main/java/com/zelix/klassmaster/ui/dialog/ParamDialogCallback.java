package com.zelix.klassmaster.ui.dialog;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.ui.CallbackAdapter;

import java.io.IOException;

public class ParamDialogCallback extends CallbackAdapter {
    public final ParameterListDialog parameterListDialog;

    public ParamDialogCallback(ParameterListDialog parameterListDialog1) {
        this.parameterListDialog = parameterListDialog1;
    }

    public void onParameterEdited(String text) throws ZKMException, IOException {
        this.parameterListDialog.updateEditedParameter(text);
        this.parameterListDialog.onParametersChanged();
        this.parameterListDialog.toFront();
    }

    @Override
    public void onDialogResult(Object context) throws ZKMException, IOException {
        this.onParameterEdited((String) context);
    }

    @Override
    public void onDialogCancelled() throws ZKMException, IOException {
        this.parameterListDialog.toFront();
    }
}
