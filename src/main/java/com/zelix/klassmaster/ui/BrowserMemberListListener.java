package com.zelix.klassmaster.ui;

import com.zelix.klassmaster.classfile.MemberInfo;
import com.zelix.klassmaster.ui.component.MemberListNode;
import com.zelix.klassmaster.util.ZKMUtils;

import javax.swing.*;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;

public class BrowserMemberListListener implements ListSelectionListener {
    public ZKMMainWindow mainWindow;
    public MemberListNode memberListNode;

    public BrowserMemberListListener(MemberListNode memberListNode1, ZKMMainWindow zkmMainWindow) {
        this.mainWindow = zkmMainWindow;
        this.memberListNode = memberListNode1;
    }

    @Override
    public void valueChanged(ListSelectionEvent listSelectionEvent) {
        try {
            if (!listSelectionEvent.getValueIsAdjusting()) {
                int selectedIndex = ((JList) listSelectionEvent.getSource()).getSelectedIndex();
                if (selectedIndex > -1) {
                    MemberInfo memberInfo1 = this.memberListNode.getMember(selectedIndex);
                    this.mainWindow.showMemberProperties(memberInfo1);
                }
            }
        } catch (Throwable throwable) {
            throw ZKMUtils.<RuntimeException>sneakyThrow(throwable);
        }
    }
}
