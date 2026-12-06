package com.zelix.klassmaster.ui;

import com.zelix.klassmaster.archive.InputFileLocation;
import com.zelix.klassmaster.archive.SourceArchive;
import com.zelix.klassmaster.log.DedupPrintWriter;
import com.zelix.klassmaster.log.MessageReporter;
import com.zelix.klassmaster.ui.dialog.ClassOpenWarningsDialog;
import com.zelix.klassmaster.ui.dialog.MessageBoxDialog;
import com.zelix.klassmaster.ui.dialog.TextViewerDialog;
import com.zelix.klassmaster.util.DialogCallback;
import com.zelix.klassmaster.util.MutableInt;
import com.zelix.klassmaster.util.ZKMUtils;

import java.io.*;
import java.util.Set;

public class OpenClassesTask implements Runnable {
    public final ZKMMainWindow mainWindow;
    public final MessageReporter messageReporter;
    public final InputFileLocation[] classFileLocations;
    public final SourceArchive[] sourceArchives;
    public final Set skippedArchives;
    public final InputFileLocation[] jadFiles;
    public final InputFileLocation[] xmlFiles;
    public final InputFileLocation[] yamlFiles;
    public final InputFileLocation[] propertiesFiles;
    public final boolean openNestedArchives;
    public final DialogCallback dialogCallback;
    public final OperationStatusCallback statusCallback;

    public OpenClassesTask(ZKMMainWindow zkmMainWindow, MessageReporter messageReporter1,
            InputFileLocation[] inputFileLocations, SourceArchive[] sourceArchives1, Set set1,
            InputFileLocation[] inputFileLocations1, InputFileLocation[] inputFileLocations2,
            InputFileLocation[] inputFileLocations3, InputFileLocation[] inputFileLocations4,
            boolean openNestedArchives, DialogCallback dialogCallback1, OperationStatusCallback operationStatusCallback) {
        this.mainWindow = zkmMainWindow;
        this.messageReporter = messageReporter1;
        this.classFileLocations = inputFileLocations;
        this.sourceArchives = sourceArchives1;
        this.skippedArchives = set1;
        this.jadFiles = inputFileLocations1;
        this.xmlFiles = inputFileLocations2;
        this.yamlFiles = inputFileLocations3;
        this.propertiesFiles = inputFileLocations4;
        this.openNestedArchives = openNestedArchives;
        this.dialogCallback = dialogCallback1;
        this.statusCallback = operationStatusCallback;
    }

    @Override
    public void run() {
        try {
            this.mainWindow.setBusy(true);
            PrintWriter printWriter = null;
            try {
                printWriter = new DedupPrintWriter(new FileWriter("ZKM_LoadLog.txt"));
            } catch (final IOException exception) {
                this.messageReporter.reportError("ERROR:", "Couldn't open ZKM_LoadLog.txt : " + exception.getClass().getName());
            }
            PrintWriter printWriter2 = null;
            try {
                printWriter2 = new PrintWriter(new FileWriter("ZKM_WarningLog.txt"), true);
            } catch (final IOException exception2) {
                this.messageReporter.reportError("ERROR:", "Couldn't open ZKM_WarningLog.txt : " + exception2.getClass().getName());
            }
            final MutableInt mutableInt = new MutableInt(0);
            try {
                ZKMMainWindow.accessClassRepository(this.mainWindow).openClasses(this.classFileLocations, this.sourceArchives, this.skippedArchives, null, null, null, null, null, null, this.jadFiles, this.xmlFiles, this.yamlFiles, this.propertiesFiles, this.openNestedArchives, this.messageReporter, this.dialogCallback, this.statusCallback, null, printWriter, printWriter2, mutableInt, ZKMMainWindow.getLogWriter(this.mainWindow));
                if (!ZKMMainWindow.accessClassRepository(this.mainWindow).hasNoClassesOpened() && !ZKMMainWindow.accessClassRepository(this.mainWindow).hasProgramClasses()) {
                    this.messageReporter.reportErrorWithDetail("FATAL ERROR:", "No classes other than module-info opened", "No classes other than module-info opened. module-info classes are supported but they cannot be directly changed. Use the \"File | Open\" menu to also open your ordinary classes.");
                }
            } catch (final Throwable t) {
                this.messageReporter.reportErrorWithDetail("FATAL ERROR:", "Unknown error : " + t.getClass().getName(), ZKMUtils.stackTraceToString(t));
            } finally {
                if (printWriter != null) {
                    printWriter.close();
                }
                if (printWriter2 != null) {
                    printWriter2.close();
                }
            }
            BufferedReader bufferedReader = null;
            BufferedReader bufferedReader2 = null;
            try {
                bufferedReader2 = new BufferedReader(new FileReader("ZKM_LoadLog.txt"));
                bufferedReader2.mark(1);
                if (bufferedReader2.read() != -1) {
                    bufferedReader2.reset();
                    new TextViewerDialog(this.mainWindow, "Class Open Errors", "The following errors were encounted...", bufferedReader2, false, true);
                }
                try {
                    bufferedReader2.close();
                } catch (final IOException exception3) {}
            } catch (final FileNotFoundException exception4) {} catch (final IOException exception5) {
                final MessageBoxDialog messageBoxDialog = new MessageBoxDialog(this.mainWindow, "Error", "Error reading ZKM_LoadLog.txt : " + exception5.getClass().getName());
            } finally {
                if (bufferedReader2 != null) {
                    try {
                        bufferedReader2.close();
                    } catch (final IOException exception6) {}
                }
            }
            try {
                bufferedReader = new BufferedReader(new FileReader("ZKM_WarningLog.txt"));
                bufferedReader.mark(1);
                if (bufferedReader.read() != -1) {
                    bufferedReader.reset();
                    new ClassOpenWarningsDialog(this.mainWindow, bufferedReader);
                }
                try {
                    bufferedReader.close();
                } catch (final IOException exception7) {}
            } catch (final FileNotFoundException exception8) {} catch (final IOException exception9) {
                final MessageBoxDialog messageBoxDialog2 = new MessageBoxDialog(this.mainWindow, "Error", "Error reading ZKM_WarningLog.txt : " + exception9.getClass().getName());
            } finally {
                if (bufferedReader != null) {
                    try {
                        bufferedReader.close();
                    } catch (final IOException exception10) {}
                }
            }
            if (this.statusCallback != null && this.mainWindow.isVisible()) {
                this.statusCallback.onDialogCancelled();
            }
        } catch (final Throwable exception11) {
            throw ZKMUtils.<RuntimeException>sneakyThrow(exception11);
        }
    }
}
