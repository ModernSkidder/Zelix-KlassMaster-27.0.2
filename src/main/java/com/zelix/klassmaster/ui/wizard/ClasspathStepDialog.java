package com.zelix.klassmaster.ui.wizard;

import com.zelix.GuiResources;
import com.zelix.UserPreferences;
import com.zelix.klassmaster.classfile.hierarchy.ZKMClasspath;
import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.ui.dialog.ClasspathDialog;
import com.zelix.klassmaster.util.DialogCallback;
import com.zelix.klassmaster.util.ZKMUtils;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.io.IOException;

public class ClasspathStepDialog extends ClasspathDialog {
    public static String buttonConstraints;

    static {
        try {
            staticInit();
        } catch (Exception exception) {
            throw new ExceptionInInitializerError(exception);
        }
    }

    public JButton previousBtn;

    public ClasspathStepDialog(JFrame jFrame, String text, ZKMClasspath zkmClasspath, String text2, String text3,
            UserPreferences userPreferences1, DialogCallback dialogCallback1) {
        super(jFrame, text, zkmClasspath, text2, "Next", text3, userPreferences1, dialogCallback1);
    }

    private static void staticInit() {
        buttonConstraints = "btnHeight=max(previousBtn.defaultHeight, okBtn.defaultHeight, cancelBtn.defaultHeight, importBtn.defaultHeight, exportBtn.defaultHeight, helpBtn.defaultHeight);btnWidth=max(previousBtn.defaultWidth, okBtn.defaultWidth, cancelBtn.defaultWidth, importBtn.defaultWidth, exportBtn.defaultWidth, helpBtn.defaultWidth);previousBtn.centerX=container.width*10/100;previousBtn.bottom=container.bottom-10;previousBtn.height=btnHeight;previousBtn.width=btnWidth;okBtn.centerX=container.width*26/100;okBtn.top=previousBtn.top;okBtn.height=btnHeight;okBtn.width=btnWidth;cancelBtn.centerX=container.width*42/100;cancelBtn.top=previousBtn.top;cancelBtn.height=btnHeight;cancelBtn.width=btnWidth;importBtn.centerX=container.width*58/100;importBtn.top=previousBtn.top;importBtn.height=btnHeight;importBtn.width=btnWidth;exportBtn.centerX=container.width*74/100;exportBtn.top=previousBtn.top;exportBtn.height=btnHeight;exportBtn.width=btnWidth;helpBtn.centerX=container.width*90/100;helpBtn.top=previousBtn.top;helpBtn.height=btnHeight;helpBtn.width=btnWidth;layout.minWidth=btnWidth * 7";
    }

    public void goPrevious() throws ZKMException, IOException {
        super.closedByButton = true;
        this.closeFrame();
        super.dialogCallback.onDialogResult_v(null, 2);
    }

    @Override
    public void actionPerformed(ActionEvent actionEvent) {
        try {
            if (actionEvent.getSource() == this.previousBtn) {
                this.goPrevious();
            } else {
                super.actionPerformed(actionEvent);
            }
        } catch (Throwable throwable) {
            throw ZKMUtils.<RuntimeException>sneakyThrow(throwable);
        }
    }

    @Override
    public void createMainButtons(String text, String toolTipText, StringBuffer stringBuffer, Container container1) {
        this.previousBtn = new JButton("Previous");
        this.previousBtn.setToolTipText(GuiResources.getTooltipText("PREVIOUS_SCREEN"));
        container1.add(this.previousBtn, "previousBtn");
        super.okBtn = new JButton(text);
        super.okBtn.setToolTipText(toolTipText);
        container1.add(super.okBtn, "okBtn");
        super.cancelBtn = new JButton("Cancel");
        super.cancelBtn.setToolTipText(GuiResources.getTooltipText("CANCEL_DIALOG"));
        container1.add(super.cancelBtn, "cancelBtn");
        super.importBtn = new JButton("Import");
        super.importBtn.setToolTipText(GuiResources.getTooltipText("IMPORT_DIALOG"));
        container1.add(super.importBtn, "importBtn");
        super.exportBtn = new JButton("Export");
        super.exportBtn.setToolTipText(GuiResources.getTooltipText("EXPORT_DIALOG"));
        container1.add(super.exportBtn, "exportBtn");
        super.helpBtn = new JButton("Help");
        super.helpBtn.setToolTipText(GuiResources.getTooltipText("SCREEN_HELP"));
        container1.add(super.helpBtn, "helpBtn");
        this.previousBtn.addKeyListener(this);
        super.okBtn.addKeyListener(this);
        super.cancelBtn.addKeyListener(this);
        super.importBtn.addKeyListener(this);
        super.helpBtn.addKeyListener(this);
        this.previousBtn.addActionListener(this);
        super.okBtn.addActionListener(this);
        super.cancelBtn.addActionListener(this);
        super.importBtn.addActionListener(this);
        super.exportBtn.addActionListener(this);
        super.helpBtn.addActionListener(this);
        stringBuffer.append(buttonConstraints);
    }

    @Override
    public void keyPressed(KeyEvent keyEvent) {
        try {
            Object source = keyEvent.getSource();
            if (keyEvent.getKeyCode() == 10) {
                if (source == this.previousBtn) {
                    this.goPrevious();
                } else {
                    super.keyPressed(keyEvent);
                }
            } else {
                super.keyPressed(keyEvent);
            }
        } catch (Throwable throwable) {
            throw ZKMUtils.<RuntimeException>sneakyThrow(throwable);
        }
    }
}
