package com.zelix.klassmaster.util;

import com.zelix.klassmaster.exceptions.ZKMException;

import java.io.IOException;

public class IdentityValueHolder extends ObservableHolder {
    public IdentityValueHolder() throws ZKMException, IOException {
        super(null);
    }

    public IdentityValueHolder(Object context) throws ZKMException, IOException {
        super(context);
    }

    @Override
    public int hashCode() {
        return this.value != null ? System.identityHashCode(this.value) : 0;
    }

    @Override
    public boolean equals(Object identityValueHolder) {
        if (!(identityValueHolder instanceof IdentityValueHolder)) {
            return false;
        }
        return this.value != null ? this.value == ((IdentityValueHolder) identityValueHolder).getValue() : identityValueHolder == null;
    }
}
