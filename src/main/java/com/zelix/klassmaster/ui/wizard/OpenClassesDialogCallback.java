package com.zelix.klassmaster.ui.wizard;

import com.zelix.klassmaster.archive.InputFileLocation;
import com.zelix.klassmaster.archive.SourceArchive;
import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.ui.CallbackAdapter;
import com.zelix.klassmaster.util.ObservableHolder;

import java.io.IOException;
import java.util.Set;

public class OpenClassesDialogCallback extends CallbackAdapter {
    public final OpenDialogHelper openHelper;

    public OpenClassesDialogCallback(OpenDialogHelper openDialogHelper) {
        this.openHelper = openDialogHelper;
    }

    public void onPreviousPressed(InputFileLocation[] inputFileLocations,
            ObservableHolder observableHolder) throws ZKMException, IOException {
        OpenDialogHelper openDialogHelper = this.openHelper;
        Boolean boolean2 = OpenDialogHelper.accessGetUserPreferences(this.openHelper).isOpenNestedArchives();
        Integer integer = 2;
        Object set = null;
        Boolean boolean1 = boolean2;
        ObservableHolder observableHolder1 = observableHolder;
        Object context = null;
        Object context2 = null;
        OpenDialogHelper.accessOnClassesSelected(
                openDialogHelper,
                inputFileLocations,
                (SourceArchive[]) null,
                (InputFileLocation[]) context2,
                (InputFileLocation[]) context,
                observableHolder1,
                boolean1,
                (Set) set,
                integer
        );
    }

    @Override
    public void onDialogCancelled() throws ZKMException, IOException {
        this.openHelper.finishHelper();
    }

    public void onClassesSelected(InputFileLocation[] inputFileLocations, SourceArchive[] sourceArchives1,
            InputFileLocation[] inputFileLocations1, InputFileLocation[] inputFileLocations2,
            ObservableHolder observableHolder, Boolean boolean1, Set set1) throws ZKMException, IOException {
        OpenDialogHelper.accessOnClassesSelected(
                this.openHelper, inputFileLocations, sourceArchives1, inputFileLocations1, inputFileLocations2, observableHolder, boolean1, set1, 1
        );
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
            Object observableHolder2, Object context6, Object set) throws ZKMException, IOException {
        InputFileLocation[] inputFileLocations = (InputFileLocation[]) context;
        SourceArchive[] sourceArchives1 = (SourceArchive[]) context2;
        InputFileLocation[] inputFileLocations1 = (InputFileLocation[]) context3;
        InputFileLocation[] inputFileLocations2 = (InputFileLocation[]) context4;
        ObservableHolder observableHolder1 = (ObservableHolder) observableHolder2;
        Boolean boolean2 = (Boolean) context6;
        Set set1 = (Set) set;
        Boolean boolean1 = boolean2;
        ObservableHolder observableHolder = observableHolder1;
        this.onClassesSelected(inputFileLocations, sourceArchives1, inputFileLocations1, inputFileLocations2, observableHolder, boolean1, set1);
    }
}
