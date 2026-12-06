package com.zelix.klassmaster.ui.dialog;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.ui.component.ConstraintLayout;
import com.zelix.klassmaster.ui.component.ZKMScrollPane;
import com.zelix.klassmaster.util.DialogCallback;

import javax.swing.*;
import java.awt.*;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.StringReader;
import java.util.Vector;

public class TextViewerDialog extends AbstractTextViewerDialog {
    public static Vector openViewers = new Vector();
    public static String[] layoutConstraints = new String[]{
            "msgLbl.top=5",
            "msgLbl.left=container.width*5/100",
            "viewArea.top=msgLbl.bottom+5",
            "viewArea.left=container.width*5/100",
            "viewArea.right=container.width*95/100",
            "viewArea.bottom=container.bottom-okBtn.defaultHeight-10",
            "okBtn.top=viewArea.bottom+5",
            "okBtn.centerX=container.width*50/100",
            "layout.minWidth=250",
            "layout.minHeight=200"
    };
    public JButton okBtn;
    public DialogCallback closeCallback;

    public TextViewerDialog(JFrame jFrame, String text, String text2, String text3, boolean flag, boolean flag2,
            boolean flag3) {
        this(jFrame, "Test trim report", "Test Trim Report...", new BufferedReader(new StringReader(text3)));
    }

    public TextViewerDialog(JFrame jFrame, String text, String text2, BufferedReader bufferedReader, boolean flag,
            boolean flag2) {
        this(jFrame, text, text2, bufferedReader);
    }

    public TextViewerDialog(JFrame jFrame, String text, String text2, BufferedReader bufferedReader, boolean flag,
            boolean flag2, boolean flag3, DialogCallback dialogCallback1) {
        super(jFrame, text, text2, bufferedReader, flag, flag2);
        openViewers.addElement(this);
        int value = openViewers.size() * 10;
        this.closeCallback = null;
        this.showCenteredWithOffset(value, value, true);
    }

    public TextViewerDialog(JFrame jFrame, String text) {
        this(jFrame, "Error", "Error while parsing the whole exclude parameter", new BufferedReader(new StringReader(text)), false, true);
    }

    public TextViewerDialog(JFrame jFrame, String text, String text2, BufferedReader bufferedReader) {
        this(jFrame, text, text2, bufferedReader, false, true, true, null);
    }

    @Override
    public void buildLayout() {
        Dimension dimension = Toolkit.getDefaultToolkit().getScreenSize();
        Container container1 = this.getContentPane();
        super.constraintLayout = new ConstraintLayout(container1);
        container1.setLayout(super.constraintLayout);
        super.messageLabel = new JLabel();
        container1.add(super.messageLabel, "msgLbl");
        super.textArea = new JTextArea();
        container1.add(new ZKMScrollPane(super.textArea), "viewArea");
        this.okBtn = new JButton("OK");
        container1.add(this.okBtn, "okBtn");
        TextViewerWindowListener textViewerWindowListener = new TextViewerWindowListener(this);
        this.addWindowListener(textViewerWindowListener);
        TextReportDialogKeyListener textReportDialogKeyListener = new TextReportDialogKeyListener(this);
        this.okBtn.addKeyListener(textReportDialogKeyListener);
        super.textArea.addKeyListener(textReportDialogKeyListener);
        MessageViewOkListener messageViewOkListener = new MessageViewOkListener(this);
        this.okBtn.addActionListener(messageViewOkListener);
        super.constraintLayout.setConstraints(layoutConstraints);
        int value = dimension.width;
        int bc = Math.min(500, value);
        int value2 = dimension.height;
        this.setSize(bc, Math.min(400, value2));
    }

    @Override
    public final void closeDialog() throws ZKMException, IOException {
        openViewers.removeElement(this);
        super.closeDialog();
        if (this.closeCallback != null) {
            this.closeCallback.onDialogCancelled();
        }
    }
}
