package com.zelix.klassmaster.changelog.parser;

import com.zelix.klassmaster.config.HiddenOptionFlags;

public class ChangeLogParseException extends Exception implements ChangeLogConstants {
    public ChangeLogToken currentToken;
    public String[] tokenImage;
    public int[][] expectedTokenSequences;
    public String eol = HiddenOptionFlags.LINE_SEPARATOR;
    public boolean specialConstructor;

    public ChangeLogParseException() {
        this.specialConstructor = false;
    }

    public ChangeLogParseException(ChangeLogToken changeLogToken, int[][] expectedTokenSequences, String[] strings) {
        super("");
        this.specialConstructor = true;
        this.currentToken = changeLogToken;
        this.expectedTokenSequences = expectedTokenSequences;
        this.tokenImage = strings;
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
                    stringBuffer.append("\"");
                    break;
                case '\'':
                    stringBuffer.append("'");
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
        int index2 = 0;
        int bf = 0;

        for (int[][] expectedTokenSequences = this.expectedTokenSequences; bf < expectedTokenSequences.length; expectedTokenSequences = this.expectedTokenSequences) {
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

            text = text + this.eol + "    ";
            bf = ++index2;
        }

        String text2 = this.currentToken.k;
        ChangeLogToken changeLogToken = this.currentToken.h;
        String text3 = "Zelix KlassMaster encountered \"";

        for (int i = 0; i < index; i++) {
            if (i != 0) {
                text3 = text3 + " ";
            }

            if (changeLogToken.H == 0) {
                text3 = text3 + this.tokenImage[0];
                break;
            }

            text3 = text3 + this.addEscapes(changeLogToken.k);
            changeLogToken = changeLogToken.h;
        }

        text3 = text3
                + "\" "
                + this.eol
                + (text2 != null && text2.length() > 0 ? "\tafter \"" + text2 + "\"" + this.eol : "")
                + "\tat line "
                + this.currentToken.h.n
                + ", column "
                + this.currentToken.h.D
                + "."
                + this.eol;
        if (this.expectedTokenSequences.length == 1) {
            text3 = text3 + "Was expecting:" + this.eol + "    ";
        } else {
            text3 = text3 + "Was expecting one of:" + this.eol + "    ";
        }

        return text3 + text;
    }
}
