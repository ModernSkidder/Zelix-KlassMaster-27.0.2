package com.zelix.klassmaster.util;

import com.zelix.klassmaster.exceptions.ZKMException;

import java.io.IOException;

public interface ObservableModel {
    void notifyObservers(Object context, Object context2, Object context3) throws ZKMException, IOException;

    void notifyObserver(NodeVisitor nodeVisitor) throws ZKMException, IOException;

    void setChanged();

    void setChangedAndNotify() throws ZKMException, IOException;

    void addObserver(NodeVisitor nodeVisitor);

    void notifyObserverWithoutArgs(NodeVisitor nodeVisitor) throws ZKMException, IOException;

    void notifyObservers() throws ZKMException, IOException;

    void removeObserver(Object context);
}
