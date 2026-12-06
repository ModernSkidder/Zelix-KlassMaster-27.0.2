package com.zelix.klassmaster.ui.component;

import com.zelix.klassmaster.classfile.ClassFileComponent;
import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.util.ChangeObservable;
import com.zelix.klassmaster.util.NodeVisitor;
import com.zelix.klassmaster.util.ObservableModel;

import java.io.IOException;

public class ClassPropertyNode extends ChangeObservable implements NodeVisitor, EdtCallback {
    public String propertyName;
    public ClassFileComponent ownerComponent;

    public ClassPropertyNode(String text, ClassFileComponent classFileComponent) {
        this.propertyName = text;
        this.ownerComponent = classFileComponent;
    }

    public ClassFileComponent getOwnerComponent() {
        return this.ownerComponent;
    }

    public String getPropertyName() {
        return this.propertyName;
    }

    @Override
    public void handleChangeOnEdt(Object context, Object context2, Object context3,
            Object context4) throws ZKMException, IOException {
        this.setChanged();
        this.notifyObservers(context2, context3, context4);
    }

    @Override
    public void handleObservedChange(ObservableModel observableModel1, Object edtCallbackInvoker,
            Object edtCallbackInvoker2, Object edtCallbackInvoker3) throws ZKMException, IOException {
        new EdtCallbackInvoker(this, observableModel1, edtCallbackInvoker, edtCallbackInvoker2, edtCallbackInvoker3);
    }
}
