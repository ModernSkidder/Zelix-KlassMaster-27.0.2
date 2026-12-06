package com.zelix.klassmaster.ui.component;

public interface SelectionChangeReceiver {
    void handleSelectionDelta(int[] values, int[] values2);

    void handleAccessSelection(int value);
}
