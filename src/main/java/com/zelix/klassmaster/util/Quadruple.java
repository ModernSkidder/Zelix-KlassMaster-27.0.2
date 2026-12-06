package com.zelix.klassmaster.util;

import java.io.Serializable;

public class Quadruple implements Serializable {
    public Object G;
    public Object i;
    public Object m;
    public Object V;

    public Quadruple(Object context, Object context2, Object context3, Object context4) {
        this.G = context;
        this.i = context2;
        this.m = context3;
        this.V = context4;
    }

    public Object getThird() {
        return this.m;
    }

    @Override
    public int hashCode() {
        int value = 0;
        if (this.G != null) {
            value = 0 ^ this.G.hashCode();
        }

        if (this.i != null) {
            value ^= this.i.hashCode();
        }

        Object context;
        if (this.m != null) {
            value ^= this.m.hashCode();
            context = this.V;
        } else {
            context = this.V;
        }

        if (context != null) {
            value ^= this.V.hashCode();
        }

        return value;
    }

    public Object getFirst() {
        return this.G;
    }

    public Object getFourth() {
        return this.V;
    }

    public Object getSecond() {
        return this.i;
    }

    @Override
    public boolean equals(Object quadruple) {
        if (!(quadruple instanceof Quadruple)) {
            return false;
        }

        Quadruple quadruple1 = (Quadruple) quadruple;
        return (this.G == null && quadruple1.G == null || this.G != null && quadruple1.G != null && this.G.equals(quadruple1.G))
                && (this.i == null && quadruple1.i == null || this.i != null && quadruple1.i != null && this.i.equals(quadruple1.i))
                && (this.m == null && quadruple1.m == null || this.m != null && quadruple1.m != null && this.m.equals(quadruple1.m))
                && (this.V == null && quadruple1.V == null || this.V != null && quadruple1.V != null && this.V.equals(quadruple1.V));
    }
}
