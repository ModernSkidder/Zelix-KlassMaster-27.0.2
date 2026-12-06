package com.zelix.klassmaster.util;

import com.zelix.klassmaster.exceptions.ZKMException;

import java.io.IOException;

public class ChangeObservable extends ObservableSupport {
    public static final String JAVA_CLASS_PATH = System.getProperty("java.class.path");
    public NodeVisitor[] visitorSnapshot;
    public boolean changed = false;

    @Override
    public final void notifyObservers(Object context, Object context2, Object context3) throws ZKMException, IOException {
        int index;
        synchronized (this) {
            if (!this.hasChanged() || this.observers == null) {
                return;
            }

            index = this.observers.size();
            if (this.visitorSnapshot == null) {
                this.visitorSnapshot = new NodeVisitor[index];
            } else if (index > this.visitorSnapshot.length) {
                this.visitorSnapshot = new NodeVisitor[index];
            }

            this.visitorSnapshot = ((com.zelix.klassmaster.util.NodeVisitor[]) (this.observers.toArray(this.visitorSnapshot)));
            this.clearChanged();
        }

        for (int i = index - 1; i >= 0; i += -1) {
            if (this.visitorSnapshot[i] != null) {
                this.visitorSnapshot[i].handleObservedChange(this, context, context2, context3);
            }
        }
    }

    public synchronized void clearChanged() {
        this.changed = false;
    }

    public synchronized boolean hasChanged() {
        return this.changed;
    }

    @Override
    public synchronized void setChanged() {
        this.changed = true;
    }
}
