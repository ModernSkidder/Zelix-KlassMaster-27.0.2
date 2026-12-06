package com.zelix.klassmaster.ui.wizard;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.script.ScriptEnvironment;
import com.zelix.klassmaster.ui.CallbackAdapter;
import com.zelix.klassmaster.ui.ZKMMainWindow;

import java.io.IOException;

public class HelperChoiceCallback extends CallbackAdapter {
    public final ZKMMainWindow mainWindow;

    public HelperChoiceCallback(ZKMMainWindow zkmMainWindow) {
        this.mainWindow = zkmMainWindow;
    }

    @Override
    public void onDialogCancelled() throws ZKMException, IOException {
        this.mainWindow.setBusy(false);
        this.mainWindow.restoreDefaultCursor();
    }

    @Override
    public void onDialogResult(Object integer) throws ZKMException, IOException {
        this.startChosenHelper((Integer) integer);
    }

    public void startChosenHelper(int value) {
        this.mainWindow.restoreDefaultCursor();
        if (value == 1) {
            ScriptEnvironment scriptEnvironment1 = this.mainWindow.createScriptEnvironment();
            new BuildHelperWizard(this.mainWindow, scriptEnvironment1, ZKMMainWindow.getUserPreferences(this.mainWindow));
        } else if (value == 2) {
            new OpenDialogHelper(this.mainWindow, ZKMMainWindow.getUserPreferences(this.mainWindow));
        }
    }
}
