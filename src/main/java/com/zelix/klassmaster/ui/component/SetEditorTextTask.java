package com.zelix.klassmaster.ui.component;

import javax.swing.*;

public class SetEditorTextTask implements Runnable {
    public final JEditorPane editorPane;
    public final String text;

    public SetEditorTextTask(JEditorPane jEditorPane, String text2) {
        this.editorPane = jEditorPane;
        this.text = text2;
    }

    @Override
    public void run() {
        SwingUtils.applyHtmlText(this.editorPane, this.text);
    }
}
