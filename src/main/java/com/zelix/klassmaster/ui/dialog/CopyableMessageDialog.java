package com.zelix.klassmaster.ui.dialog;

import com.zelix.GuiResources;
import com.zelix.klassmaster.ui.component.ConstraintLayout;
import com.zelix.klassmaster.ui.component.SwingUtils;
import com.zelix.klassmaster.ui.component.ZKMScrollPane;
import com.zelix.klassmaster.util.ZKMStringUtils;

import javax.swing.*;
import java.awt.*;
import java.lang.reflect.InvocationTargetException;

public class CopyableMessageDialog extends EscapeClosableDialog {
    public static final String LINE_SEPARATOR = SwingUtils.LINE_SEPARATOR;
    public static String[] layoutSpec = new String[]{
            "msgLbl.top=5",
            "msgLbl.left=5",
            "msgPane.left=5",
            "msgPane.right=container.right-5",
            "msgPane.top=msgLbl.bottom+5",
            "msgPane.bottom=container.bottom-okBtn.defaultHeight-10",
            "btnWidth=max(okBtn.defaultWidth, copyBtn.defaultWidth)",
            "btnHeight=max(okBtn.defaultHeight, copyBtn.defaultHeight)",
            "okBtn.right=container.width*50/100-10",
            "okBtn.bottom=container.bottom-5",
            "okBtn.width=btnWidth",
            "okBtn.height=btnHeight",
            "copyBtn.left=container.width*50/100+10",
            "copyBtn.bottom=okBtn.bottom",
            "copyBtn.width=btnWidth",
            "copyBtn.height=btnHeight"
    };
    public JLabel msgLbl;
    public JEditorPane messagePane;
    public JButton okBtn;
    public JButton copyBtn;

    public CopyableMessageDialog(JFrame jFrame, String text, String text2, String text3) {
        super(jFrame, text);
        if (jFrame.isVisible()) {
            Container container1 = this.getContentPane();
            ConstraintLayout constraintLayout1 = new ConstraintLayout(container1);
            container1.setLayout(constraintLayout1);
            this.msgLbl = new JLabel(text2);
            text3 = ZKMStringUtils.replaceAll(text3, "<", "&LT;");
            text3 = ZKMStringUtils.replaceAll(text3, ">", "&GT;");
            text3 = ZKMStringUtils.replaceAll(text3, LINE_SEPARATOR, "<br>");
            this.messagePane = new JEditorPane();
            this.messagePane.setEditable(false);
            SwingUtils.setHtmlTextOnEdt(this.messagePane, text3);
            container1.add(this.msgLbl, "msgLbl");
            container1.add(new ZKMScrollPane(this.messagePane), "msgPane");
            this.okBtn = new JButton("OK");
            container1.add(this.okBtn, "okBtn");
            this.copyBtn = new JButton("Copy");
            container1.add(this.copyBtn, "copyBtn");
            this.copyBtn.setToolTipText(GuiResources.getTooltipText("COPY_TEXT"));
            constraintLayout1.setConstraints(layoutSpec);
            this.setSize(400, 300);
            CopyableMessageWindowListener copyableMessageWindowListener = new CopyableMessageWindowListener(this);
            this.addWindowListener(copyableMessageWindowListener);
            MessageDialogKeyListener messageDialogKeyListener = new MessageDialogKeyListener(this);
            this.okBtn.addKeyListener(messageDialogKeyListener);
            this.copyBtn.addKeyListener(messageDialogKeyListener);
            CopyableMessageButtonListener copyableMessageButtonListener = new CopyableMessageButtonListener(this);
            this.okBtn.addActionListener(copyableMessageButtonListener);
            this.copyBtn.addActionListener(copyableMessageButtonListener);
            Dimension dimension = this.getSize();
            Point point = jFrame.getLocationOnScreen();
            Dimension dimension1 = jFrame.getSize();
            int value = dimension1.width / 2 - dimension.width / 2 + point.x;
            int value2 = dimension1.height / 2 - dimension.height / 2 + point.y;
            value = Math.max(0, value);
            value2 = Math.max(0, value2);
            this.setLocation(value, value2);
            SwingUtils.setVisibleOnEdt(this);
        }
    }

    public static void showMessage(JFrame jFrame, String text, String text2, String text3) {
        ShowMessageDialogTask showMessageDialogTask = new ShowMessageDialogTask(jFrame, text, text2, text3);
        if (!SwingUtilities.isEventDispatchThread()) {
            try {
                SwingUtilities.invokeAndWait(showMessageDialogTask);
            } catch (InterruptedException interruptedException) {} catch (InvocationTargetException invocationTargetException) {}
        } else {
            new CopyableMessageDialog(jFrame, text, text2, text3);
        }
    }

    public void copyMessageToClipboard() {
        this.messagePane.selectAll();
        this.messagePane.copy();
    }

    @Override
    public void closeDialog() {
        this.setVisible(false);
        this.dispose();
    }
}
