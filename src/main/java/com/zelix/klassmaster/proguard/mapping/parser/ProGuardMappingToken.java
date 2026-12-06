package com.zelix.klassmaster.proguard.mapping.parser;

import com.zelix.klassmaster.util.ZKMAssert;

import java.io.Serializable;

public class ProGuardMappingToken implements Serializable {
    private static final String c = " NULL >";
    public ProGuardMappingToken U;
    public int m;
    public ProGuardMappingToken r;
    public int M;
    public int V;
    public int b;
    public String L;
    public int C;

    public ProGuardMappingToken() {}

    public ProGuardMappingToken(int value, String text) {
        this.m = value;
        this.L = text;
    }

    public static ProGuardMappingToken newToken(int value, String text) {
        switch (value) {
            default:
                return new ProGuardMappingToken(value, text);
        }
    }

    @Override
    public String toString() {
        return this.L == null ? "<" + ZKMAssert.getSimpleClassName(this) + c : this.L;
    }
}
