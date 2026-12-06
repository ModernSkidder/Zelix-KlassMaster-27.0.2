package com.zelix.klassmaster.util;

import java.io.Serializable;

public class ObjectPair implements Serializable {
    private Object E;
    private Object w;

    public ObjectPair(Object context, Object context2) {
        if (context == null) {
            throw new IllegalArgumentException(this.getClass().getName());
        }

        this.E = context;
        this.w = context2;
    }

    public Object setSecond(Object context) {
        Object context2 = this.w;
        this.w = context;
        return context2;
    }

    @Override
    public boolean equals(Object objectPair) {
        if (!(objectPair instanceof ObjectPair)) {
            return false;
        }

        ObjectPair objectPair1 = (ObjectPair) objectPair;
        return this.E.equals(objectPair1.E)
                && (this.w == null && objectPair1.w == null || this.w != null && objectPair1.w != null && this.w.equals(objectPair1.w));
    }

    public Object setFirst(Object context) {
        if (context == null) {
            throw new IllegalArgumentException(this.getClass().getName());
        }

        Object context2 = this.E;
        this.E = context;
        return context2;
    }

    public Object getFirst() {
        return this.E;
    }

    public Object getSecond() {
        return this.w;
    }

    @Override
    public int hashCode() {
        return this.w == null ? this.E.hashCode() : this.E.hashCode() ^ this.w.hashCode();
    }
}
