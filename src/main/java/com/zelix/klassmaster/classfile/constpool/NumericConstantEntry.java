package com.zelix.klassmaster.classfile.constpool;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.util.NodeVisitor;
import com.zelix.klassmaster.util.ObservableModel;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public abstract class NumericConstantEntry extends ConstantPoolEntry implements LoadableConstant, ObservableModel {
    public List observers;

    public NumericConstantEntry(int value, AbstractConstantPool abstractConstantPool) {
        super(value, abstractConstantPool);
    }

    @Override
    public void notifyObservers(Object context, Object context2, Object context3) throws ZKMException, IOException {
        int value;
        NodeVisitor[] nodeVisitors;
        synchronized (this) {
            if (this.observers == null) {
                return;
            }

            value = this.observers.size();
            nodeVisitors = new NodeVisitor[value];
            nodeVisitors = ((com.zelix.klassmaster.util.NodeVisitor[]) (this.observers.toArray(nodeVisitors)));
        }

        for (int i = value - 1; i >= 0; i += -1) {
            if (nodeVisitors[i] != null) {
                nodeVisitors[i].handleObservedChange(this, context, context2, context3);
            }
        }
    }

    @Override
    public final void notifyObserverWithoutArgs(NodeVisitor nodeVisitor) throws ZKMException, IOException {
        this.notifyObserver(nodeVisitor);
    }

    @Override
    public final void setChangedAndNotify() throws ZKMException, IOException {
        this.setChanged();
        this.notifyObservers();
    }

    @Override
    public synchronized void removeObserver(Object context) {
        if (this.observers != null) {
            this.observers.remove(context);
        }
    }

    @Override
    public void notifyObservers() throws ZKMException, IOException {
        this.notifyObservers(null, null, null);
    }

    @Override
    public final void notifyObserver(NodeVisitor nodeVisitor) throws ZKMException, IOException {
        nodeVisitor.handleObservedChange(this, null, null, null);
    }

    @Override
    public final synchronized void addObserver(NodeVisitor nodeVisitor) {
        if (this.observers == null) {
            this.observers = new ArrayList(2);
        }

        if (!this.observers.contains(nodeVisitor)) {
            this.observers.add(nodeVisitor);
        }
    }

    @Override
    public synchronized void setChanged() {}
}
