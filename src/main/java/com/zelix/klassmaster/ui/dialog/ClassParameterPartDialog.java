package com.zelix.klassmaster.ui.dialog;

import com.zelix.GuiResources;
import com.zelix.klassmaster.ui.component.RenameFilterModel;
import com.zelix.klassmaster.util.DialogCallback;

import javax.swing.*;

public class ClassParameterPartDialog extends ExcludeParameterDialogBase {
    public PackageNameParamPanel packagePanel;
    public ExcludeParamTabPanel classPanel;

    public ClassParameterPartDialog(JFrame jFrame, String text, RenameFilterModel renameFilterModel, int value,
            DialogCallback dialogCallback1) {
        super(jFrame, text, renameFilterModel, value, dialogCallback1);
    }

    @Override
    public final void showHelp() {
        if (super.exclusionType == 1) {
            GuiResources.showHelpTopic("028");
        } else {
            GuiResources.showHelpTopic("022");
        }
    }

    @Override
    public void buildTabs() {
        boolean flag;
        int value;
        if (super.exclusionType == 1) {
            flag = true;
            value = super.exclusionType;
        } else {
            flag = false;
            value = super.exclusionType;
        }

        int value2 = value;
        boolean flag2 = flag;
        RenameFilterModel renameFilterModel = super.filterModel;
        ClassParameterPartDialog classParameterPartDialog1 = this;
        this.packagePanel = new PackageNameParamPanel(classParameterPartDialog1, renameFilterModel, flag2, value2);
        this.classPanel = new ClassSpecifierPanel(this, super.filterModel, false, super.exclusionType);
        JTabbedPane jTabbedPane = super.tabbedPane;
        PackageNameParamPanel packageNameParamPanel1 = this.packagePanel;
        String tooltipText = GuiResources.getTooltipText("CONTAINING_PACKAGE_PART_OF_PARAM");
        PackageNameParamPanel packageNameParamPanel = packageNameParamPanel1;
        jTabbedPane.addTab("Containing package", (Icon) null, packageNameParamPanel, tooltipText);
        jTabbedPane = super.tabbedPane;
        ExcludeParamTabPanel excludeParamTabPanel1 = this.classPanel;
        String tooltipText2 = GuiResources.getTooltipText("CLASS_PART_OF_PARAM");
        ExcludeParamTabPanel excludeParamTabPanel = excludeParamTabPanel1;
        jTabbedPane.addTab("Class", (Icon) null, excludeParamTabPanel, tooltipText2);
        super.tabbedPane.setSelectedComponent(this.classPanel);
    }
}
