package com.zelix.klassmaster.ui.dialog;

import com.zelix.klassmaster.ui.component.DisableableListItem;
import com.zelix.klassmaster.util.ZKMUtils;

import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;

public class ExclusionListSelectionListener implements ListSelectionListener {
    public final ParameterListDialog dialog;

    public ExclusionListSelectionListener(ParameterListDialog parameterListDialog1) {
        this.dialog = parameterListDialog1;
    }

    @Override
    public void valueChanged(ListSelectionEvent listSelectionEvent) {
        try {
            if (!this.dialog.removingItem) {
                if (this.dialog.paramList.getSelectedIndex() > -1) {
                    DisableableListItem disableableListItem = (DisableableListItem) this.dialog.paramList.getSelectedValue();
                    if (!disableableListItem.isDisabled()) {
                        this.dialog.mainModifyBtn.setEnabled(true);
                        this.dialog.mainDeleteBtn.setEnabled(true);
                    } else {
                        this.dialog.mainModifyBtn.setEnabled(false);
                        this.dialog.mainDeleteBtn.setEnabled(false);
                    }

                    String text = (String) disableableListItem.getItem();
                    String text2 = this.dialog.parseParameter(text).buildDescription(this.dialog.paramKind);
                    this.dialog.explanationArea.setText(text2);
                    this.dialog.explanationArea.setCaretPosition(0);
                }
            }
        } catch (Throwable throwable) {
            throw ZKMUtils.<RuntimeException>sneakyThrow(throwable);
        }
    }
}
