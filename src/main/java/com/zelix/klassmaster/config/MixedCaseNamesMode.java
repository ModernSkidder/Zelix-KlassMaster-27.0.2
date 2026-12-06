package com.zelix.klassmaster.config;

import java.io.Serializable;

public class MixedCaseNamesMode implements Serializable {
    public static final MixedCaseNamesMode e = new MixedCaseNamesMode(0);
    public static final MixedCaseNamesMode a = new MixedCaseNamesMode(1);
    public static final MixedCaseNamesMode d = new MixedCaseNamesMode(2);
    public static final MixedCaseNamesMode[] b = new MixedCaseNamesMode[]{e, a, d};
    public final int c;

    private MixedCaseNamesMode(int value) {
        this.c = value;
    }

    public static MixedCaseNamesMode fromValue(int index) {
        if (index >= 0 && index < b.length) {
            return b[index];
        }
        throw new IllegalArgumentException();
    }

    public int getValue() {
        return this.c;
    }

    @Override
    public String toString() {
        switch (this.c) {
            case 0:
                return "ALWAYS";
            case 1:
                return "NEVER";
            case 2:
                return "IF_IN_ARCHIVE";
            default:
                return "ERROR";
        }
    }
}
