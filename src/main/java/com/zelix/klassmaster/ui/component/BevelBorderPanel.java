package com.zelix.klassmaster.ui.component;

import javax.swing.*;

public class BevelBorderPanel extends ObservingPanel {
    public BevelBorderPanel(boolean flag) {
        if (flag) {
            this.setBorder(BorderFactory.createRaisedBevelBorder());
        } else {
            this.setBorder(BorderFactory.createLoweredBevelBorder());
        }
    }

    @Override
    public void removeAll() {
        super.removeAll();
        this.repaint();
    }
}
