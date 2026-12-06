package com.zelix.klassmaster.util;

import java.io.Serializable;

public class IntPair implements Serializable {
    public int a;
    public int b;

    public IntPair(int value, int value2) {
        this.a = value;
        this.b = value2;
    }

    public int getSecond() {
        return this.b;
    }

    public int getFirst() {
        return this.a;
    }
}
