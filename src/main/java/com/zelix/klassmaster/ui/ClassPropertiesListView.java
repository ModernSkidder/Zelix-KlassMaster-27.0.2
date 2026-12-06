package com.zelix.klassmaster.ui;

import com.zelix.klassmaster.classfile.ProgramClass;
import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.ui.component.*;
import com.zelix.klassmaster.util.NodeVisitor;
import com.zelix.klassmaster.util.ObservableModel;
import com.zelix.klassmaster.util.VisitableNode;

import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.util.Enumeration;

public class ClassPropertiesListView implements NodeVisitor, EdtCallback {
    public Object lastSelectedNode;
    public SelectionHolder selectionHolder;
    public PlatformAwareJList propertiesList;
    public DefaultListModel listModel;

    public ClassPropertiesListView(SelectionHolder selectionHolder1, PlatformAwareJList platformAwareJList) {
        this.selectionHolder = selectionHolder1;
        this.propertiesList = platformAwareJList;
        this.listModel = (DefaultListModel) platformAwareJList.getModel();
        this.listModel.addElement("no properties available");
        this.propertiesList.setEnabled(false);
        selectionHolder1.addObserver(this);
        this.relayoutList();
    }

    @Override
    public void handleObservedChange(ObservableModel observableModel1, Object edtCallbackInvoker,
            Object edtCallbackInvoker2, Object edtCallbackInvoker3) throws ZKMException, IOException {
        new EdtCallbackInvoker(this, observableModel1, edtCallbackInvoker, edtCallbackInvoker2, edtCallbackInvoker3);
    }

    @Override
    public void handleChangeOnEdt(Object selectionHolder2, Object context, Object context2,
            Object context3) throws ZKMException, IOException {
        VisitableNode visitableNode = ((SelectionHolder) selectionHolder2).getSelectedNode();
        if (visitableNode != null) {
            if (visitableNode != this.lastSelectedNode) {
                if (visitableNode instanceof ProgramClass) {
                    this.listModel = new DefaultListModel();
                    Enumeration enumeration = ((ProgramClass) visitableNode).createPropertyNodes();

                    while (enumeration.hasMoreElements()) {
                        ClassPropertyNode classPropertyNode = (ClassPropertyNode) enumeration.nextElement();
                        this.listModel.addElement(classPropertyNode.getPropertyName());
                    }

                    this.propertiesList.setModel(this.listModel);
                    this.propertiesList.setEnabled(true);
                }

                this.relayoutList();
            }
        } else {
            this.listModel = new DefaultListModel();
            this.listModel.addElement("no properties available");
            this.propertiesList.setModel(this.listModel);
            this.propertiesList.setEnabled(false);
            this.relayoutList();
        }

        this.lastSelectedNode = visitableNode;
    }

    public void relayoutList() {
        Container container1 = this.propertiesList.getParent();
        container1.removeAll();
        container1.add(this.propertiesList, "Center");
    }
}
