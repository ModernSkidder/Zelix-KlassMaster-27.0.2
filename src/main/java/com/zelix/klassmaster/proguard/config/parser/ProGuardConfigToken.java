package com.zelix.klassmaster.proguard.config.parser;

import com.zelix.klassmaster.util.ZKMAssert;

import java.io.Serializable;

public class ProGuardConfigToken implements Serializable {
    private static final String b = " NULL >";
    public ProGuardConfigToken w;
    public int s;
    public ProGuardConfigToken Y;
    public int R;
    public int F;
    public int c;
    public int d;
    public String M;

    public ProGuardConfigToken() {}

    public ProGuardConfigToken(int value, String text) {
        this.s = value;
        this.M = text;
    }

    public static ProGuardConfigToken newToken(int value) {
        return newToken(value, (String) null);
    }

    public static ProGuardConfigToken newToken(int value, String text) {
        switch (value) {
            default:
                return new ProGuardConfigToken(value, text);
        }
    }

    @Override
    public String toString() {
        return this.M == null ? "<" + ZKMAssert.getSimpleClassName(this) + b : this.M;
    }
}
