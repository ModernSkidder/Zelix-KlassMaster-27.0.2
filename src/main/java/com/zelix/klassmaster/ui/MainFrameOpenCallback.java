package com.zelix.klassmaster.ui;

import com.zelix.klassmaster.archive.InputFileLocation;
import com.zelix.klassmaster.archive.SourceArchive;
import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.util.ObservableHolder;

import java.io.IOException;
import java.util.Set;

public class MainFrameOpenCallback extends CallbackAdapter {
    public final ZKMMainWindow mainWindow;

    public MainFrameOpenCallback(ZKMMainWindow zkmMainWindow) {
        this.mainWindow = zkmMainWindow;
    }

    @Override
    public void onDialogCancelled() throws ZKMException, IOException {
        this.mainWindow.setBusy(false);
        ZKMMainWindow zkmMainWindow = this.mainWindow;
        InputFileLocation[] inputFileLocations = (InputFileLocation[]) null;
        SourceArchive[] sourceArchives1 = (SourceArchive[]) null;
        InputFileLocation[] inputFileLocations1 = (InputFileLocation[]) null;
        InputFileLocation[] inputFileLocations2 = (InputFileLocation[]) null;
        Boolean boolean1 = ZKMMainWindow.getUserPreferences(this.mainWindow).isOpenNestedArchives();
        OperationStatusCallback operationStatusCallback = (OperationStatusCallback) null;
        ZKMMainWindow.invokeOpenClasses(
                zkmMainWindow, inputFileLocations, sourceArchives1, inputFileLocations1, inputFileLocations2, boolean1, (Set) null, operationStatusCallback
        );
    }

    public void onClassesOpened(InputFileLocation[] inputFileLocations, SourceArchive[] sourceArchives1,
            InputFileLocation[] inputFileLocations1, InputFileLocation[] inputFileLocations2,
            ObservableHolder observableHolder, Boolean boolean1, Set set1) throws ZKMException, IOException {
        this.mainWindow.setBusy(false);
        this.mainWindow
                .openChosenClasses(
                        inputFileLocations, sourceArchives1, inputFileLocations1, inputFileLocations2, observableHolder, boolean1, set1, (OperationStatusCallback) null
                );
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
        this.onClassesOpened(inputFileLocations, sourceArchives1, inputFileLocations1, inputFileLocations2, observableHolder, boolean1, set1);
    }
}
