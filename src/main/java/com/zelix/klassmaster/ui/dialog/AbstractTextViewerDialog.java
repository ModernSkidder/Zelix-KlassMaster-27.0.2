package com.zelix.klassmaster.ui.dialog;

import com.zelix.klassmaster.ui.component.ConstraintLayout;

import javax.swing.*;
import java.io.BufferedReader;
import java.io.IOException;

public abstract class AbstractTextViewerDialog extends EscapeClosingDialogBase {
    public static final String TRUNCATED_NOTICE = EscapeClosingDialogBase.LINE_SEPARATOR
            + EscapeClosingDialogBase.LINE_SEPARATOR
            + "Only the first "
            + 512000
            + " bytes shown";
    public JTextArea textArea;
    public JLabel messageLabel;
    public ConstraintLayout constraintLayout;
    public BufferedReader reader;

    public AbstractTextViewerDialog(JFrame jFrame, String text, String text2, BufferedReader bufferedReader,
            boolean editable, boolean flag) {
        super(jFrame, text, flag);
        this.buildLayout();
        this.messageLabel.setText(text2);
        this.reader = bufferedReader;
        String text3 = null;
        StringBuffer stringBuffer = new StringBuffer();
        this.textArea.setEditable(editable);
        int index = 0;
        if (bufferedReader != null) {
            try {
                for (text3 = bufferedReader.readLine(); text3 != null && index < 512000; text3 = bufferedReader.readLine()) {
                    index += text3.length();
                    stringBuffer.append(text3 + EscapeClosingDialogBase.LINE_SEPARATOR);
                }
            } catch (IOException iOException1) {} finally {
                try {
                    bufferedReader.close();
                } catch (IOException iOException) {}
            }
        }

        JTextArea jTextArea;
        if (text3 != null) {
            stringBuffer.append(TRUNCATED_NOTICE);
            jTextArea = this.textArea;
        } else {
            jTextArea = this.textArea;
        }

        jTextArea.setText(stringBuffer.toString());
        this.textArea.setCaretPosition(0);
    }

    public abstract void buildLayout();
}
