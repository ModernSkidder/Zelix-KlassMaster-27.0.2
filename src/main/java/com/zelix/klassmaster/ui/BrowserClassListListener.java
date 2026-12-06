package com.zelix.klassmaster.ui;

import com.zelix.klassmaster.ui.component.PlatformAwareJList;
import com.zelix.klassmaster.util.ZKMUtils;

import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class BrowserClassListListener implements ActionListener, ListSelectionListener {
    public ZKMMainWindow mainWindow;

    public BrowserClassListListener(ZKMMainWindow zkmMainWindow) {
        this.mainWindow = zkmMainWindow;
    }

    @Override
    public void actionPerformed(ActionEvent actionEvent) {}

    @Override
    public void valueChanged(ListSelectionEvent listSelectionEvent) {
        try {
            PlatformAwareJList platformAwareJList = (PlatformAwareJList) listSelectionEvent.getSource();
            if (!listSelectionEvent.getValueIsAdjusting()) {
                int selectedIndex = platformAwareJList.getSelectedIndex();
                if (selectedIndex > -1) {
                    this.mainWindow.selectClass(selectedIndex);
                }
            }
        } catch (Throwable throwable) {
            throw ZKMUtils.<RuntimeException>sneakyThrow(throwable);
        }
    }
}
