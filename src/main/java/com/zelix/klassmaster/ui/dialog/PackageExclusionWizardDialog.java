package com.zelix.klassmaster.ui.dialog;

import com.zelix.GuiResources;
import com.zelix.klassmaster.config.ExclusionWizardSettings;
import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.obfuscator.rename.RootPackageNode;
import com.zelix.klassmaster.script.ScriptEnvironment;
import com.zelix.klassmaster.ui.ZKMMainWindow;
import com.zelix.klassmaster.ui.component.ClassListEntry;
import com.zelix.klassmaster.ui.component.RenameFilterModel;
import com.zelix.klassmaster.ui.component.SwingUtils;
import com.zelix.klassmaster.util.CaseInsensitiveComparator;
import com.zelix.klassmaster.util.DialogCallback;
import com.zelix.klassmaster.util.ZKMUtils;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ItemEvent;
import java.io.IOException;
import java.util.Collections;
import java.util.List;

public abstract class PackageExclusionWizardDialog extends ExclusionWizardDialogBase {
    public static String[] paramListConstraints = new String[]{
            "mainParamList.top=5",
            "mainParamList.left=5",
            "mainParamList.right=container.right-btnWidth-10",
            "mainParamList.bottom=container.height*50/100",
            "explanationArea.left=5",
            "explanationArea.top=mainParamList.bottom+5",
            "explanationArea.right=container.right-5",
            "explanationArea.bottom=container.bottom-5",
            "btnWidth=max(mainAddBtn.defaultWidth, mainModifyBtn.defaultWidth, mainDeleteBtn.defaultWidth)",
            "mainAddBtn.width=btnWidth",
            "mainAddBtn.left=mainParamList.right+5",
            "mainAddBtn.centerY=container.height*20/200",
            "mainModifyBtn.width=btnWidth",
            "mainModifyBtn.left=mainAddBtn.left",
            "mainModifyBtn.centerY=container.height*50/200",
            "mainDeleteBtn.width=btnWidth",
            "mainDeleteBtn.left=mainAddBtn.left",
            "mainDeleteBtn.centerY=container.height*80/200"
    };
    public static String[] optionsConstraints = new String[]{
            "applicationTypeLbl.centerY=applicationTypeComboBox.centerY",
            "applicationTypeLbl.left=5",
            "startSecondColumn=max(applicationTypeLbl.defaultWidth, excludePackageNamesLbl.defaultWidth, excludeMainClassLbl.defaultWidth)+10",
            "applicationTypeComboBox.top=5",
            "applicationTypeComboBox.left=startSecondColumn",
            "applicationTypeComboBox.right=container.right-5",
            "excludePackageNamesLbl.left=5",
            "excludePackageNamesLbl.centerY=excludedPackageComboBox.centerY",
            "excludedPackageComboBox.left=startSecondColumn",
            "excludedPackageComboBox.right=container.right-5",
            "excludedPackageComboBox.top=applicationTypeComboBox.bottom+5",
            "excludeMainClassLbl.left=5",
            "excludeMainClassLbl.centerY=mainClassComboBox.centerY",
            "mainClassComboBox.left=startSecondColumn",
            "mainClassComboBox.top=excludedPackageComboBox.bottom+5",
            "mainClassComboBox.right=container.right-5",
            "container.defaultRightPad=5",
            "container.defaultBottomPad=5"
    };
    public JComboBox excludedPackageComboBox;
    public boolean suppressComboEvents;
    public DefaultComboBoxModel packageComboModel;
    public RootPackageNode rootPackage;

    public PackageExclusionWizardDialog(String text, ZKMMainWindow zkmMainWindow,
            ExclusionWizardSettings exclusionWizardSettings, RootPackageNode rootPackageNode1, List list1,
            ScriptEnvironment scriptEnvironment1, DialogCallback dialogCallback1) throws ZKMException, IOException {
        super(zkmMainWindow, list1, exclusionWizardSettings, scriptEnvironment1, dialogCallback1, 1);
        this.rootPackage = rootPackageNode1;
        this.initComponents(text);
        SwingUtils.requestFocusOnEdt(super.okBtn);
    }

    @Override
    public void openParameterEditor(String text, String text2,
            DialogCallback dialogCallback1) throws ZKMException, IOException {
        String text3 = text2;
        if (text.equals("1")) {
            if (text3 == null) {
                text3 = "*.";
            }

            new PackageExcludeDialog(this, this.parseParameter(text3), dialogCallback1);
        } else if (text.equals("2")) {
            if (text3 == null) {
                text3 = "*.*";
            }

            new ClassParameterPartDialog(this, "Zelix KlassMaster Class Exclude Parameter", this.parseParameter(text3), 1, dialogCallback1);
        } else if (text.equals("3")) {
            if (text3 == null) {
                text3 = "*.* *";
            }

            new FieldExcludeParameterDialog(this, "Zelix KlassMaster Field Exclude Parameter", this.parseParameter(text3), 1, dialogCallback1);
        } else if (text.equals("4")) {
            if (text3 == null) {
                text3 = "*.* *(*)";
            }

            new MethodSpecifierDialog(this, "Zelix KlassMaster Method Exclude Parameter", this.parseParameter(text3), 1, dialogCallback1);
        } else if (text.equals("5")) {
            if (text3 == null) {
                text3 = "*.<link>X";
            }

            new ClassSuffixExcludeDialog(this, this.parseParameter(text3), dialogCallback1);
        }
    }

    @Override
    public final void saveParameters() {
        super.saveParameters();
        switch (this.excludedPackageComboBox.getSelectedIndex()) {
            case -1:
            case 0:
                ExclusionWizardSettings exclusionWizardSettings = (ExclusionWizardSettings) super.wizardSettings;
                Object context = null;
                exclusionWizardSettings.setPackageSelection(false, (String) context);
                break;
            case 1:
                ((ExclusionWizardSettings) super.wizardSettings).setPackageSelection(true, "*.");
                break;
            default:
                ExclusionWizardSettings exclusionWizardSettings1 = (ExclusionWizardSettings) super.wizardSettings;
                String text = (String) this.excludedPackageComboBox.getSelectedItem() + ".";
                exclusionWizardSettings1.setPackageSelection(true, text);
        }
    }

    @Override
    public void buildExtraComponents(Container container1) throws ZKMException, IOException {
        JLabel jLabel = new JLabel("Exclude package qualifiers:");
        container1.add(jLabel, "excludePackageNamesLbl");
        this.packageComboModel = new DefaultComboBoxModel();
        this.excludedPackageComboBox = new JComboBox(this.packageComboModel);
        container1.add(this.excludedPackageComboBox, "excludedPackageComboBox");
        this.excludedPackageComboBox.addItem("<None>");
        this.excludedPackageComboBox.addItem("<All>");
        PackageExclusionWizardDialog packageExclusionWizardDialog1;
        Container container2;
        String text;
        if (this.rootPackage != null) {
            List list1 = this.rootPackage.getAllPackagePaths();
            Collections.sort(list1, CaseInsensitiveComparator.getInstance());

            for (int i = 0; i < list1.size(); i++) {
                String text2 = ((String) list1.get(i)).replace('/', '.');
                this.excludedPackageComboBox.addItem(text2);
            }

            if (((ExclusionWizardSettings) super.wizardSettings).isPackageSelected() && super.wizardSettings.isSaved()) {
                String selectedPackageName = ((ExclusionWizardSettings) super.wizardSettings).getSelectedPackageName();
                if (selectedPackageName.equals("*.")) {
                    this.excludedPackageComboBox.setSelectedIndex(1);
                } else {
                    String text3 = selectedPackageName.substring(0, selectedPackageName.length() - 1);
                    int indexOf = this.packageComboModel.getIndexOf(text3);
                    if (indexOf > -1) {
                        this.excludedPackageComboBox.setSelectedIndex(indexOf);
                    } else {
                        this.removeParameter(selectedPackageName);
                        this.excludedPackageComboBox.setSelectedIndex(0);
                    }
                }
            } else {
                this.excludedPackageComboBox.setSelectedIndex(0);
            }

            packageExclusionWizardDialog1 = this;
            container2 = container1;
            text = "Don't change main class name:";
        } else {
            this.excludedPackageComboBox.setEnabled(false);
            packageExclusionWizardDialog1 = this;
            container2 = container1;
            text = "Don't change main class name:";
        }

        String tooltipText = GuiResources.getTooltipText("EXCLUDE_MAIN_CLASS_NAME_LIST");
        String text4 = text;
        packageExclusionWizardDialog1.buildMainClassSelector(container2, text4, tooltipText);
        this.excludedPackageComboBox.addItemListener(this);
        this.excludedPackageComboBox.setToolTipText(GuiResources.getTooltipText("EXCLUDE_PACKAGE_NAMES_LIST"));
    }

    @Override
    public String[] getExtraPanelLayoutSpec() {
        return optionsConstraints;
    }

    @Override
    public final void showHelp() {
        GuiResources.showHelpTopic("025");
    }

    @Override
    public void onParametersChanged() {
        super.onParametersChanged();
        this.resetPackageComboIfRemoved();
    }

    @Override
    public String[] getParamListConstraints() {
        return paramListConstraints;
    }

    @Override
    public void itemStateChanged(ItemEvent itemEvent) {
        try {
            if (itemEvent.getSource() == this.excludedPackageComboBox) {
                if (this.suppressComboEvents) {
                    return;
                }

                int indexOf = this.packageComboModel.getIndexOf(itemEvent.getItem());
                switch (indexOf) {
                    case -1:
                    case 0:
                        break;
                    case 1:
                        if (itemEvent.getStateChange() == 1) {
                            this.addParameter("*.");
                        } else {
                            this.suppressComboEvents = true;
                            this.removeParameter("*.");
                            this.suppressComboEvents = false;
                        }
                        break;
                    default:
                        String text = (String) this.packageComboModel.getElementAt(indexOf) + ".";
                        if (itemEvent.getStateChange() == 1) {
                            this.addParameter(text);
                        } else {
                            this.suppressComboEvents = true;
                            this.removeParameter(text);
                            this.suppressComboEvents = false;
                        }
                }
            } else {
                super.itemStateChanged(itemEvent);
            }
        } catch (Throwable throwable) {
            throw ZKMUtils.<RuntimeException>sneakyThrow(throwable);
        }
    }

    @Override
    public void editParameter(RenameFilterModel renameFilterModel, String text,
            DialogCallback dialogCallback1) throws ZKMException, IOException {
        switch (renameFilterModel.getParameterKind()) {
            case 1:
                this.openParameterEditor("1", text, dialogCallback1);
                break;
            case 2:
                if (renameFilterModel.isLinkedClass()) {
                    this.openParameterEditor("5", text, dialogCallback1);
                } else {
                    this.openParameterEditor("2", text, dialogCallback1);
                }
                break;
            case 3:
                this.openParameterEditor("3", text, dialogCallback1);
                break;
            case 4:
                this.openParameterEditor("4", text, dialogCallback1);
        }
    }

    @Override
    public void openParameterTypeDialog(DialogCallback dialogCallback1) {
        new ExcludeParameterTypeDialog(this, dialogCallback1);
    }

    public void resetPackageComboIfRemoved() {
        if (!this.suppressComboEvents) {
            switch (this.excludedPackageComboBox.getSelectedIndex()) {
                case -1:
                case 0:
                    break;
                case 1:
                    if (!super.paramIndexMap.containsKey("*.")) {
                        this.excludedPackageComboBox.setSelectedIndex(0);
                    }
                    break;
                default:
                    if (!super.paramIndexMap.containsKey((String) this.excludedPackageComboBox.getSelectedItem() + ".")) {
                        this.excludedPackageComboBox.setSelectedIndex(0);
                    }
            }
        }
    }

    @Override
    public String buildMainClassParameter(String text, boolean flag) {
        String text2 = null;
        if (text != null) {
            int value = text.lastIndexOf(46);
            if (value != -1) {
                text2 = text.substring(0, value + 1) + "^" + text.substring(value + 1);
            } else {
                text2 = text;
            }

            if (flag) {
                text2 = text2 + "^" + " " + ExclusionWizardDialogBase.mainMethodSignature;
            }
        }

        return text2;
    }

    @Override
    public String getMainClassParameter(ClassListEntry classListEntry) {
        if (classListEntry != null) {
            String className = classListEntry.getClassName();
            return this.buildMainClassParameter(className, classListEntry.isApplication());
        }
        return null;
    }
}
