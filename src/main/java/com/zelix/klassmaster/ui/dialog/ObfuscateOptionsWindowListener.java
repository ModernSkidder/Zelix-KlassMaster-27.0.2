package com.zelix.klassmaster.ui.dialog;

import com.zelix.klassmaster.util.ZKMUtils;

import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public class ObfuscateOptionsWindowListener extends WindowAdapter {
    public final ObfuscateOptionsDialogBase obfuscateOptionsDialog;

    public ObfuscateOptionsWindowListener(ObfuscateOptionsDialogBase obfuscateOptionsDialogBase) {
        this.obfuscateOptionsDialog = obfuscateOptionsDialogBase;
    }

    @Override
    public void windowClosing(WindowEvent windowEvent) {
        try {
            this.obfuscateOptionsDialog.closeFrame();
            this.obfuscateOptionsDialog.callback.onDialogCancelled();
        } catch (Throwable throwable) {
            throw ZKMUtils.<RuntimeException>sneakyThrow(throwable);
        }
    }
}
