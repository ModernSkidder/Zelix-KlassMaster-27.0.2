package com.zelix.klassmaster.util;

import java.io.Serializable;

public class SerializableDimension implements Serializable {
    public int a;
    public int b;

    public SerializableDimension(int value, int value2) {
        this.a = value;
        this.b = value2;
    }

    public int getHeight() {
        return this.b;
    }

    public int getWidth() {
        return this.a;
    }
}
