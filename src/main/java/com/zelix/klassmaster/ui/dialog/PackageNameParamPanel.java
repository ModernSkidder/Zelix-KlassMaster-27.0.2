package com.zelix.klassmaster.ui.dialog;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.ui.component.ConstraintLayout;
import com.zelix.klassmaster.ui.component.RenameFilterModel;
import com.zelix.klassmaster.util.ZKMUtils;

import javax.swing.*;
import java.awt.event.*;
import java.io.IOException;

public class PackageNameParamPanel extends ExcludeParamTabPanel implements FocusListener, ActionListener, ItemListener {
    public static String baseConstraints = "layout.height=nameFld.defaultHeight*8;nameLbl.centerY=nameFld.centerY;nameLbl.left=5;nameFld.left=nameLbl.right+5;nameFld.top=5;nameFld.right=container.right-5;hintLbl.left=5;hintLbl.bottom=container.bottom-5;hintLbl.right=container.right-5;";
    public static String higherLevelChkConstraints = "higherLevelExcludeChk.left=nameLbl.left;higherLevelExcludeChk.top = nameLbl.bottom+5";
    public JCheckBox higherLevelExcludeChk;
    public boolean showHigherLevelOption;

    public PackageNameParamPanel(JFrame jFrame, RenameFilterModel renameFilterModel, boolean showHigherLevelOption,
            int value) {
        super(jFrame, renameFilterModel, value);
        this.showHigherLevelOption = showHigherLevelOption;
        this.buildPanel();
    }

    @Override
    public void actionPerformed(ActionEvent actionEvent) {
        try {
            Object source = actionEvent.getSource();
            this.commitFieldValue(source);
        } catch (Throwable throwable) {
            throw ZKMUtils.<RuntimeException>sneakyThrow(throwable);
        }
    }

    public void commitFieldValue(Object context) throws ZKMException, IOException {
        if (context == super.nameField) {
            String text = super.nameField.getText().trim();
            if (super.filterModel.getParameterKind() == 1 && text.length() == 0) {
                super.nameField.setText(super.filterModel.getPackagePattern());
                MessageBoxDialog.showMessageLater(super.ownerFrame, "Package name must be entered. Field restored.");
            } else if (!text.startsWith("!") && text.indexOf("(") == -1 && text.indexOf(")") == -1) {
                RenameFilterModel renameFilterModel;
                if (text.endsWith("^")) {
                    text = text.substring(0, text.length() - 1).trim();
                    super.nameField.setText(text);
                    renameFilterModel = super.filterModel;
                } else {
                    renameFilterModel = super.filterModel;
                }

                renameFilterModel.setPackagePattern(text);
            } else {
                super.nameField.setText(super.filterModel.getPackagePattern());
                MessageBoxDialog.showMessageLater(super.ownerFrame, "Package name must be a simple package name. Field restored.");
            }
        }
    }

    @Override
    public void focusGained(FocusEvent focusEvent) {
        if (focusEvent.getSource() == super.nameField) {
            super.hintLabel.setText("Enter name of the package. May contain the \"*\" wildcard.");
        }
    }

    @Override
    public void focusLost(FocusEvent focusEvent) {
        try {
            super.hintLabel.setText(" ");
            Object source = focusEvent.getSource();
            this.commitFieldValue(source);
        } catch (Throwable throwable) {
            throw ZKMUtils.<RuntimeException>sneakyThrow(throwable);
        }
    }

    @Override
    public void buildPanel() {
        ConstraintLayout constraintLayout1 = new ConstraintLayout(this);
        this.setLayout(constraintLayout1);
        JLabel jLabel = new JLabel("Name:", 2);
        super.nameField = new JTextField();
        StringBuffer stringBuffer = new StringBuffer(baseConstraints);
        if (this.showHigherLevelOption) {
            switch (super.exclusionType) {
                case 1:
                    this.higherLevelExcludeChk = new JCheckBox("Exclude package name as well", super.filterModel.isExcludeContainingPackage());
                    break;
                case 2:
                    this.higherLevelExcludeChk = new JCheckBox("Exclude package as well", super.filterModel.isExcludeContainingPackage());
            }

            this.higherLevelExcludeChk.addItemListener(this);
            this.add(this.higherLevelExcludeChk, "higherLevelExcludeChk");
            stringBuffer.append(higherLevelChkConstraints);
        }

        super.hintLabel = new JLabel(" ");
        this.add(jLabel, "nameLbl");
        this.add(super.nameField, "nameFld");
        this.add(super.hintLabel, "hintLbl");
        constraintLayout1.parseConstraints(stringBuffer.toString());
        super.nameField.setText(super.filterModel.getPackagePattern());
        super.nameField.addFocusListener(this);
        super.nameField.addActionListener(this);
    }

    @Override
    public void itemStateChanged(ItemEvent itemEvent) {
        try {
            if (itemEvent.getStateChange() == 1) {
                super.filterModel.setExcludeContainingPackage(true);
            } else {
                super.filterModel.setExcludeContainingPackage(false);
            }
        } catch (Throwable throwable) {
            throw ZKMUtils.<RuntimeException>sneakyThrow(throwable);
        }
    }
}
