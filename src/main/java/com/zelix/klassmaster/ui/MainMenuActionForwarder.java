package com.zelix.klassmaster.ui;

import com.zelix.klassmaster.util.ZKMUtils;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class MainMenuActionForwarder implements ActionListener {
    public final ZKMMainWindow mainWindow;

    public MainMenuActionForwarder(ZKMMainWindow zkmMainWindow) {
        this.mainWindow = zkmMainWindow;
    }

    @Override
    public void actionPerformed(ActionEvent actionEvent) {
        try {
            this.mainWindow.handleMenuAction(actionEvent);
        } catch (Throwable throwable) {
            throw ZKMUtils.<RuntimeException>sneakyThrow(throwable);
        }
    }
}
