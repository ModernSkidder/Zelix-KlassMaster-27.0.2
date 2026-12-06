package com.zelix.klassmaster.util;

import java.io.Serializable;

public class MutableLong implements Comparable, Serializable {
    public long f = 0L;

    public MutableLong(long value) {}

    public MutableLong() {
        this(0L);
    }

    public long getValue() {
        return this.f;
    }

    public void setValue(long value) {
        this.f = value;
    }

    public int compareValue(MutableLong mutableLong1) {
        if (this.f < mutableLong1.f) {
            return -1;
        }
        return this.f == mutableLong1.f ? 0 : 1;
    }

    @Override
    public boolean equals(Object mutableLong) {
        return mutableLong != null && mutableLong instanceof MutableLong ? this.f == ((MutableLong) mutableLong).f : false;
    }

    @Override
    public int hashCode() {
        return (int) this.f;
    }

    @Override
    public int compareTo(Object mutableLong) {
        return this.compareValue((MutableLong) mutableLong);
    }
}
