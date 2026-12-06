package com.zelix.klassmaster.ui.dialog;

import com.zelix.klassmaster.util.ZKMUtils;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class MessageViewOkListener implements ActionListener {
    public final TextViewerDialog textViewerDialog;

    public MessageViewOkListener(TextViewerDialog textViewerDialog1) {
        this.textViewerDialog = textViewerDialog1;
    }

    @Override
    public void actionPerformed(ActionEvent actionEvent) {
        try {
            this.textViewerDialog.closeDialog();
        } catch (Throwable throwable) {
            throw ZKMUtils.<RuntimeException>sneakyThrow(throwable);
        }
    }
}
