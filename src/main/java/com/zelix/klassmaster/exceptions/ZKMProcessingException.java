package com.zelix.klassmaster.exceptions;

public class ZKMProcessingException extends ZKMException {
    private static String buildTag;

    static {
        if (getBuildTag() != null) {
            setBuildTag();
        }
    }

    public ZKMProcessingException(String text) {
        super(text);
    }

    public ZKMProcessingException(String text, Throwable throwable) {
        super(text, throwable);
    }

    public static void setBuildTag() {
        buildTag = "LblUN";
    }

    public static String getBuildTag() {
        return buildTag;
    }
}
