package com.zelix.klassmaster.ui.wizard;

import com.zelix.klassmaster.archive.InputFileLocation;
import com.zelix.klassmaster.archive.SourceArchive;
import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.ui.CallbackAdapter;
import com.zelix.klassmaster.util.ObservableHolder;

import java.io.IOException;
import java.util.Set;

public class BuildHelperOpenClassesCallback extends CallbackAdapter {
    public final BuildHelperWizard wizard;

    public BuildHelperOpenClassesCallback(BuildHelperWizard buildHelperWizard) {
        this.wizard = buildHelperWizard;
    }

    @Override
    public void onDialogResult(Object context, Object context2, Object context3, Object context4, Object context5,
            Object observableHolder, Object context6, Object set) throws ZKMException, IOException {
        this.onClassesSelected(
                (InputFileLocation[]) context,
                (SourceArchive[]) context2,
                (InputFileLocation[]) context3,
                (InputFileLocation[]) context4,
                (InputFileLocation[]) context5,
                (ObservableHolder) observableHolder,
                (Boolean) context6,
                (Set) set
        );
    }

    @Override
    public void onDialogCancelled() throws ZKMException, IOException {
        this.wizard.finishWizard();
    }

    @Override
    public void onDialogResult(Object context, Object context2, Object context3, Object context4, Object context5,
            Object observableHolder2) throws ZKMException, IOException {
        InputFileLocation[] inputFileLocations = (InputFileLocation[]) context;
        ObservableHolder observableHolder = (ObservableHolder) observableHolder2;
        this.onPreviousPressed(inputFileLocations, observableHolder);
    }

    public void onPreviousPressed(InputFileLocation[] inputFileLocations,
            ObservableHolder observableHolder) throws ZKMException, IOException {
        BuildHelperWizard buildHelperWizard = this.wizard;
        SourceArchive[] sourceArchives1 = (SourceArchive[]) null;
        InputFileLocation[] inputFileLocations1 = (InputFileLocation[]) null;
        InputFileLocation[] inputFileLocations2 = (InputFileLocation[]) null;
        InputFileLocation[] inputFileLocations3 = (InputFileLocation[]) null;
        Boolean boolean1 = this.wizard.userPreferences.isOpenNestedArchives();
        Integer integer = 2;
        BuildHelperWizard.accessOnClassesSelected(
                buildHelperWizard,
                inputFileLocations,
                sourceArchives1,
                inputFileLocations1,
                inputFileLocations2,
                inputFileLocations3,
                observableHolder,
                boolean1,
                (Set) null,
                integer
        );
    }

    public void onClassesSelected(InputFileLocation[] inputFileLocations, SourceArchive[] sourceArchives1,
            InputFileLocation[] inputFileLocations1, InputFileLocation[] inputFileLocations2,
            InputFileLocation[] inputFileLocations3, ObservableHolder observableHolder, Boolean boolean1,
            Set set1) throws ZKMException, IOException {
        BuildHelperWizard.accessOnClassesSelected(
                this.wizard, inputFileLocations, sourceArchives1, inputFileLocations1, inputFileLocations2, inputFileLocations3, observableHolder, boolean1, set1, 1
        );
    }
}
