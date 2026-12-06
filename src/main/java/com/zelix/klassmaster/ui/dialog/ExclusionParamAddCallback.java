package com.zelix.klassmaster.ui.dialog;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.ui.CallbackAdapter;

import java.io.IOException;

public class ExclusionParamAddCallback extends CallbackAdapter {
    public final ParameterAddCallback parentCallback;

    public ExclusionParamAddCallback(ParameterAddCallback parameterAddCallback) {
        this.parentCallback = parameterAddCallback;
    }

    @Override
    public void onDialogResult(Object context) throws ZKMException, IOException {
        this.addParameter((String) context);
    }

    public void addParameter(String text) {
        this.parentCallback.parameterListDialog.addParameter(text);
        this.parentCallback.parameterListDialog.onParametersChanged();
        this.parentCallback.parameterListDialog.paramList.ensureIndexIsVisible(this.parentCallback.parameterListDialog.paramListModel.getSize() - 1);
        this.parentCallback.parameterListDialog.toFront();
    }

    @Override
    public void onDialogCancelled() throws ZKMException, IOException {
        this.parentCallback.parameterListDialog.toFront();
    }
}
