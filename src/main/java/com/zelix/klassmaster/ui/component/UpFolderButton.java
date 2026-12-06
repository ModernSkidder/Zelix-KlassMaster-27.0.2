package com.zelix.klassmaster.ui.component;

import javax.swing.*;
import java.awt.*;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;

public class UpFolderButton extends JButton implements PropertyChangeListener, FileChooserComponent {
    public static String fallbackText = "Up";

    public UpFolderButton() {
        Icon icon1 = FileIconProvider.getUpFolderIcon();
        UpFolderButton upFolderButton2;
        String toolTipText;
        if (icon1 != null) {
            this.setIcon(icon1);
            upFolderButton2 = this;
            toolTipText = "Up one level";
        } else {
            this.setText(fallbackText);
            upFolderButton2 = this;
            toolTipText = "Up one level";
        }

        upFolderButton2.setToolTipText(toolTipText);
    }

    @Override
    public Insets getMargin() {
        return new Insets(1, 1, 1, 1);
    }

    @Override
    public void propertyChange(PropertyChangeEvent propertyChangeEvent) {}

    @Override
    public float getAlignmentY() {
        return 0.5F;
    }
}
