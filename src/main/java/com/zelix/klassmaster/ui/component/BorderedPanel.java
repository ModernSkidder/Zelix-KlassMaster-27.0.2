package com.zelix.klassmaster.ui.component;

import javax.swing.*;

public class BorderedPanel extends JPanel {
    public BorderedPanel(int value, int value2) {
        this.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createEtchedBorder(), BorderFactory.createEmptyBorder(value2, value, value2, value)));
    }

    public BorderedPanel() {
        this(1, 1);
    }
}
