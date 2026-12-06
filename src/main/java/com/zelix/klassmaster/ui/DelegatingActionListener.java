package com.zelix.klassmaster.ui;

import com.zelix.klassmaster.util.ZKMUtils;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class DelegatingActionListener implements ActionListener {
    public PropertyEditListener editListener;

    public DelegatingActionListener(PropertyEditListener propertyEditListener) {
        this.editListener = propertyEditListener;
    }

    @Override
    public void actionPerformed(ActionEvent actionEvent) {
        try {
            this.editListener.onEditAction(actionEvent);
        } catch (Throwable throwable) {
            throw ZKMUtils.<RuntimeException>sneakyThrow(throwable);
        }
    }
}
