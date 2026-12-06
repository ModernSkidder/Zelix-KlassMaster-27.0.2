package com.zelix.klassmaster.proguard;

public class ProGuardWildcardConverter {
    private ProGuardWildcardConverter() {}

    public static String convertClassPattern(String text) {
        if (text.equals("***")) {
            return "*.*";
        }

        String text2 = text.replace('?', '*');
        text2 = text2.replace('%', '*');
        text2 = collapseWildcards(text2);
        return text2.equals("*") ? "*.*" : text2;
    }

    public static String convertPackagePattern(String text) {
        if (text.equals("***")) {
            return "*.";
        }

        String text2 = text.replace('?', '*');
        text2 = collapseWildcards(text2);
        if (text2.equals("*")) {
            return "*.";
        }

        if (text2.charAt(text2.length() - 1) != '.') {
            text2 = text2 + '.';
        }

        return text2;
    }

    public static String convertFieldPattern(String text) {
        return collapseWildcards(text.replace('?', '*'));
    }

    public static String quoteIfNeeded(String text) {
        String text2 = text;
        text2 = text2.trim();
        if (text2.indexOf(32) <= -1 && text2.length() != 0) {
            return text2;
        }

        StringBuilder stringBuilder = new StringBuilder(text2.length() + 2);
        stringBuilder.append('"');
        stringBuilder.append(text2);
        stringBuilder.append('"');
        return stringBuilder.toString();
    }

    public static String convertMethodPattern(String text) {
        return !text.equals("<init>") && !text.equals("***") && text.indexOf(46) <= -1 ? collapseWildcards(text.replace('?', '*')) : "<init>";
    }

    public static String collapseWildcards(String text) {
        StringBuilder stringBuilder = new StringBuilder();
        boolean flag = false;
        char[] chars = text.toCharArray();

        for (int i = 0; i < chars.length; i++) {
            char bc = chars[i];
            if (bc == '*') {
                if (!flag) {
                    stringBuilder.append(bc);
                    flag = true;
                }
            } else if (bc == '.' && i > 0 && i == chars.length - 3 && chars[i + 1] == '*' && chars[i + 2] == '*') {
                stringBuilder.append('*');
                stringBuilder.append(bc);
            } else {
                stringBuilder.append(bc);
                flag = false;
            }
        }

        return stringBuilder.toString();
    }

    public static String convertParameterPattern(String text) {
        if (text.equals("...")) {
            return "*";
        } else if (text.equals("***")) {
            return "?";
        } else if (text.indexOf("%") > -1) {
            return "?";
        } else {
            return text.indexOf(60) > -1 ? "?" : collapseWildcards(text.replace('?', '*'));
        }
    }
}
