package com.zelix.klassmaster.ui.dialog;

import com.zelix.klassmaster.changelog.StackTraceTranslateException;
import com.zelix.klassmaster.util.ZKMUtils;

import javax.swing.*;

public class StackTraceTranslateThread extends Thread {
    public final StackTraceTranslateDialog translateDialog;
    public String translatedTrace;
    public Runnable doneRunnable;

    public StackTraceTranslateThread(StackTraceTranslateDialog stackTraceTranslateDialog) {
        this.translateDialog = stackTraceTranslateDialog;
        this.doneRunnable = new TranslationDoneRunnable(this);
    }

    @Override
    public void run() {
        try {
            Runnable runnable;
            label16:
            {
                try {
                    this.translatedTrace = this.translateDialog
                            .translator
                            .translate(this.translateDialog.traceArea.getText(), this.translateDialog.useBytecodeChk.isSelected());
                } catch (StackTraceTranslateException stackTraceTranslateException) {
                    this.translatedTrace = stackTraceTranslateException.getMessage();
                    runnable = this.doneRunnable;
                    break label16;
                }

                runnable = this.doneRunnable;
            }

            SwingUtilities.invokeLater(runnable);
        } catch (Throwable throwable) {
            throw ZKMUtils.<RuntimeException>sneakyThrow(throwable);
        }
    }
}
