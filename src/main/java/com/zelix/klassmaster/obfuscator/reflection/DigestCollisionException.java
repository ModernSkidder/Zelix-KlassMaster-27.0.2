package com.zelix.klassmaster.obfuscator.reflection;

public class DigestCollisionException extends Exception {
    private static String flowToken;

    static {
        if (getFlowToken() == null) {
            setFlowToken();
        }
    }

    public static String getFlowToken() {
        return flowToken;
    }

    public static void setFlowToken() {
        flowToken = "sGEJjc";
    }
}
