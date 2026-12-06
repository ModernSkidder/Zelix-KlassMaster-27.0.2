package com.zelix.klassmaster.ui;

import com.zelix.klassmaster.classfile.FieldInfo;
import com.zelix.klassmaster.classfile.hierarchy.ClassRepository;
import com.zelix.klassmaster.exceptions.InvalidEditException;
import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.ui.component.PlatformAwareJList;
import com.zelix.klassmaster.util.ListenerRegistry;

import javax.swing.*;
import java.io.IOException;

public class FieldModifierListModel extends MemberPropertiesPanel {
    public FieldModifierListModel(FieldInfo fieldInfo, ClassRepository classRepository1, ZKMMainWindow zkmMainWindow,
            ListenerRegistry listenerRegistry1) {
        super(fieldInfo, classRepository1, zkmMainWindow, listenerRegistry1);
    }

    @Override
    public void initModifierIndices() {
        super.initModifierIndices();
        super.staticIndex = 0;
        super.finalIndex = 1;
        super.volatileIndex = 2;
        super.transientIndex = 3;
    }

    @Override
    public void applyAccessFlags(int accessFlags) throws ZKMException, IOException {
        if ((accessFlags & 16) != 0 && (accessFlags & 64) != 0) {
            throw new InvalidEditException("An field cannot be final and volatile");
        }

        if (!super.memberInfo.getOwningClass().isInterface() || (accessFlags & 8) != 0 && (accessFlags & 16) != 0 && (accessFlags & 1) != 0) {
            synchronized (super.classRepository) {
                super.memberInfo.setAccessFlags(accessFlags);
            }
        } else {
            throw new InvalidEditException("Fields in Interfaces must be public, static and final");
        }
    }

    @Override
    public void renameMember(Object context) throws ZKMException, IOException {
        String text = (String) context;
        synchronized (super.classRepository) {
            super.classRepository.renameField((FieldInfo) super.memberInfo, text);
        }
    }

    @Override
    public int getRetainedFlagsMask() {
        return -224;
    }

    @Override
    public void populateModifierList(PlatformAwareJList platformAwareJList) {
        DefaultListModel defaultListModel = (DefaultListModel) platformAwareJList.getModel();
        defaultListModel.addElement("static");
        defaultListModel.addElement("final");
        defaultListModel.addElement("volatile");
        defaultListModel.addElement("transient");
    }
}
