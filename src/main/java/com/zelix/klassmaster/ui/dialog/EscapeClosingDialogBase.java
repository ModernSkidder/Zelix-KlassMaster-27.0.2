package com.zelix.klassmaster.ui.dialog;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.ui.component.SwingUtils;

import javax.swing.*;
import java.awt.*;
import java.io.IOException;

public abstract class EscapeClosingDialogBase extends JDialog {
    public static final String LINE_SEPARATOR = SwingUtils.LINE_SEPARATOR;
    public JFrame ownerFrame_JFrame;

    public EscapeClosingDialogBase(JFrame jFrame, String text, boolean flag) {
        super(jFrame, text, flag);
        this.ownerFrame_JFrame = jFrame;
        DialogCloseListener dialogCloseListener = new DialogCloseListener(this);
        this.addWindowListener(dialogCloseListener);
    }

    @Override
    public JRootPane createRootPane() {
        JRootPane jRootPane = new JRootPane();
        KeyStroke keyStroke = KeyStroke.getKeyStroke("ESCAPE");
        Action action = this.createEscapeAction();
        jRootPane.getInputMap(2).put(keyStroke, "ESCAPE");
        jRootPane.getActionMap().put("ESCAPE", action);
        return jRootPane;
    }

    public final void showCentered() {
        this.showCenteredWithOffset(0, 0, false);
    }

    public final void showCenteredWithOffset(int value, int value2, boolean flag) {
        label17:
        {
            Dimension dimension = this.getSize();
            Toolkit toolkit;
            if (flag) {
                if (this.ownerFrame_JFrame.isVisible()) {
                    Point point = this.ownerFrame_JFrame.getLocationOnScreen();
                    Dimension dimension1 = this.ownerFrame_JFrame.getSize();
                    int bc = dimension1.width / 2 - dimension.width / 2 + point.x;
                    int bd = dimension1.height / 2 - dimension.height / 2 + point.y;
                    bc = Math.max(0, bc) + value;
                    bd = Math.max(0, bd) + value2;
                    this.setLocation(bc, bd);
                    break label17;
                }

                toolkit = Toolkit.getDefaultToolkit();
            } else {
                toolkit = Toolkit.getDefaultToolkit();
            }

            Dimension dimension2 = toolkit.getScreenSize();
            int be = dimension2.width / 2 - dimension.width / 2;
            int bf = dimension2.height / 2 - dimension.height / 2;
            be = Math.max(0, be) + value;
            bf = Math.max(0, bf) + value2;
            this.setLocation(be, bf);
        }

        SwingUtils.setVisibleOnEdt(this);
    }

    public final void showCenteredOnOwner() {
        this.showCenteredWithOffset(0, 0, true);
    }

    public Action createEscapeAction() {
        return new EscapeCloseAction(this);
    }

    public void closeDialog() throws ZKMException, IOException {
        this.setVisible(false);
        this.dispose();
    }
}
