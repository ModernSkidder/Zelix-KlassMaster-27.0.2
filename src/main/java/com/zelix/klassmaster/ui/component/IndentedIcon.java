package com.zelix.klassmaster.ui.component;

import javax.swing.*;
import java.awt.*;

public class IndentedIcon implements Icon {
    public Icon icon = null;
    public int indentLevel = 0;

    @Override
    public int getIconWidth() {
        return this.icon == null ? 0 : this.icon.getIconWidth() + this.indentLevel * 10;
    }

    @Override
    public void paintIcon(Component component, Graphics graphics, int value, int value2) {
        if (this.icon != null) {
            this.icon.paintIcon(component, graphics, value + this.indentLevel * 10, value2);
        }
    }

    @Override
    public int getIconHeight() {
        return this.icon == null ? 0 : this.icon.getIconHeight();
    }
}
