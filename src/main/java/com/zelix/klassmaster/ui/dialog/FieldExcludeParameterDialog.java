package com.zelix.klassmaster.ui.dialog;

import com.zelix.GuiResources;
import com.zelix.klassmaster.ui.component.RenameFilterModel;
import com.zelix.klassmaster.util.DialogCallback;

import javax.swing.*;

public class FieldExcludeParameterDialog extends ExcludeParameterDialogBase {
    public PackageNameParamPanel packagePanel;
    public ExcludeParamTabPanel classPanel;
    public FieldSpecifierPanel fieldPanel;

    public FieldExcludeParameterDialog(JFrame jFrame, String text, RenameFilterModel renameFilterModel, int value,
            DialogCallback dialogCallback1) {
        super(jFrame, text, renameFilterModel, value, dialogCallback1);
    }

    @Override
    public final void showHelp() {
        if (super.exclusionType == 1) {
            GuiResources.showHelpTopic("029");
        } else if (super.exclusionType == 2) {
            GuiResources.showHelpTopic("023");
        } else if (super.exclusionType == 3) {
            GuiResources.showHelpTopic("043");
        }
    }

    @Override
    public void buildTabs() {
        boolean flag;
        int bd;
        if (super.exclusionType == 1) {
            flag = true;
            bd = super.exclusionType;
        } else {
            flag = false;
            bd = super.exclusionType;
        }

        int value = bd;
        boolean flag2 = flag;
        RenameFilterModel renameFilterModel = super.filterModel;
        FieldExcludeParameterDialog fieldExcludeParameterDialog1 = this;
        int value2 = value;
        boolean flag3 = flag2;
        RenameFilterModel renameFilterModel1 = renameFilterModel;
        FieldExcludeParameterDialog fieldExcludeParameterDialog2 = fieldExcludeParameterDialog1;
        this.packagePanel = new PackageNameParamPanel(fieldExcludeParameterDialog2, renameFilterModel1, flag3, value2);
        if (super.exclusionType != 3) {
            flag = true;
            bd = super.exclusionType;
        } else {
            flag = false;
            bd = super.exclusionType;
        }

        value = bd;
        flag2 = flag;
        renameFilterModel = super.filterModel;
        fieldExcludeParameterDialog1 = this;
        int bc = value;
        boolean flag4 = flag2;
        RenameFilterModel renameFilterModel2 = renameFilterModel;
        FieldExcludeParameterDialog fieldExcludeParameterDialog3 = fieldExcludeParameterDialog1;
        this.classPanel = new ClassSpecifierPanel(fieldExcludeParameterDialog3, renameFilterModel2, flag4, bc);
        this.fieldPanel = new FieldSpecifierPanel(this, super.filterModel, super.exclusionType);
        JTabbedPane jTabbedPane = super.tabbedPane;
        PackageNameParamPanel packageNameParamPanel1 = this.packagePanel;
        String tooltipText = GuiResources.getTooltipText("CONTAINING_PACKAGE_PART_OF_PARAM");
        PackageNameParamPanel packageNameParamPanel = packageNameParamPanel1;
        jTabbedPane.addTab("Containing package", (Icon) null, packageNameParamPanel, tooltipText);
        jTabbedPane = super.tabbedPane;
        ExcludeParamTabPanel excludeParamTabPanel1 = this.classPanel;
        String tooltipText2 = GuiResources.getTooltipText("CONTAINING_CLASS_PART_OF_PARAM");
        ExcludeParamTabPanel excludeParamTabPanel = excludeParamTabPanel1;
        jTabbedPane.addTab("Containing class", (Icon) null, excludeParamTabPanel, tooltipText2);
        jTabbedPane = super.tabbedPane;
        FieldSpecifierPanel fieldSpecifierPanel1 = this.fieldPanel;
        String tooltipText3 = GuiResources.getTooltipText("FIELD_PART_OF_PARAM");
        FieldSpecifierPanel fieldSpecifierPanel = fieldSpecifierPanel1;
        jTabbedPane.addTab("Field", (Icon) null, fieldSpecifierPanel, tooltipText3);
        super.tabbedPane.setSelectedComponent(this.fieldPanel);
    }
}
