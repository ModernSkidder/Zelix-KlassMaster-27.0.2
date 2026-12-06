package com.zelix.klassmaster.exceptions;

public class ZKMException extends Exception {
    private static String buildTag;

    static {
        if (getBuildTag_String() == null) {
            setBuildTag_v();
        }
    }

    public ZKMException(String text) {
        super(text);
    }

    public ZKMException(String text, Throwable throwable) {
        super(text, throwable);
    }

    public static String getBuildTag_String() {
        return buildTag;
    }

    public static void setBuildTag_v() {
        buildTag = "f18Lpc";
    }
}
