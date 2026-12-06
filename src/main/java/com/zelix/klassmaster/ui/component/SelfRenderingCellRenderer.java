package com.zelix.klassmaster.ui.component;

import javax.swing.*;
import java.awt.*;

public class SelfRenderingCellRenderer extends DefaultListCellRenderer {
    public final SelfRenderingList list;

    public SelfRenderingCellRenderer(SelfRenderingList selfRenderingList) {
        this.list = selfRenderingList;
    }

    @Override
    public Component getListCellRendererComponent(JList jList, Object listItemWrapper, int value, boolean flag,
            boolean flag2) {
        super.getListCellRendererComponent(jList, listItemWrapper, value, flag, flag2);
        ((ListItemWrapper) listItemWrapper).applyRenderStyle(this, jList, flag);
        return this;
    }
}
