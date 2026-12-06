package com.zelix.klassmaster.util;

import com.zelix.klassmaster.exceptions.AssertionFailedException;

import java.io.PrintWriter;
import java.util.LinkedHashMap;

public class ZKMAssert {
    public static Runtime runtime;
    public static String lineSeparator;

    static {
        try {
            staticInit();
        } catch (Exception exception) {
            throw new ExceptionInInitializerError(exception);
        }
    }

    private ZKMAssert() {}

    public static void assertNull(Object context, String text) {
        if (context != null) {
            throw new AssertionFailedException("Assert Failed: " + text);
        }
    }

    public static void assertNotNullMessage(Object context, String[] strings) {
        if (context == null) {
            StringBuilder stringBuilder = new StringBuilder();

            for (String text : strings) {
                stringBuilder.append(text.toString());
            }

            throw new AssertionFailedException("Assert Failed: " + stringBuilder.toString());
        }
    }

    public static String formatArray(Object[] objects) {
        return formatArray(objects, true);
    }

    public static void assertTrue(boolean flag, String[] strings) {
        if (!flag) {
            if (strings.length == 1) {
                throw new AssertionFailedException("Assert Failed: " + strings[0]);
            }

            StringBuilder stringBuilder = new StringBuilder();
            stringBuilder.append('\'');

            for (int i = 0; i < strings.length; i++) {
                String text = strings[i];
                stringBuilder.append(text);
                if (i < strings.length - 2) {
                    stringBuilder.append("', '");
                } else if (i == strings.length - 2) {
                    stringBuilder.append("' and '");
                } else {
                    stringBuilder.append('\'');
                }
            }

            throw new AssertionFailedException("Assert Failed: " + stringBuilder);
        }
    }

    public static void assertNotNullArgs(Object context, Object[] objects) {
        if (context == null) {
            StringBuilder stringBuilder = new StringBuilder();

            for (Object context2 : objects) {
                if (stringBuilder.length() > 0) {
                    stringBuilder.append(", ");
                }

                stringBuilder.append(context2.toString());
            }

            throw new AssertionFailedException("Assert Failed: " + stringBuilder.toString());
        }
    }

    public static void assertNotNull(Object context, String text) {
        if (context == null) {
            throw new AssertionFailedException("Assert Not Null Failed: " + text);
        }
    }

    public static void noOp() {}

    public static void assertTrueWithCode(Integer integer) {
        throw new AssertionFailedException("Assert Failed: " + String.valueOf(integer.intValue()));
    }

    public static String formatArray(Object[] objects, boolean flag) {
        if (objects != null) {
            StringBuilder stringBuilder = new StringBuilder();
            stringBuilder.append("{");

            for (int i = 0; i < objects.length; i++) {
                stringBuilder.append("#" + i + ": " + objects[i] + (i < objects.length - 1 ? "," + (flag ? lineSeparator : "") : ""));
            }

            return stringBuilder.toString() + "}";
        }
        return "{null array}";
    }

    public static String getSimpleClassName(Object context) {
        if (context == null) {
            return "null";
        }

        String name = context.getClass().getName();
        name = name.replace('/', '.');
        int index = name.lastIndexOf(".");
        return index > -1 ? name.substring(index + 1) : name;
    }

    private static void staticInit() {
        runtime = Runtime.getRuntime();
        System.currentTimeMillis();
        lineSeparator = ZKMUtils.LINE_SEPARATOR;
        new LinkedHashMap();
        runtime.totalMemory();
        runtime.freeMemory();
        new PrintWriter(System.err, true);
        new PrintWriter(System.out, true);
    }
}
