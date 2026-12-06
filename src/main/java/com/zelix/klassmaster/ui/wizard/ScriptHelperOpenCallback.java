package com.zelix.klassmaster.ui.wizard;

import com.zelix.klassmaster.archive.InputFileLocation;
import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.ui.CallbackAdapter;
import com.zelix.klassmaster.util.ObservableHolder;

import java.io.IOException;

public class ScriptHelperOpenCallback extends CallbackAdapter {
    public final ScriptHelperWizard wizard;

    public ScriptHelperOpenCallback(ScriptHelperWizard scriptHelperWizard) {
        this.wizard = scriptHelperWizard;
    }

    @Override
    public void onDialogResult(Object context, Object context2, Object context3, Object context4, Object context5,
            Object observableHolder2) throws ZKMException, IOException {
        InputFileLocation[] inputFileLocations = (InputFileLocation[]) context;
        ObservableHolder observableHolder = (ObservableHolder) observableHolder2;
        this.onPreviousPressed(inputFileLocations, observableHolder);
    }

    @Override
    public void onDialogResult(Object context, Object context2, Object context3, Object context4, Object context5,
            Object observableHolder2, Object context6, Object context7) throws ZKMException, IOException {
        InputFileLocation[] inputFileLocations = (InputFileLocation[]) context;
        ObservableHolder observableHolder1 = (ObservableHolder) observableHolder2;
        Boolean boolean1 = (Boolean) context6;
        ObservableHolder observableHolder = observableHolder1;
        this.onClassesSelected(inputFileLocations, observableHolder, boolean1);
    }

    public void onClassesSelected(InputFileLocation[] inputFileLocations, ObservableHolder observableHolder,
            Boolean boolean1) {
        ScriptHelperWizard.accessOnClassesSelected(this.wizard, inputFileLocations, observableHolder, boolean1, 1);
    }

    @Override
    public void onDialogCancelled() throws ZKMException, IOException {
        this.wizard.finishWizard();
    }

    public void onPreviousPressed(InputFileLocation[] inputFileLocations, ObservableHolder observableHolder) {
        ScriptHelperWizard.accessOnClassesSelected(this.wizard, inputFileLocations, observableHolder, this.wizard.userPreferences.isOpenNestedArchives(), 2);
    }
}
