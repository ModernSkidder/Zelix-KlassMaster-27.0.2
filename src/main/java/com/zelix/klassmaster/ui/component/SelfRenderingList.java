package com.zelix.klassmaster.ui.component;

import javax.swing.*;

public class SelfRenderingList extends PlatformAwareJList {
    public SelfRenderingList(ListModel listModel1) {
        super(listModel1);
        this.installRenderer();
    }

    public void installRenderer() {
        this.setCellRenderer(new SelfRenderingCellRenderer(this));
    }
}
