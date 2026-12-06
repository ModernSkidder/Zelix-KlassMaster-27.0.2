package com.zelix.klassmaster.classfile;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.util.ObservableModel;

import java.io.IOException;

public interface MethodChangeListener extends ConstantPoolSource {
    void handleObservedChange(ObservableModel observableModel1, Object context, Object context2,
            Object context3) throws ZKMException, IOException;
}
