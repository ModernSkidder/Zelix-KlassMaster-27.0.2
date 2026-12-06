package com.zelix.klassmaster.proguard.mapping.parser;

public class ProGuardMappingTokenMgrError extends Error {
    public int errorCode;

    public ProGuardMappingTokenMgrError(String text, int errorCode) {
        super(text);
        this.errorCode = errorCode;
    }

    public ProGuardMappingTokenMgrError(boolean flag, int value, int value2, String text, char bc) {
        this(LexicalError(flag, value, value2, text, bc), 0);
    }

    public static String LexicalError(boolean flag, int value, int value2, String text, int bc) {
        return "Lexical error at line "
                + value
                + ", column "
                + value2
                + ".  Encountered: "
                + (flag ? "<EOF> " : "\"" + addEscapes(String.valueOf((char) bc)) + "\"" + " (" + bc + "), ")
                + "after : \""
                + addEscapes(text)
                + "\"";
    }

    public static final String addEscapes(String text) {
        StringBuffer stringBuffer = new StringBuffer();

        for (int i = 0; i < text.length(); i++) {
            switch (text.charAt(i)) {
                case '\u0000':
                    break;
                case '\b':
                    stringBuffer.append("\\b");
                    break;
                case '\t':
                    stringBuffer.append("\\t");
                    break;
                case '\n':
                    stringBuffer.append("\\n");
                    break;
                case '\f':
                    stringBuffer.append("\\f");
                    break;
                case '\r':
                    stringBuffer.append("\\r");
                    break;
                case '"':
                    stringBuffer.append("\\\"");
                    break;
                case '\'':
                    stringBuffer.append("\\'");
                    break;
                case '\\':
                    stringBuffer.append("\\\\");
                    break;
                default:
                    char index;
                    if ((index = text.charAt(i)) >= ' ' && index <= '~') {
                        stringBuffer.append(index);
                    } else {
                        String text2 = "0000" + Integer.toString(index, 16);
                        stringBuffer.append("\\u" + text2.substring(text2.length() - 4, text2.length()));
                    }
            }
        }

        return stringBuffer.toString();
    }

    @Override
    public String getMessage() {
        return super.getMessage();
    }
}
