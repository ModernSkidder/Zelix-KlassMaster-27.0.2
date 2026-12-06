package com.zelix.klassmaster.script.parser;

import com.zelix.klassmaster.config.HiddenOptionFlags;

public class ZKMScriptParseException extends Exception implements ZKMScriptConstants {
    public String lineSeparator = HiddenOptionFlags.LINE_SEPARATOR;
    public boolean specialConstructor;
    public ZKMScriptToken currentToken;
    public int[][] expectedTokenSequences;
    public String[] tokenImage;
    public int statementKind;

    public ZKMScriptParseException(ZKMScriptToken zkmScriptToken, int[][] expectedTokenSequences, String[] strings,
            int statementKind) {
        super("");
        this.specialConstructor = true;
        this.currentToken = zkmScriptToken;
        this.expectedTokenSequences = expectedTokenSequences;
        this.tokenImage = strings;
        this.statementKind = statementKind;
    }

    public ZKMScriptParseException() {
        this.specialConstructor = false;
    }

    public String addEscapes(String text) {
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
        if (!this.specialConstructor) {
            return super.getMessage();
        }

        String text = "";
        int index = 0;
        boolean flag = this.statementKind == 64
                || this.statementKind == 79
                || this.statementKind == 144
                || this.statementKind == 154
                || this.statementKind == 162
                || this.statementKind == 170
                || this.statementKind == 169
                || this.statementKind == 98
                || this.statementKind == 86
                || this.statementKind == 94
                || this.statementKind == 100
                || this.statementKind == 146
                || this.statementKind == 182
                || this.statementKind == 165
                || this.statementKind == 166
                || this.statementKind == 192
                || this.statementKind == 193
                || this.statementKind == 161
                || this.statementKind == 180
                || this.statementKind == 181;
        int index2 = 0;
        int bf = 0;

        for (int[][] expectedTokenSequences = this.expectedTokenSequences; bf < expectedTokenSequences.length; expectedTokenSequences = this.expectedTokenSequences) {
            label134:
            {
                if (flag) {
                    switch (this.expectedTokenSequences[index2][0]) {
                        case 37:
                        case 39:
                        case 41:
                        case 42:
                        case 43:
                        case 45:
                        case 46:
                        case 47:
                        case 48:
                        case 49:
                        case 56:
                        case 60:
                        case 61:
                        case 64:
                        case 69:
                        case 71:
                        case 80:
                        case 81:
                        case 86:
                        case 90:
                            break label134;
                        case 38:
                        case 40:
                        case 44:
                        case 50:
                        case 51:
                        case 52:
                        case 53:
                        case 54:
                        case 55:
                        case 57:
                        case 58:
                        case 59:
                        case 62:
                        case 63:
                        case 65:
                        case 66:
                        case 67:
                        case 68:
                        case 70:
                        case 72:
                        case 73:
                        case 74:
                        case 75:
                        case 76:
                        case 77:
                        case 78:
                        case 79:
                        case 82:
                        case 83:
                        case 84:
                        case 85:
                        case 87:
                        case 88:
                        case 89:
                    }
                }

                if (index < this.expectedTokenSequences[index2].length) {
                    index = this.expectedTokenSequences[index2].length;
                }

                int bc = 0;
                bf = bc;

                for (int[][] be = this.expectedTokenSequences; bf < be[index2].length; be = this.expectedTokenSequences) {
                    text = text + this.tokenImage[this.expectedTokenSequences[index2][bc]] + " ";
                    bf = ++bc;
                }

                if (this.expectedTokenSequences[index2][this.expectedTokenSequences[index2].length - 1] != 0) {
                    text = text + "...";
                }

                text = text + this.lineSeparator + "    ";
            }

            bf = ++index2;
        }

        String text2 = this.currentToken.image;
        ZKMScriptToken zkmScriptToken = this.currentToken.next;
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append("While parsing " + this.tokenImage[this.statementKind] + " statement");
        String parameterDescription = this.currentToken.getParameterDescription();
        String text3;
        if (parameterDescription.length() > 0) {
            stringBuilder.append(parameterDescription);
            text3 = "Zelix KlassMaster encountered \"";
        } else {
            text3 = "Zelix KlassMaster encountered \"";
        }

        String text4 = text3;

        for (int i = 0; i < index; i++) {
            if (i != 0) {
                text4 = text4 + " ";
            }

            if (zkmScriptToken.kind == 0) {
                text4 = text4 + this.tokenImage[0];
                break;
            }

            text4 = text4 + this.addEscapes(zkmScriptToken.image);
            zkmScriptToken = zkmScriptToken.next;
        }

        text4 = text4
                + "\" "
                + this.lineSeparator
                + (text2 != null && text2.length() > 0 ? "\tafter \"" + text2 + "\"" + this.lineSeparator : "")
                + "\tat line "
                + this.currentToken.next.endLine
                + ", column "
                + this.currentToken.next.endColumn
                + "."
                + this.lineSeparator;
        if (this.expectedTokenSequences.length == 1) {
            text4 = text4 + "Was expecting:" + this.lineSeparator + "    ";
        } else {
            text4 = text4 + "Was expecting one of:" + this.lineSeparator + "    ";
        }

        text4 = text4 + text;
        if (stringBuilder.length() > 0) {
            text4 = text4 + this.lineSeparator + stringBuilder.toString();
        }

        return text4;
    }
}
