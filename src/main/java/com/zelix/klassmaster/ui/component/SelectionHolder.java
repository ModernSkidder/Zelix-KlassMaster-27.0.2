package com.zelix.klassmaster.ui.component;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.util.NodeVisitor;
import com.zelix.klassmaster.util.ObservableHolder;
import com.zelix.klassmaster.util.ObservableModel;
import com.zelix.klassmaster.util.VisitableNode;

import java.io.IOException;

public class SelectionHolder extends ObservableHolder implements NodeVisitor {
    public SelectionHolder() throws ZKMException, IOException {}

    public void selectNode(VisitableNode visitableNode) throws ZKMException, IOException {
        this.setSelectedNode(visitableNode);
    }

    @Override
    public void setValue(Object visitableNode) throws ZKMException, IOException {
        this.selectNode((VisitableNode) visitableNode);
    }

    @Override
    public void handleObservedChange(ObservableModel observableModel1, Object context, Object context2,
            Object context3) throws ZKMException, IOException {
        this.setChanged();
        this.notifyObservers(context, context2, context3);
    }

    public VisitableNode getSelectedNode() {
        return (VisitableNode) super.getValue();
    }

    public void setSelectedNode(VisitableNode visitableNode) throws ZKMException, IOException {
        if (visitableNode != this.value) {
            if (this.value != null) {
                ((VisitableNode) this.value).removeObserver(this);
            }

            super.setValue(visitableNode);
            if (visitableNode != null) {
                visitableNode.addObserver(this);
            }
        }
    }
}
