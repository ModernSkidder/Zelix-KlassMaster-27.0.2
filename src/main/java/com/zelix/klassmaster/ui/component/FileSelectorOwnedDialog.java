package com.zelix.klassmaster.ui.component;

import com.zelix.klassmaster.ui.dialog.EscapeClosingDialogBase;

import javax.swing.*;

public class FileSelectorOwnedDialog extends EscapeClosingDialogBase {
    public final FileSelector fileSelector;

    public FileSelectorOwnedDialog(FileSelector fileSelector1, JFrame jFrame, String text) {
        super(jFrame, text, true);
        this.fileSelector = fileSelector1;
    }
}
