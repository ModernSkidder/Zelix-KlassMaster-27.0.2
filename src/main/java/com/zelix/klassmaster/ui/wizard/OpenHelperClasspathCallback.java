package com.zelix.klassmaster.ui.wizard;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.ui.CallbackAdapter;

import java.io.IOException;

public class OpenHelperClasspathCallback extends CallbackAdapter {
    public final OpenDialogHelper openHelper;

    public OpenHelperClasspathCallback(OpenDialogHelper openDialogHelper) {
        this.openHelper = openDialogHelper;
    }

    public void onClasspathResult(Integer integer) {
        OpenDialogHelper.accessOnClasspathResult(this.openHelper, integer);
    }

    @Override
    public void onDialogCancelled() throws ZKMException, IOException {
        this.openHelper.finishHelper();
    }

    @Override
    public void onDialogResult_v(Object context, Object integer2) throws ZKMException, IOException {
        Integer integer = (Integer) integer2;
        this.onClasspathResult(integer);
    }
}
