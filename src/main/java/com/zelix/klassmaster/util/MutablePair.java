package com.zelix.klassmaster.util;

public class MutablePair {
    public final Object key;
    public Object value;

    public MutablePair(Object context, Object context2) {
        if (context == null) {
            throw new IllegalArgumentException(this.getClass().getName());
        }

        this.key = context;
        this.value = context2;
    }

    public MutablePair(Object context) {
        if (context == null) {
            throw new IllegalArgumentException(this.getClass().getName());
        }

        this.key = context;
    }

    @Override
    public boolean equals(Object mutablePair) {
        if (!(mutablePair instanceof MutablePair)) {
            return false;
        }

        MutablePair mutablePair1 = (MutablePair) mutablePair;
        return this.key.equals(mutablePair1.key)
                && (this.value == null && mutablePair1.value == null || this.value != null && mutablePair1.value != null && this.value.equals(mutablePair1.value));
    }

    public Object setValue(Object context) {
        Object context2 = this.value;
        this.value = context;
        return context2;
    }

    @Override
    public int hashCode() {
        return this.value == null ? this.key.hashCode() : this.key.hashCode() ^ this.value.hashCode();
    }

    public Object getValue() {
        return this.value;
    }

    public Object getKey() {
        return this.key;
    }
}
