package com.zelix.klassmaster.proguard.mapping.parser;

public class ProGuardMappingParseException extends Exception {
    public int[][] expectedTokenSequences;
    public String[] tokenImage;
    public ProGuardMappingToken currentToken;
    public String lineSeparator = System.getProperty("line.separator", "\n");

    public ProGuardMappingParseException() {}

    public ProGuardMappingParseException(ProGuardMappingToken proGuardMappingToken, int[][] expectedTokenSequences,
            String[] strings) {
        super(initialise(proGuardMappingToken, expectedTokenSequences, strings));
        this.currentToken = proGuardMappingToken;
        this.expectedTokenSequences = expectedTokenSequences;
        this.tokenImage = strings;
    }

    public static String add_escapes(String text) {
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

    private static String initialise(ProGuardMappingToken proGuardMappingToken, int[][] valuess, String[] strings) {
        String property = System.getProperty("line.separator", "\n");
        StringBuffer stringBuffer = new StringBuffer();
        int index = 0;

        for (int i = 0; i < valuess.length; i++) {
            if (index < valuess[i].length) {
                index = valuess[i].length;
            }

            for (int j = 0; j < valuess[i].length; j++) {
                stringBuffer.append(strings[valuess[i][j]]).append(' ');
            }

            if (valuess[i][valuess[i].length - 1] != 0) {
                stringBuffer.append("...");
            }

            stringBuffer.append(property).append("    ");
        }

        String text = "Encountered \"";
        ProGuardMappingToken proGuardMappingToken1 = proGuardMappingToken.U;

        for (int i = 0; i < index; i++) {
            if (i != 0) {
                text = text + " ";
            }

            if (proGuardMappingToken1.m == 0) {
                text = text + strings[0];
                break;
            }

            text = text + " " + strings[proGuardMappingToken1.m];
            text = text + " \"";
            text = text + add_escapes(proGuardMappingToken1.L);
            text = text + " \"";
            proGuardMappingToken1 = proGuardMappingToken1.U;
        }

        text = text + "\" at line " + proGuardMappingToken.U.b + ", column " + proGuardMappingToken.U.V;
        text = text + "." + property;
        if (valuess.length == 1) {
            text = text + "Was expecting:" + property + "    ";
        } else {
            text = text + "Was expecting one of:" + property + "    ";
        }

        return text + stringBuffer.toString();
    }
}
