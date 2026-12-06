package com.zelix.klassmaster.ui.dialog;

import com.zelix.klassmaster.proguard.ProGuardInputTranslator;
import com.zelix.klassmaster.util.ZKMUtils;

import javax.swing.*;
import java.util.Properties;

public class ProGuardTranslateThread extends Thread {
    public final ProGuardTranslateDialog translateDialog;
    public String translatedScript;
    public Runnable resultUpdater;

    public ProGuardTranslateThread(ProGuardTranslateDialog proGuardTranslateDialog) {
        this.translateDialog = proGuardTranslateDialog;
        this.resultUpdater = new ProGuardTranslateResultUpdater(this);
    }

    @Override
    public void run() {
        try {
            this.translatedScript = ProGuardInputTranslator.translateToZkmScript(this.translateDialog.proGuardArea.getText(), (Properties) null);
            SwingUtilities.invokeLater(this.resultUpdater);
        } catch (Throwable throwable) {
            throw ZKMUtils.<RuntimeException>sneakyThrow(throwable);
        }
    }
}
