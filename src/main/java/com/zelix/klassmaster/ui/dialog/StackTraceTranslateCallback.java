package com.zelix.klassmaster.ui.dialog;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.ui.CallbackAdapter;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class StackTraceTranslateCallback extends CallbackAdapter {
    public final StackTraceTranslateDialog translateDialog;

    public StackTraceTranslateCallback(StackTraceTranslateDialog stackTraceTranslateDialog) {
        this.translateDialog = stackTraceTranslateDialog;
    }

    public void onChangeLogsSelected(List list1, String text) {
        if (list1 != null && text != null) {
            StackTraceTranslateDialog.accessSetChangeLogFiles(this.translateDialog, new ArrayList(list1));
            StackTraceTranslateDialog.accessLogFileNameField(this.translateDialog).setText(text);
            StackTraceTranslateDialog.accessLogFileNameField(this.translateDialog).setCaretPosition(0);
        }
    }

    @Override
    public void onDialogResult(Object list, Object context) {
        this.onChangeLogsSelected((List) list, (String) context);
    }

    @Override
    public void onDialogCancelled() throws ZKMException, IOException {}
}
