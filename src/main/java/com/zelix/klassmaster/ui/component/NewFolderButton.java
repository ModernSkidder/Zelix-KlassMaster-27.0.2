package com.zelix.klassmaster.ui.component;

import javax.swing.*;
import java.awt.*;

public class NewFolderButton extends JButton {
    public static String fallbackText = "New";

    public NewFolderButton() {
        Icon icon1 = FileIconProvider.getNewFolderIcon();
        NewFolderButton newFolderButton2;
        String toolTipText;
        if (icon1 != null) {
            this.setIcon(icon1);
            newFolderButton2 = this;
            toolTipText = "New Folder";
        } else {
            this.setText(fallbackText);
            newFolderButton2 = this;
            toolTipText = "New Folder";
        }

        newFolderButton2.setToolTipText(toolTipText);
    }

    @Override
    public float getAlignmentY() {
        return 0.5F;
    }

    @Override
    public Insets getMargin() {
        return new Insets(1, 1, 1, 1);
    }
}
