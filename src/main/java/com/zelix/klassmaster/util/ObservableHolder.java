package com.zelix.klassmaster.util;

import com.zelix.klassmaster.exceptions.ZKMException;

import java.io.IOException;

public class ObservableHolder extends ChangeObservable {
    public Object value;

    public ObservableHolder(Object value2) throws ZKMException, IOException {
        this.setValue(value2);
    }

    public ObservableHolder() throws ZKMException, IOException {
        this.setValue(null);
    }

    public Object getValue() {
        return this.value;
    }

    public void setValue(Object context) throws ZKMException, IOException {
        this.value = context;
        this.setChanged();
        this.notifyObservers(context, null, null);
    }

    public boolean isValueNull() {
        return this.value == null;
    }

    public ObservableHolder clearValue() throws ZKMException, IOException {
        this.setValue(null);
        return this;
    }
}
