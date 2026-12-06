package com.zelix.klassmaster.util;

public class NumericStringUtil {
    private NumericStringUtil() {}

    public static boolean isInteger(String number) {
        try {
            Integer.parseInt(number);
            return true;
        } catch (NumberFormatException numberFormatException) {
            return false;
        }
    }
}
