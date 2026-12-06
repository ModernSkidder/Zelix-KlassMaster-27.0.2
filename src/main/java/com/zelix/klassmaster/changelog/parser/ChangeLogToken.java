package com.zelix.klassmaster.changelog.parser;

import com.zelix.klassmaster.util.ZKMAssert;

import java.io.Serializable;

public class ChangeLogToken implements Serializable {
    private static final String b = " NULL >";
    public int B;
    public ChangeLogToken h;
    public int n;
    public int D;
    public ChangeLogToken R;
    public int q;
    public int H;
    public String k;

    public ChangeLogToken(int value) {
        this.H = value;
        this.k = null;
    }

    public ChangeLogToken() {}

    public static ChangeLogToken newToken(int value) {
        switch (value) {
            default:
                return new ChangeLogToken(value);
        }
    }

    public static ChangeLogToken newToken_sg9(int value) {
        return newToken(value);
    }

    @Override
    public String toString() {
        return this.k == null ? "<" + ZKMAssert.getSimpleClassName(this) + b : this.k;
    }
}
