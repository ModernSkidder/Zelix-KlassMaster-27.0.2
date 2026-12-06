package com.zelix.klassmaster.util;

import com.zelix.klassmaster.exceptions.ZKMException;

import java.io.IOException;
import java.util.ArrayList;

public class ObservableSupport extends VisitableNode {
    private static boolean staticFlag;

    static {
        if (!alwaysTrue()) {
            setStaticFlag(true);
        }

        System.getProperty("user.dir");
    }

    public static boolean alwaysTrue() {
        return true;
    }

    public static boolean getStaticFlag() {
        return staticFlag;
    }

    public static void setStaticFlag(boolean flag) {
        staticFlag = true;
    }

    @Override
    public synchronized void removeObserver(Object context) {
        if (this.observers != null) {
            this.observers.remove(context);
            if (this.observers.isEmpty()) {
                this.observers = null;
            }
        }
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
    public void notifyObservers() throws ZKMException, IOException {
        this.notifyObservers(null, null, null);
    }
}
