package com.zelix.klassmaster.ui.dialog;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.ui.CallbackAdapter;

import java.io.IOException;

public class ExclusionDialogCallback extends CallbackAdapter {
    public final TrimExclusionsBaseDialog dialog;

    public ExclusionDialogCallback(TrimExclusionsBaseDialog trimExclusionsBaseDialog) {
        this.dialog = trimExclusionsBaseDialog;
    }

    @Override
    public void onDialogCancelled() throws ZKMException, IOException {
        this.dialog.showDefaultCursor();
    }
}
