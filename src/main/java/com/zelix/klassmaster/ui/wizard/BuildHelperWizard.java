package com.zelix.klassmaster.ui.wizard;

import com.zelix.GuiResources;
import com.zelix.UserPreferences;
import com.zelix.klassmaster.archive.InputFileLocation;
import com.zelix.klassmaster.archive.SourceArchive;
import com.zelix.klassmaster.classfile.hierarchy.ZKMClasspath;
import com.zelix.klassmaster.config.*;
import com.zelix.klassmaster.exceptions.ClassFileLoadException;
import com.zelix.klassmaster.exceptions.ZKMClassNotFoundException;
import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.script.ScriptEnvironment;
import com.zelix.klassmaster.ui.ZKMMainWindow;
import com.zelix.klassmaster.ui.dialog.InclusionParametersDialog;
import com.zelix.klassmaster.ui.dialog.MessageBoxDialog;
import com.zelix.klassmaster.ui.dialog.NameExclusionsDialog;
import com.zelix.klassmaster.ui.dialog.SaveClassesDialog;
import com.zelix.klassmaster.util.DialogCallback;
import com.zelix.klassmaster.util.ObservableHolder;
import com.zelix.klassmaster.util.SystemEnvironmentConstants;
import com.zelix.klassmaster.util.ZKMUtils;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Set;
import java.util.Vector;

public class BuildHelperWizard extends AbstractHelperWizard {
    public InputFileLocation[] inputRoots;
    public InputFileLocation[] xmlFileLocations;
    public SourceArchive[] sourceArchives;
    public InputFileLocation[] jadFileLocations;

    public BuildHelperWizard(ZKMMainWindow zkmMainWindow, ScriptEnvironment scriptEnvironment1,
            UserPreferences userPreferences1) {
        super(zkmMainWindow, scriptEnvironment1, userPreferences1);
    }

    public static void accessOnClasspathResult(BuildHelperWizard buildHelperWizard, ZKMClasspath zkmClasspath,
            Integer integer) {
        buildHelperWizard.onClasspathResult(zkmClasspath, integer);
    }

    public static void accessOnOpeningInfoResult(BuildHelperWizard buildHelperWizard,
            Integer integer) throws ZKMException, IOException {
        buildHelperWizard.onOpeningInfoResult(integer);
    }

    public static void accessShowTrimOptionsDialog(BuildHelperWizard buildHelperWizard, TrimOptions trimOptions1) {
        buildHelperWizard.showTrimOptionsDialog(trimOptions1);
    }

    public static void accessOnTrimOptionsResult(BuildHelperWizard buildHelperWizard, TrimOptions trimOptions1,
            Integer integer) throws ZKMException, IOException {
        buildHelperWizard.onTrimOptionsResult(trimOptions1, integer);
    }

    public static void accessOnScriptDialogResult(BuildHelperWizard buildHelperWizard, Integer integer) {
        buildHelperWizard.onScriptDialogResult(integer);
    }

    public static void accessOnObfuscateOptionsResult(BuildHelperWizard buildHelperWizard,
            ObfuscateOptions obfuscateOptions1, Integer integer) throws ZKMException, IOException {
        buildHelperWizard.onObfuscateOptionsResult(obfuscateOptions1, integer);
    }

    public static void accessOnTrimExclusionsResult(BuildHelperWizard buildHelperWizard, Integer integer) {
        buildHelperWizard.onTrimExclusionsResult(integer);
    }

    public static void accessShowNameExclusionsDialog(BuildHelperWizard buildHelperWizard) throws ZKMException, IOException {
        buildHelperWizard.showNameExclusionsDialog();
    }

    public static void accessShowScriptDialog(BuildHelperWizard buildHelperWizard, String text) {
        buildHelperWizard.showScriptDialog(text);
    }

    public static void accessShowClasspathStep(BuildHelperWizard buildHelperWizard) {
        buildHelperWizard.showClasspathStep();
    }

    public static void accessShowOpenClassesDialog(BuildHelperWizard buildHelperWizard,
            InputFileLocation[] inputFileLocations) {
        buildHelperWizard.showOpenClassesDialog(inputFileLocations);
    }

    public static void accessOnClassesSelected(BuildHelperWizard buildHelperWizard,
            InputFileLocation[] inputFileLocations, SourceArchive[] sourceArchives1,
            InputFileLocation[] inputFileLocations1, InputFileLocation[] inputFileLocations2,
            InputFileLocation[] inputFileLocations3, ObservableHolder observableHolder, Boolean boolean1, Set set1,
            int value) throws ZKMException, IOException {
        buildHelperWizard.onClassesSelected(
                inputFileLocations, sourceArchives1, inputFileLocations1, inputFileLocations2, inputFileLocations3, observableHolder, boolean1, set1, value
        );
    }

    public static void accessOnNameExclusionsResult(BuildHelperWizard buildHelperWizard, Integer integer) {
        buildHelperWizard.onNameExclusionsResult(integer);
    }

    public static void accessShowScriptPrompt(BuildHelperWizard buildHelperWizard) {
        buildHelperWizard.showScriptPrompt();
    }

    public static void accessOnSaveDirectoryResult(BuildHelperWizard buildHelperWizard, File file1, Integer integer) {
        buildHelperWizard.onSaveDirectoryResult(file1, integer);
    }

    public static void accessShowOpeningInfo(BuildHelperWizard buildHelperWizard) {
        buildHelperWizard.showOpeningInfo();
    }

    public void showClasspathStep() {
        if (super.classpath == null) {
            this.showDefaultClasspathDialog();
        } else {
            this.showClasspathDialog(super.classpath);
        }
    }

    public void showOpenClassesDialog(InputFileLocation[] inputFileLocations) {
        BuildHelperOpenClassesCallback buildHelperOpenClassesCallback = new BuildHelperOpenClassesCallback(this);
        super.mainWindow.setEnabled(false);
        new WizardOpenClassesDialog(
                super.mainWindow,
                "Build Helper - Open Classes",
                "Next",
                true,
                super.userPreferences.getOpenClassesDirectory(),
                super.userPreferences.isOpenNestedArchives(),
                inputFileLocations,
                buildHelperOpenClassesCallback
        );
    }

    @Override
    public void showIntroduction() {
        BuildHelperIntroCallback buildHelperIntroCallback = new BuildHelperIntroCallback(this);
        new ProceedConfirmDialog(super.mainWindow, "Build Helper", "Next", "Cancel", "002", "012", 500, 400, buildHelperIntroCallback);
    }

    public void onClassesSelected(InputFileLocation[] inputFileLocations, SourceArchive[] sourceArchives1,
            InputFileLocation[] inputFileLocations1, InputFileLocation[] inputFileLocations2,
            InputFileLocation[] inputFileLocations3, ObservableHolder observableHolder, Boolean boolean1, Set set1,
            int value) throws ZKMException, IOException {
        if (inputFileLocations != null) {
            super.openedLocations = inputFileLocations;
            super.classesChanged = true;
        }

        if (value == 1) {
            this.sourceArchives = sourceArchives1;
            this.jadFileLocations = inputFileLocations1;
            this.xmlFileLocations = inputFileLocations2;
            this.inputRoots = inputFileLocations3;
            String openClassesDirectory = (String) observableHolder.getValue();
            Boolean boolean2 = boolean1;
            UserPreferences userPreferences1;
            if (openClassesDirectory != null) {
                super.userPreferences.setOpenClassesDirectory(openClassesDirectory);
                userPreferences1 = super.userPreferences;
            } else {
                userPreferences1 = super.userPreferences;
            }

            userPreferences1.savePreferences();
            BuildHelperOpenCallback buildHelperOpenCallback = new BuildHelperOpenCallback(this);
            super.mainWindow
                    .openChosenClasses(
                            super.openedLocations,
                            this.sourceArchives,
                            this.jadFileLocations,
                            this.xmlFileLocations,
                            observableHolder,
                            boolean2,
                            set1,
                            buildHelperOpenCallback
                    );
        } else if (super.classpath == null) {
            this.showDefaultClasspathDialog();
        } else {
            this.showClasspathDialog(super.classpath);
        }
    }

    public void showTrimOptionsDialog(TrimOptions trimOptions1) {
        BuildHelperTrimOptionsCallback buildHelperTrimOptionsCallback = new BuildHelperTrimOptionsCallback(this);
        new TrimOptionsWizardDialog(
                "Build Helper - Trim Options", GuiResources.getTooltipText("PERFORM_TRIM"), super.mainWindow, trimOptions1, buildHelperTrimOptionsCallback
        );
    }

    public void onScriptDialogResult(int value) {
        if (value == 2) {
            this.showScriptPrompt();
        }
    }

    public void showObfuscateOptionsDialog(ObfuscateOptions obfuscateOptions1) {
        BuildHelperObfuscateCallback buildHelperObfuscateCallback = new BuildHelperObfuscateCallback(this);
        new BuildHelperObfuscateOptionsDialog(
                "Build Helper - Obfuscate Options",
                GuiResources.getTooltipText("PERFORM_OBFUSCATE"),
                super.mainWindow,
                obfuscateOptions1,
                super.exclusionSettings,
                super.scriptEnvironment,
                buildHelperObfuscateCallback
        );
    }

    @Override
    public void showSaveDialog(String text) {
        BuildHelperSaveDialogCallback buildHelperSaveDialogCallback = new BuildHelperSaveDialogCallback(this);
        new SaveClassesDialog(
                super.mainWindow, "Build Helper - Save Classes", "Next", GuiResources.getTooltipText("SAVE_CLASSES"), text, buildHelperSaveDialogCallback
        );
    }

    public void onTrimExclusionsResult(int value) {
        if (value == 1) {
            super.trimExcludeSettings.saveToFile(SystemEnvironmentConstants.USER_DIR, "ZKM_TEX.ser");
            super.trimExclusionsSkipped = false;
            if (super.trimOptions == null) {
                this.showCurrentTrimOptions();
            } else {
                this.showTrimOptionsDialog(super.trimOptions);
            }
        } else if (value == 2) {
            this.showOpeningInfo();
        } else if (value == 4) {
            super.trimExclusionsSkipped = true;
            if (super.trimOptions == null) {
                this.showCurrentTrimOptions();
            } else {
                this.showTrimOptionsDialog(super.trimOptions);
            }
        }
    }

    public void onObfuscateOptionsResult(ObfuscateOptions obfuscateOptions1, int value) throws ZKMException, IOException {
        super.obfuscateOptions = obfuscateOptions1;
        if (value == 1) {
            super.obfuscateOptions.saveToFile(SystemEnvironmentConstants.USER_DIR);
            if (super.obfuscateOptions.aj == 1) {
                BuildHelperStepCallback buildHelperStepCallback = new BuildHelperStepCallback(this);
                this.showReferenceInclusionsDialog(super.mainWindow, buildHelperStepCallback);
            } else {
                super.referenceIncludeStore = null;
                BuildHelperSaveStepCallback buildHelperSaveStepCallback1 = new BuildHelperSaveStepCallback(this);
                super.mainWindow.setBusy(true);
                super.mainWindow.setEnabled(true);
                super.mainWindow.toFront();
                ZKMMainWindow zkmMainWindow = super.mainWindow;
                List list1 = super.exclusionSettings.getEntryList();
                BuildHelperSaveStepCallback buildHelperSaveStepCallback = buildHelperSaveStepCallback1;
                ScriptEnvironment scriptEnvironment1 = super.scriptEnvironment;
                ObfuscateOptions obfuscateOptions2 = super.obfuscateOptions;
                zkmMainWindow.startObfuscation(list1, (List) null, obfuscateOptions2, scriptEnvironment1, buildHelperSaveStepCallback);
            }
        } else if (value == 2) {
            this.showNameExclusionsDialog();
        }
    }

    public void onTrimOptionsResult(TrimOptions trimOptions1, int value) throws ZKMException, IOException {
        super.trimOptions = trimOptions1;
        if (value == 1) {
            super.trimOptions.saveToFile(SystemEnvironmentConstants.USER_DIR);
            super.trimSkipped = false;
            BuildHelperTrimCallback buildHelperTrimCallback = new BuildHelperTrimCallback(this);
            super.mainWindow.setBusy(true);
            super.mainWindow.setEnabled(true);
            super.mainWindow.toFront();
            if (super.trimExclusionsSkipped) {
                super.mainWindow.startTrim(new Vector(), super.trimOptions, super.scriptEnvironment, buildHelperTrimCallback);
            } else {
                super.mainWindow.startTrim(super.trimExcludeSettings.getEntryList(), super.trimOptions, super.scriptEnvironment, buildHelperTrimCallback);
            }
        } else if (value == 2) {
            this.showTrimExclusionsDialog();
        } else if (value == 4) {
            super.trimSkipped = true;
            this.showNameExclusionsDialog();
        }
    }

    public void showTrimExclusionsDialog() throws ZKMException, IOException {
        if (super.trimExcludeSettings == null) {
            super.trimExcludeSettings = TrimExcludeSettings.loadFromFile(SystemEnvironmentConstants.USER_DIR);
        }

        BuildHelperTrimExcludeCallback buildHelperTrimExcludeCallback = new BuildHelperTrimExcludeCallback(this);
        List list1 = null;

        try {
            list1 = super.mainWindow.collectEntryPointClasses();
        } catch (ZKMClassNotFoundException zkmClassNotFoundException) {
            new MessageBoxDialog(
                    super.mainWindow,
                    "Classpath Error",
                    "Error while determining classes with main methods : Class '" + ZKMUtils.slashesToDots(zkmClassNotFoundException.getClassName()) + "' not found."
            );
        } catch (ClassFileLoadException classFileLoadException) {
            new MessageBoxDialog(
                    super.mainWindow, "File Error", "Error while determining classes with main methods : '" + classFileLoadException.getMessage() + "'"
            );
        }

        new TrimExclusionsWizardDialog(
                super.mainWindow,
                list1,
                super.trimExcludeSettings,
                super.mainWindow.getClassRepository(),
                super.trimOptions,
                super.scriptEnvironment,
                buildHelperTrimExcludeCallback
        );
    }

    public void showCurrentTrimOptions() {
        this.showTrimOptionsDialog(super.trimOptions);
    }

    @Override
    public void finishWizard() {
        super.mainWindow.setEnabled(true);
        super.mainWindow.toFront();
        super.mainWindow.setBusy(false);
    }

    public void onSaveDirectoryResult(File file1, int value) {
        super.saveDirectory = file1.getAbsolutePath();
        if (value == 1) {
            if (super.saveDirectory != null) {
                super.userPreferences.setLastSavePath(super.saveDirectory);
            }

            super.userPreferences.savePreferences();
            BuildHelperSaveCallback buildHelperSaveCallback = new BuildHelperSaveCallback(this);
            super.mainWindow.saveClasses(file1, buildHelperSaveCallback);
        } else if (value == 2) {
            this.showObfuscateOptionsDialog(super.obfuscateOptions);
        }
    }

    @Override
    public void onReferenceInclusionsResult(int value) throws ZKMException, IOException {
        super.referenceIncludeStore.saveToFile(SystemEnvironmentConstants.USER_DIR, "ZKM_OB_REF.ser");
        if (value == 1) {
            BuildHelperContinueCallback buildHelperContinueCallback = new BuildHelperContinueCallback(this);
            super.mainWindow.setBusy(true);
            super.mainWindow.setEnabled(true);
            super.mainWindow.toFront();
            super.mainWindow
                    .startObfuscation(
                            super.exclusionSettings.getEntryList(),
                            super.referenceIncludeStore.getEntryList(),
                            super.obfuscateOptions,
                            super.scriptEnvironment,
                            buildHelperContinueCallback
                    );
        } else {
            BuildHelperWizard buildHelperWizard1;
            ObfuscateOptions obfuscateOptions1;
            if (value != 2) {
                if (value != 5) {
                    return;
                }

                buildHelperWizard1 = this;
                obfuscateOptions1 = super.obfuscateOptions;
            } else {
                buildHelperWizard1 = this;
                obfuscateOptions1 = super.obfuscateOptions;
            }

            buildHelperWizard1.showObfuscateOptionsDialog(obfuscateOptions1);
        }
    }

    public void showScriptPrompt() {
        BuildHelperScriptCallback buildHelperScriptCallback = new BuildHelperScriptCallback(this);
        new ProceedConfirmDialog(super.mainWindow, "Build Helper", "ZKM Script", "Exit", "003", "013", 300, 250, buildHelperScriptCallback);
    }

    public void onNameExclusionsResult(int value) {
        if (value == 1) {
            super.exclusionSettings.saveToFile(SystemEnvironmentConstants.USER_DIR, "ZKM_EX.ser");
            if (super.obfuscateOptions == null) {
                this.showDefaultObfuscateOptions();
            } else {
                this.showObfuscateOptionsDialog(super.obfuscateOptions);
            }
        } else if (value == 2) {
            this.showCurrentTrimOptions();
        }
    }

    public void showNameExclusionsDialog() throws ZKMException, IOException {
        if (super.exclusionSettings == null) {
            super.exclusionSettings = ExclusionWizardSettings.loadFromFile(SystemEnvironmentConstants.USER_DIR);
        }

        NameExclusionsStepCallback nameExclusionsStepCallback = new NameExclusionsStepCallback(this);
        List list1 = null;

        try {
            list1 = super.mainWindow.collectEntryPointClasses();
        } catch (ZKMClassNotFoundException zkmClassNotFoundException) {
            new MessageBoxDialog(
                    super.mainWindow,
                    "Classpath Error",
                    "Error while determining classes with main methods : Class '" + ZKMUtils.slashesToDots(zkmClassNotFoundException.getClassName()) + "' not found."
            );
        } catch (ClassFileLoadException classFileLoadException) {
            new MessageBoxDialog(
                    super.mainWindow, "File Error", "Error while determining classes with main methods : '" + classFileLoadException.getMessage() + "'"
            );
        }

        new NameExclusionsDialog(
                "Build Helper - Obfuscate Name Exclusions",
                super.mainWindow,
                super.exclusionSettings,
                super.mainWindow.getRootPackage(),
                list1,
                super.scriptEnvironment,
                nameExclusionsStepCallback
        );
    }

    @Override
    public void showDefaultSaveDialog() {
        this.showSaveDialog(super.userPreferences.getLastSavePath());
    }

    public void showReferenceInclusionsDialog(ZKMMainWindow zkmMainWindow,
            DialogCallback dialogCallback1) throws ZKMException, IOException {
        super.referenceIncludeStore = ReferenceObfIncludeStore.loadFromFile(SystemEnvironmentConstants.USER_DIR);
        new InclusionParametersDialog(
                "Build Helper - Reference Obfuscation Inclusions", zkmMainWindow, super.referenceIncludeStore, super.scriptEnvironment, dialogCallback1
        );
    }

    public void showClasspathDialog(ZKMClasspath zkmClasspath) {
        BuildHelperClasspathCallback buildHelperClasspathCallback = new BuildHelperClasspathCallback(this);
        new ClasspathStepDialog(
                super.mainWindow,
                "Build Helper - Classpath",
                zkmClasspath,
                GuiResources.getTooltipText("CLASSPATH_MSG"),
                GuiResources.getTooltipText("SET_CLASSPATH"),
                super.userPreferences,
                buildHelperClasspathCallback
        );
    }

    public void onClasspathResult(ZKMClasspath zkmClasspath, int value) {
        super.classpath = zkmClasspath;
        if (value == 1) {
            if (this.inputRoots == null) {
                this.showEmptyOpenClassesDialog();
            } else {
                this.showOpenClassesDialog(this.inputRoots);
            }
        } else {
            this.showIntroduction();
        }
    }

    public void onOpeningInfoResult(int value) throws ZKMException, IOException {
        if (value == 2) {
            if (this.inputRoots == null) {
                this.showEmptyOpenClassesDialog();
            } else {
                this.showOpenClassesDialog(this.inputRoots);
            }
        } else if (value == 1) {
            this.showTrimExclusionsDialog();
        }
    }

    public void showDefaultClasspathDialog() {
        this.showClasspathDialog(super.mainWindow.getClasspath());
    }

    public void showOpeningInfo() {
        BuildHelperOpeningCallback buildHelperOpeningCallback = new BuildHelperOpeningCallback(this);
        new HelperInfoDialog(super.mainWindow, GuiResources.getTooltipText("OK_PROCEED"), buildHelperOpeningCallback);
    }

    public void showScriptDialog(String text) {
        BuildHelperCallback buildHelperCallback = new BuildHelperCallback(this);
        new BuildHelperScriptDialog(super.mainWindow, "Build Helper - Equivalent ZKM Script", text, super.userPreferences, buildHelperCallback);
    }

    public void showEmptyOpenClassesDialog() {
        this.showOpenClassesDialog((InputFileLocation[]) null);
    }

    @Override
    public void showDefaultObfuscateOptions() {
        this.showObfuscateOptionsDialog(new ObfuscateOptions(SystemEnvironmentConstants.USER_DIR, "ZKM_SO.ser"));
    }
}
