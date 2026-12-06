package com.zelix.klassmaster.ui;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.util.ObservableModel;

import java.io.IOException;

public interface MainWindowChangeListener {
    void handleObservedChange(ObservableModel observableModel1, Object context, Object context2,
            Object context3) throws ZKMException, IOException;
}
