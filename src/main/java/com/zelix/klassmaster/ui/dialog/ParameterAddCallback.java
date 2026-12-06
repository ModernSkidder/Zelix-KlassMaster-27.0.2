package com.zelix.klassmaster.ui.dialog;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.ui.CallbackAdapter;

import java.io.IOException;

public class ParameterAddCallback extends CallbackAdapter {
    public final ParameterListDialog parameterListDialog;

    public ParameterAddCallback(ParameterListDialog parameterListDialog1) {
        this.parameterListDialog = parameterListDialog1;
    }

    @Override
    public void onDialogResult(Object context) throws ZKMException, IOException {
        this.onParameterTypeChosen((String) context);
    }

    @Override
    public void onDialogCancelled() throws ZKMException, IOException {}

    public void onParameterTypeChosen(String text) throws ZKMException, IOException {
        ExclusionParamAddCallback exclusionParamAddCallback = new ExclusionParamAddCallback(this);
        ExclusionParamAddCallback exclusionParamAddCallback1 = exclusionParamAddCallback;
        this.parameterListDialog.openParameterEditor(text, (String) null, exclusionParamAddCallback1);
    }
}
