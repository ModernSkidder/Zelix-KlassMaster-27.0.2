package com.zelix.klassmaster.util;

import com.zelix.klassmaster.exceptions.ZKMException;

import java.io.IOException;
import java.util.List;

public abstract class VisitableNode implements ObservableModel {
    private static int[] staticIntArray;

    static {
        if (getStaticIntArray() != null) {
            setStaticIntArray(new int[1]);
        }
    }

    public List observers;

    public static int[] getStaticIntArray() {
        return staticIntArray;
    }

    public static void setStaticIntArray(int[] values) {
        staticIntArray = values;
    }

    @Override
    public abstract void removeObserver(Object context);

    @Override
    public abstract void notifyObservers(Object context, Object context2,
            Object context3) throws ZKMException, IOException;

    @Override
    public final void notifyObserverWithoutArgs(NodeVisitor nodeVisitor) throws ZKMException, IOException {
        this.notifyObserver(nodeVisitor);
    }

    @Override
    public final void notifyObserver(NodeVisitor nodeVisitor) throws ZKMException, IOException {
        nodeVisitor.handleObservedChange(this, null, null, null);
    }

    @Override
    public synchronized void setChanged() {}

    @Override
    public final void setChangedAndNotify() throws ZKMException, IOException {
        this.setChanged();
        this.notifyObservers();
    }

    @Override
    public abstract void addObserver(NodeVisitor nodeVisitor);

    @Override
    public void notifyObservers() throws ZKMException, IOException {
        this.notifyObservers(null, null, null);
    }
}
