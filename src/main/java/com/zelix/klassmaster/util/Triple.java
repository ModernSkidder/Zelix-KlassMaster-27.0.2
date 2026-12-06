package com.zelix.klassmaster.util;

import java.io.Serializable;

public class Triple implements Serializable {
    public Object N;
    public Object n;
    public Object z;

    public Triple(Object context, Object context2, Object context3) {
        this.N = context;
        this.n = context2;
        this.z = context3;
    }

    public Object getFirst() {
        return this.N;
    }

    @Override
    public int hashCode() {
        int value = 0;
        if (this.N != null) {
            value = 0 ^ this.N.hashCode();
        }

        Object context;
        if (this.n != null) {
            value ^= this.n.hashCode();
            context = this.z;
        } else {
            context = this.z;
        }

        if (context != null) {
            value ^= this.z.hashCode();
        }

        return value;
    }

    public Object getThird() {
        return this.z;
    }

    @Override
    public boolean equals(Object triple) {
        if (!(triple instanceof Triple)) {
            return false;
        }

        Triple triple1 = (Triple) triple;
        return (this.N == null && triple1.N == null || this.N != null && triple1.N != null && this.N.equals(triple1.N))
                && (this.n == null && triple1.n == null || this.n != null && triple1.n != null && this.n.equals(triple1.n))
                && (this.z == null && triple1.z == null || this.z != null && triple1.z != null && this.z.equals(triple1.z));
    }

    public Object getSecond() {
        return this.n;
    }
}
