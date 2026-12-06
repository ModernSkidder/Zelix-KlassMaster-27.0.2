package com.zelix.klassmaster.ui.dialog;

import com.zelix.klassmaster.util.ZKMUtils;

import javax.swing.*;
import java.awt.event.ActionEvent;

public class EscapeKeyAction extends AbstractAction {
    public final EscapeClosableFrame frame;

    public EscapeKeyAction(EscapeClosableFrame escapeClosableFrame) {
        this.frame = escapeClosableFrame;
    }

    @Override
    public void actionPerformed(ActionEvent actionEvent) {
        try {
            if (this.frame.isEnabled()) {
                this.frame.closeFrame();
            }
        } catch (Throwable throwable) {
            throw ZKMUtils.<RuntimeException>sneakyThrow(throwable);
        }
    }
}
