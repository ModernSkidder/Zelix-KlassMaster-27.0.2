package com.zelix.klassmaster.ui.component;

import java.awt.*;

public class FocusRequestRunnable implements Runnable {
    public final Component targetComponent;

    public FocusRequestRunnable(Component component) {
        this.targetComponent = component;
    }

    @Override
    public void run() {
        SwingUtils.requestFocusNow(this.targetComponent);
    }
}
