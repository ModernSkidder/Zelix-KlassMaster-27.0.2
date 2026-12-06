package com.zelix.klassmaster.util;

public class TruncatedStringDisplay {
    private static int[] staticIntArray;
    private static long defaultMaxLength;

    static {
        try {
            staticInit();
        } catch (Exception exception) {
            throw new ExceptionInInitializerError(exception);
        }
    }

    public final String text;
    private int maxLength;

    public TruncatedStringDisplay(String text2) {
        this.maxLength = (int) defaultMaxLength;
        this.text = text2;
    }

    public static int[] getStaticIntArray() {
        return staticIntArray;
    }

    public static void setStaticIntArray(int[] values) {
        staticIntArray = values;
    }

    private static void staticInit() {
        if (getStaticIntArray() != null) {
            setStaticIntArray(new int[3]);
        }

        defaultMaxLength = 6883329835150671871L;
    }

    @Override
    public String toString() {
        return this.text != null ? ZKMUtils.escapeAndTruncate(this.text, this.maxLength) : this.text;
    }
}
