package com.zelix.klassmaster.util;

import java.io.StringWriter;
import java.util.StringTokenizer;

public class ZKMStringUtils {
    private ZKMStringUtils() {}

    public static String replaceAll(String text, String text2, String text3) {
        if (text == null) {
            throw new IllegalArgumentException("Null String");
        }

        int count = text.length();
        StringWriter stringWriter = new StringWriter(count);
        char[] chars = text.toCharArray();
        int bc = text2.length();
        int bd = 0;

        int be;
        while (bd < count && (be = text.indexOf(text2, bd)) > -1) {
            stringWriter.write(chars, bd, be - bd);
            stringWriter.write(text3);
            bd = be + bc;
        }

        stringWriter.write(chars, bd, count - bd);
        return stringWriter.toString();
    }

    public static boolean matchesWildcard(String text, String text2) {
        if (!text2.equals("*") && !text.equals(text2)) {
            if (text.indexOf("*") == -1 && text2.indexOf("*") == -1) {
                return text.equals(text2);
            }

            StringTokenizer stringTokenizer = new StringTokenizer(text2, "*", true);
            String[] strings = new String[stringTokenizer.countTokens()];
            int index = 0;

            while (stringTokenizer.hasMoreTokens()) {
                strings[index++] = stringTokenizer.nextToken();
            }

            return matchWildcardTokens(text, 0, strings, 0);
        }
        return true;
    }

    public static String repeatChar(int count, Integer integer) {
        StringBuilder stringBuilder = new StringBuilder(count);

        for (int i = 0; i < count; i++) {
            stringBuilder.append((char) integer.intValue());
        }

        return stringBuilder.toString();
    }

    private static boolean matchWildcardTokens(String text, int index, String[] strings, int index2) {
        if (index >= text.length()) {
            if (index2 >= strings.length) {
                return true;
            }

            while (index2 < strings.length) {
                if (!strings[index2].equals("*")) {
                    return false;
                }

                index2++;
            }

            return true;
        }
        if (index2 >= strings.length) {
            return false;
        }
        String text2 = strings[index2];
        if (!text2.equals("*")) {
            boolean flag = text.regionMatches(index, text2, 0, text2.length());
            if (!flag) {
                return false;
            }

            index += text2.length();
            return matchWildcardTokens(text, index, strings, index2 + 1);
        }
        while (text2.equals("*")) {
            if (++index2 >= strings.length) {
                break;
            }

            text2 = strings[index2];
        }
        if (text2.equals("*")) {
            return true;
        }
        while (index < text.length()) {
            int bc = text.indexOf(text2, index);
            if (bc == -1) {
                return false;
            }

            index = bc;
            if (matchWildcardTokens(text, index + text2.length(), strings, index2 + 1)) {
                return true;
            }

            index++;
        }
        return false;
    }

    public static int countOccurrences(String text, String text2) {
        if (text != null && text.length() > 0 && text2 != null && text2.length() > 0) {
            int count = text2.length();
            int index = -1;
            int bc = 0 - count;

            do {
                bc += count;
                bc = text.indexOf(text2, bc);
                index++;
            } while (bc != -1);

            return index;
        }
        return 0;
    }

    public static int skipWhitespace(String text, int value) {
        int count = text.length();
        if (count == 0) {
            return -1;
        }

        int bc = value;
        char bd = text.charAt(bc);
        boolean whitespace = Character.isWhitespace(bd);

        while (whitespace) {
            if (++bc == count) {
                return -1;
            }

            bd = text.charAt(bc);
            whitespace = Character.isWhitespace(bd);
        }

        return bc;
    }

    public static String escapeJavaString(String text) {
        StringBuilder stringBuilder = new StringBuilder();

        for (int i = 0; i < text.length(); i++) {
            char index = text.charAt(i);
            switch (index) {
                case '\u0000':
                    break;
                case '\b':
                    stringBuilder.append("\\b");
                    break;
                case '\t':
                    stringBuilder.append("\\t");
                    break;
                case '\n':
                    stringBuilder.append("\\n");
                    break;
                case '\f':
                    stringBuilder.append("\\f");
                    break;
                case '\r':
                    stringBuilder.append("\\r");
                    break;
                case '"':
                    stringBuilder.append("\\\"");
                    break;
                case '\'':
                    stringBuilder.append("\\'");
                    break;
                case '\\':
                    stringBuilder.append("\\\\");
                    break;
                default:
                    if (index >= ' ' && index <= '~') {
                        stringBuilder.append(index);
                    } else {
                        stringBuilder.append("\\u" + pad(Integer.toHexString(index), 82, 4, 48));
                    }
            }
        }

        return stringBuilder.toString();
    }

    public static int indexOfAny(String text, int value, char[] chars) {
        int bc = text.length();

        for (int i = value; i < bc; i++) {
            char be = text.charAt(i);

            for (int j = 0; j < chars.length; j++) {
                if (be == chars[j]) {
                    return i;
                }
            }
        }

        return -1;
    }

    public static String pad(String text, int value, int value2, int bc) {
        int bd = text.length();
        StringBuilder stringBuilder;
        switch (value) {
            case 76:
                stringBuilder = new StringBuilder(text);
                int bg = value2 - bd;

                for (int i = 0; i < bg; i++) {
                    stringBuilder.append((char) bc);
                }
                break;
            case 82:
                stringBuilder = new StringBuilder();
                int be = value2 - bd;

                for (int i = 0; i < be; i++) {
                    stringBuilder.append((char) bc);
                }

                stringBuilder.append(text);
                break;
            default:
                throw new IllegalArgumentException("Invalid justification");
        }

        return stringBuilder.toString().substring(0, value2);
    }

    public static int countChar(String text, char character) {
        if (text != null && text.length() > 0) {
            char[] chars = text.toCharArray();
            int bc = 0;
            char[] bd = chars;
            int be = bd.length;

            for (int i = 0; i < be; i++) {
                if (bd[i] == character) {
                    bc++;
                }
            }

            return bc;
        }
        return 0;
    }
}
