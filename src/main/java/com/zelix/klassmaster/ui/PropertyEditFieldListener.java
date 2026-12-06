package com.zelix.klassmaster.ui;

import com.zelix.klassmaster.ui.component.AbstractDocumentListener;

public class PropertyEditFieldListener extends AbstractDocumentListener {
    public final ConstantPoolEntryEditPanel editPanel;

    public PropertyEditFieldListener(ConstantPoolEntryEditPanel constantPoolEntryEditPanel) {
        this.editPanel = constantPoolEntryEditPanel;
    }

    @Override
    public void onDocumentChanged(Object context) {
        this.editPanel.onEditTextChanged(this.editPanel.propertyEditFld.getText());
    }
}
