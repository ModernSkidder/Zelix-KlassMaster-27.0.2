package com.zelix.klassmaster.ui.wizard;

import com.zelix.GuiResources;
import com.zelix.klassmaster.config.ObfuscateOptions;
import com.zelix.klassmaster.config.ReferenceObfIncludeStore;
import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.obfuscator.rename.RootPackageNode;
import com.zelix.klassmaster.script.ScriptEnvironment;
import com.zelix.klassmaster.ui.OperationStatusCallback;
import com.zelix.klassmaster.ui.ZKMMainWindow;
import com.zelix.klassmaster.ui.dialog.InclusionParametersDialog;
import com.zelix.klassmaster.ui.dialog.ObfuscateOptionsDialog;
import com.zelix.klassmaster.util.DialogCallback;
import com.zelix.klassmaster.util.SystemEnvironmentConstants;

import java.io.IOException;
import java.util.List;

public class ObfuscateWizardFlow extends ExclusionOptionsController {
    public ReferenceObfIncludeStore referenceIncludeStore;

    public ObfuscateWizardFlow(ZKMMainWindow zkmMainWindow, RootPackageNode rootPackageNode1,
            ScriptEnvironment scriptEnvironment1) throws ZKMException, IOException {
        super(zkmMainWindow, rootPackageNode1, scriptEnvironment1);
    }

    public static void accessOnReferenceInclusionsResult(ObfuscateWizardFlow obfuscateWizardFlow,
            Integer integer) throws ZKMException, IOException {
        obfuscateWizardFlow.onReferenceInclusionsResult(integer);
    }

    public void onReferenceInclusionsResult(int value) throws ZKMException, IOException {
        this.referenceIncludeStore.saveToFile(SystemEnvironmentConstants.USER_DIR, "ZKM_OB_REF.ser");
        if (value == 1) {
            this.restoreMainWindow();
            ZKMMainWindow zkmMainWindow = super.mainWindow;
            List list1 = super.exclusionSettings.getEntryList();
            List list2;
            ObfuscateOptions obfuscateOptions1;
            if (this.referenceIncludeStore == null) {
                list2 = null;
                obfuscateOptions1 = super.obfuscateOptions;
            } else {
                list2 = this.referenceIncludeStore.getEntryList();
                obfuscateOptions1 = super.obfuscateOptions;
            }

            zkmMainWindow.startObfuscation(list1, list2, obfuscateOptions1, super.scriptEnvironment, (OperationStatusCallback) null);
        } else if (value == 2 || value == 5) {
            ObfuscateOptionsCallback obfuscateOptionsCallback = new ObfuscateOptionsCallback(this);
            this.showOptionsDialog(
                    "Zelix KlassMaster - " + this.getOperationName() + " Options", super.mainWindow, super.obfuscateOptions, obfuscateOptionsCallback
            );
        }
    }

    @Override
    public String getOperationName() {
        return "Obfuscate";
    }

    @Override
    public void showOptionsDialog(String text, ZKMMainWindow zkmMainWindow, ObfuscateOptions obfuscateOptions1,
            DialogCallback dialogCallback1) {
        new ObfuscateOptionsDialog(
                text,
                GuiResources.getTooltipText("PERFORM_OBFUSCATE"),
                zkmMainWindow,
                obfuscateOptions1,
                super.exclusionSettings,
                super.scriptEnvironment,
                dialogCallback1
        );
    }

    public void showReferenceInclusionsDialog(ZKMMainWindow zkmMainWindow,
            DialogCallback dialogCallback1) throws ZKMException, IOException {
        this.referenceIncludeStore = ReferenceObfIncludeStore.loadFromFile(SystemEnvironmentConstants.USER_DIR);
        new InclusionParametersDialog(
                "Zelix KlassMaster - Reference Obfuscation Inclusions", zkmMainWindow, this.referenceIncludeStore, super.scriptEnvironment, dialogCallback1
        );
    }

    @Override
    public String getOptionsFileName() {
        return "ZKM_SO.ser";
    }

    @Override
    public void onOptionsResult(int value) throws ZKMException, IOException {
        if (value == 1) {
            super.obfuscateOptions.saveToFile(SystemEnvironmentConstants.USER_DIR);
            if (super.obfuscateOptions.aj == 1) {
                ReferenceInclusionsCallback referenceInclusionsCallback = new ReferenceInclusionsCallback(this);
                this.showReferenceInclusionsDialog(super.mainWindow, referenceInclusionsCallback);
            } else {
                this.referenceIncludeStore = null;
                this.restoreMainWindow();
                ZKMMainWindow zkmMainWindow = super.mainWindow;
                List list1 = super.exclusionSettings.getEntryList();
                Object operationStatusCallback = null;
                ScriptEnvironment scriptEnvironment1 = super.scriptEnvironment;
                ObfuscateOptions obfuscateOptions1 = super.obfuscateOptions;
                zkmMainWindow.startObfuscation(list1, (List) null, obfuscateOptions1, scriptEnvironment1, (OperationStatusCallback) operationStatusCallback);
            }
        } else {
            this.showNameExclusionsDialog();
        }
    }
}
