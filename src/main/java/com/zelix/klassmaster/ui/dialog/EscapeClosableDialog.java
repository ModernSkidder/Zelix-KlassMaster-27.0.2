package com.zelix.klassmaster.ui.dialog;

import javax.swing.*;
import java.awt.*;

public abstract class EscapeClosableDialog extends JDialog {
    public EscapeClosableDialog(Frame frame1, String text) {
        super(frame1, text, true);
    }

    public Action createEscapeAction() {
        return new EscapeDialogCancelAction(this);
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

    public abstract void closeDialog();
}
