package com.zelix.klassmaster.util;

import java.util.Iterator;
import java.util.Map;

public class ListenerRegistry {
    private static final String DEFAULT_KEY = "DefaultKey__";
    public final TwoKeyMap observersByKey;

    public ListenerRegistry() {
        this(false);
    }

    public ListenerRegistry(boolean flag) {
        this.observersByKey = new TwoKeyMap(flag);
    }

    public void removeAllObservers() {
        Iterator iterator = new EnumerationBackedList(this.observersByKey.keys()).iterator();

        while (iterator.hasNext()) {
            this.removeObserversForKey(iterator.next());
        }
    }

    public NodeVisitor removeObserver(ObservableModel observableModel1, NodeVisitor nodeVisitor, Object context) {
        observableModel1.removeObserver(nodeVisitor);
        return (NodeVisitor) this.observersByKey.removeValue(context, observableModel1);
    }

    public void removeObserversForKey(Object context) {
        Map map1 = this.observersByKey.getInnerMap(context);
        if (map1 != null) {
            Iterator iterator = ZKMUtils.createHashSetFrom(map1.keySet()).iterator();

            while (iterator.hasNext()) {
                ObservableModel observableModel1 = (ObservableModel) iterator.next();
                NodeVisitor nodeVisitor = (NodeVisitor) map1.get(observableModel1);
                this.removeObserver(observableModel1, nodeVisitor, context);
            }
        }
    }

    public void addDefaultObserver(VisitableNode visitableNode, NodeVisitor nodeVisitor) {
        this.addObserver(visitableNode, nodeVisitor, DEFAULT_KEY);
    }

    public void addObserver(ObservableModel observableModel1, NodeVisitor nodeVisitor, Object context) {
        observableModel1.addObserver(nodeVisitor);
        this.observersByKey.putValue(context, observableModel1, nodeVisitor);
    }
}
