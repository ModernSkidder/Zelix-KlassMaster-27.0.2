package com.zelix.klassmaster.ui.dialog;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.ui.component.SwingUtils;

import javax.swing.*;
import java.awt.*;
import java.io.IOException;

public abstract class OwnedFrameDialogBase extends EscapeClosableFrame {
    public JFrame ownerFrame;
    public boolean disablesOwner;

    public OwnedFrameDialogBase(JFrame jFrame, String text, Object context, Object context2, Object context3,
            Object context4, Object context5, Object context6) {
        this(jFrame, text, true, context, context2, context3, context4, context5, context6, null);
    }

    public OwnedFrameDialogBase(JFrame jFrame, String text, Object context) {
        this(jFrame, text, true, context, null, null, null, null, null, null);
    }

    public OwnedFrameDialogBase(JFrame jFrame, String text, Object context, Object context2, Object context3,
            Object context4) {
        this(jFrame, text, true, context, context2, context3, context4, null, null, null);
    }

    public OwnedFrameDialogBase(JFrame jFrame, String text, Object context, Object context2, Object context3,
            Object context4, Object context5) {
        this(jFrame, text, true, context, context2, context3, context4, context5, null, null);
    }

    public OwnedFrameDialogBase(JFrame jFrame, String text, boolean flag, Object context, Object context2,
            Object context3, Object context4, Object context5, Object context6, Object context7) {
        super(text);
        this.ownerFrame = jFrame;
        this.disablesOwner = true;
        jFrame.setEnabled(false);
        DialogWindowCloseListener dialogWindowCloseListener = new DialogWindowCloseListener(this);
        this.addWindowListener(dialogWindowCloseListener);
        this.buildContents(context, context2, context3, context4, context5, context6);
    }

    public OwnedFrameDialogBase(JFrame jFrame, String text, Object context, Object context2) {
        this(jFrame, text, true, context, context2, null, null, null, null, null);
    }

    public OwnedFrameDialogBase(JFrame jFrame, Object context, Object context2, Object context3, Object context4,
            Object context5) {
        this(jFrame, "Build Helper", true, context, context2, context3, context4, context5, null, null);
    }

    public OwnedFrameDialogBase(JFrame jFrame, String text, Object context, Object context2, Object context3) {
        this(jFrame, text, true, context, context2, context3, null, null, null, null);
    }

    public OwnedFrameDialogBase(JFrame jFrame, String text) {
        this(jFrame, text, true, null, null, null, null, null, null, null);
    }

    public abstract void buildContents(Object context, Object context2, Object context3, Object context4,
            Object context5, Object context6);

    @Override
    public Action createEscapeAction() {
        return new DialogEscapeAction(this);
    }

    public abstract void cancelDialog() throws ZKMException, IOException;

    public final void showCentered(boolean flag) {
        Dimension dimension = this.getSize();
        if (flag) {
            Point point = this.ownerFrame.getLocationOnScreen();
            Dimension dimension1 = this.ownerFrame.getSize();
            int value = dimension1.width / 2 - dimension.width / 2 + point.x;
            int value2 = dimension1.height / 2 - dimension.height / 2 + point.y;
            value = Math.max(0, value) + 0;
            value2 = Math.max(0, value2) + 0;
            this.setLocation(value, value2);
        } else {
            Dimension dimension2 = Toolkit.getDefaultToolkit().getScreenSize();
            int bc = dimension2.width / 2 - dimension.width / 2;
            int bd = dimension2.height / 2 - dimension.height / 2;
            bc = Math.max(0, bc) + 0;
            bd = Math.max(0, bd) + 0;
            this.setLocation(bc, bd);
        }

        SwingUtils.setVisibleOnEdt(this);
        this.toFront();
        this.focusDefaultComponent();
    }

    @Override
    public void closeFrame() throws ZKMException, IOException {
        super.closeFrame();
        if (this.disablesOwner) {
            this.ownerFrame.setEnabled(true);
            this.ownerFrame.toFront();
        }
    }

    public void focusDefaultComponent() {}

    public void showCenteredOnOwner() {
        this.showCentered(true);
    }
}
