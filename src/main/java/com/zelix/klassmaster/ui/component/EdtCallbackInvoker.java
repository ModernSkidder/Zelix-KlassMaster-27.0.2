package com.zelix.klassmaster.ui.component;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.util.ObservableModel;

import javax.swing.*;
import java.io.IOException;

public class EdtCallbackInvoker {
    public EdtCallbackInvoker(EdtCallback edtCallback, ObservableModel observableModel1, Object changeNotifyTask,
            Object changeNotifyTask2, Object changeNotifyTask3) throws ZKMException, IOException {
        if (SwingUtilities.isEventDispatchThread()) {
            this.invokeCallback(edtCallback, observableModel1, changeNotifyTask, changeNotifyTask2, changeNotifyTask3);
        } else {
            SwingUtilities.invokeLater(new ChangeNotifyTask(this, edtCallback, observableModel1, changeNotifyTask, changeNotifyTask2, changeNotifyTask3));
        }
    }

    public final void invokeCallback(EdtCallback edtCallback, ObservableModel observableModel1, Object context,
            Object context2, Object context3) throws ZKMException, IOException {
        edtCallback.handleChangeOnEdt(observableModel1, context, context2, context3);
    }
}
