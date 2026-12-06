package com.zelix.klassmaster.ui.component;

import com.zelix.klassmaster.ui.dialog.EscapeClosableFrame;

import javax.swing.*;
import java.awt.*;

public abstract class ListItemWrapper {
    public Object item;

    public ListItemWrapper(Object context) {
        this.item = context;
    }

    public abstract void applyRenderStyle(Component component, JList jList, boolean flag);

    public Object getItem() {
        return this.item;
    }

    @Override
    public String toString() {
        return this.item.toString();
    }

    @Override
    public int hashCode() {
        return this.item.hashCode();
    }

    @Override
    public boolean equals(Object listItemWrapper) {
        int invertedControlValue = EscapeClosableFrame.getInvertedControlValue();
        boolean flag = listItemWrapper instanceof ListItemWrapper;
        if (invertedControlValue == 0) {
            if (flag) {
                return this.item.equals(((ListItemWrapper) listItemWrapper).item);
            }

            flag = false;
        }

        return flag;
    }
}
