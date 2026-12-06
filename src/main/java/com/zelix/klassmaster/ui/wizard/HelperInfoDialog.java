package com.zelix.klassmaster.ui.wizard;

import com.zelix.GuiResources;
import com.zelix.klassmaster.KlassMaster;
import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.ui.component.BevelBorderPanel;
import com.zelix.klassmaster.ui.component.ConstraintLayout;
import com.zelix.klassmaster.ui.component.SwingUtils;
import com.zelix.klassmaster.ui.component.ZKMScrollPane;
import com.zelix.klassmaster.ui.dialog.HelperDialogMarker;
import com.zelix.klassmaster.ui.dialog.OwnedFrameDialogBase;
import com.zelix.klassmaster.util.DialogCallback;
import com.zelix.klassmaster.util.ZKMUtils;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.io.IOException;

public class HelperInfoDialog extends OwnedFrameDialogBase implements HelperDialogMarker, ActionListener, KeyListener {
    private static final long ENTER_KEY_CODE = -8975343950457995254L;
    public static String baseLayoutConstraints = "minWidth=btnWidth*3+20;mainPnl.top=0;mainPnl.left=0;mainPnl.right=container.right;mainPnl.bottom=container.bottom-btnHeight-10;btnWidth=max(previousBtn.defaultWidth, okBtn.defaultWidth, cancelBtn.defaultWidth);btnHeight=max(previousBtn.defaultHeight, okBtn.defaultHeight, cancelBtn.defaultHeight);previousBtn.width=btnWidth;previousBtn.height=btnHeight;previousBtn.top=mainPnl.bottom+5;previousBtn.centerX=container.width*16/100;okBtn.width=btnWidth;okBtn.height=btnHeight;okBtn.top=previousBtn.top;okBtn.centerX=container.width*50/100;cancelBtn.width=btnWidth;cancelBtn.height=btnHeight;cancelBtn.top=previousBtn.top;cancelBtn.centerX=container.width*84/100;";
    public BevelBorderPanel mainPnl;
    public JButton previousBtn;
    public JButton cancelBtn;
    public JEditorPane infoPane;
    public JButton okBtn;
    public boolean closedByButton;
    public JFrame parentFrame;
    public DialogCallback callback;

    public HelperInfoDialog(JFrame jFrame, String text, DialogCallback dialogCallback1) {
        super(jFrame, "Next", "Next", text, "004", 350, 250);
        this.parentFrame = jFrame;
        this.callback = dialogCallback1;
        this.showCenteredOnOwner();
        SwingUtils.requestFocusOnEdt(this.okBtn);
    }

    @Override
    public void focusDefaultComponent() {
        SwingUtils.requestFocusOnEdt(this.okBtn);
    }

    @Override
    public void cancelDialog() throws ZKMException, IOException {
        this.closedByButton = true;
        this.closeFrame();
        this.callback.onDialogCancelled();
    }

    @Override
    public void closeFrame() throws ZKMException, IOException {
        super.closeFrame();
        if (!this.closedByButton) {
            this.callback.onDialogCancelled();
        }
    }

    public void goNext() throws ZKMException, IOException {
        this.closedByButton = true;
        this.closeFrame();
        this.callback.onDialogResult(1);
    }

    public void goPrevious() throws ZKMException, IOException {
        this.closedByButton = true;
        this.closeFrame();
        this.callback.onDialogResult(2);
    }

    @Override
    public void keyReleased(KeyEvent keyEvent) {}

    @Override
    public void keyPressed(KeyEvent keyEvent) {
        try {
            if (keyEvent.getKeyCode() == (int) ENTER_KEY_CODE) {
                if (keyEvent.getSource() == this.previousBtn) {
                    this.goPrevious();
                } else if (keyEvent.getSource() == this.okBtn) {
                    this.goNext();
                } else if (keyEvent.getSource() == this.cancelBtn) {
                    this.cancelDialog();
                }
            }
        } catch (Throwable throwable) {
            throw ZKMUtils.<RuntimeException>sneakyThrow(throwable);
        }
    }

    @Override
    public void keyTyped(KeyEvent keyEvent) {}

    public void loadInfoPage(String text) {
        this.mainPnl.setLayout(new BorderLayout());
        this.infoPane = null;
        this.infoPane = new JEditorPane();
        this.infoPane.setEditable(false);

        BevelBorderPanel bevelBorderPanel;
        label15:
        {
            try {
                this.infoPane.setPage(GuiResources.getHelpTopicUrl(text));
            } catch (IOException iOException) {
                this.infoPane.setText(iOException.toString() + " : " + text);
                bevelBorderPanel = this.mainPnl;
                break label15;
            }

            bevelBorderPanel = this.mainPnl;
        }

        bevelBorderPanel.add(new ZKMScrollPane(this.infoPane), "Center");
    }

    @Override
    public void buildContents(Object context, Object context2, Object context3, Object integer, Object integer2,
            Object context4) {
        String text = (String) context;
        String toolTipText = (String) context2;
        String text2 = (String) context3;
        int value = (Integer) integer;
        int value2 = (Integer) integer2;
        Container container1 = this.getContentPane();
        ConstraintLayout constraintLayout1 = new ConstraintLayout(container1);
        container1.setLayout(constraintLayout1);
        this.previousBtn = new JButton("Previous");
        this.previousBtn.setToolTipText(GuiResources.getTooltipText("PREVIOUS_SCREEN"));
        this.okBtn = new JButton(text);
        this.okBtn.setToolTipText(toolTipText);
        this.cancelBtn = new JButton("Cancel");
        this.cancelBtn.setToolTipText(GuiResources.getTooltipText("CANCEL_DIALOG"));
        this.previousBtn.addActionListener(this);
        this.okBtn.addActionListener(this);
        this.cancelBtn.addActionListener(this);
        this.previousBtn.addKeyListener(this);
        this.okBtn.addKeyListener(this);
        this.cancelBtn.addKeyListener(this);
        container1.add(this.previousBtn, "previousBtn");
        container1.add(this.okBtn, "okBtn");
        container1.add(this.cancelBtn, "cancelBtn");
        this.mainPnl = new BevelBorderPanel(false);
        container1.add(this.mainPnl, "mainPnl");
        constraintLayout1.parseConstraints(baseLayoutConstraints + "layout.minWidth=minWidth;layout.width=max(minWidth," + value + ");layout.height=" + value2 + ";");
        this.loadInfoPage(text2);
        this.setIconImage(KlassMaster.getLogoImage(this));
        SwingUtils.packOnEdt(this);
    }

    @Override
    public void actionPerformed(ActionEvent actionEvent) {
        try {
            Object source = actionEvent.getSource();
            if (source == this.previousBtn) {
                this.goPrevious();
            } else if (source == this.okBtn) {
                this.goNext();
            } else if (source == this.cancelBtn) {
                this.cancelDialog();
            }
        } catch (Throwable throwable) {
            throw ZKMUtils.<RuntimeException>sneakyThrow(throwable);
        }
    }
}
