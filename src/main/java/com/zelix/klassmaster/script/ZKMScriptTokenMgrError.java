package com.zelix.klassmaster.script;

import com.zelix.klassmaster.config.HiddenOptionFlags;
import com.zelix.klassmaster.script.parser.ZKMScriptConstants;

public class ZKMScriptTokenMgrError extends Error implements ZKMScriptConstants {
    public static final String LINE_SEPARATOR;

    static {
        LINE_SEPARATOR = HiddenOptionFlags.LINE_SEPARATOR;
    }

    public int errorCode;

    public ZKMScriptTokenMgrError(final boolean b, final int n, final int i, final int j, final String s, final char k) {
        this(buildLexicalErrorMessage(b, n, i, j, s, k));
    }

    public ZKMScriptTokenMgrError(final String message) {
        super(message);
        this.errorCode = 0;
    }

    public static String buildLexicalErrorMessage(final boolean b, final int n, final Integer integer,
            final Integer integer2, final String s, final int value) {
        String text = null;
        String text2 = null;
        switch (n) {
            case 0: break;
            case 1:
            case 2:
            case 3: text = "comment";
            break;
            case 4: text = "string literal";
            String text3;
            if (value != 10) {
                if (value != 13) {
                    break;
                }
                text3 = "String not terminated at the end of the line.";
            } else {
                text3 = "String not terminated at the end of the line.";
            }
            text2 = text3;
            break;
            default: text = "unknown lexical state";
            break;
        }
        return "Zelix KlassMaster encountered " + (b ? "unexpected <EOF> " : ("\"" + addEscapes(String.valueOf((char) value)) + "\"" + " (ascii " + value + "),")) + ZKMScriptTokenMgrError.LINE_SEPARATOR + "\tat line " + (int) integer + ", column " + (int) integer2 + (b ? "" : (ZKMScriptTokenMgrError.LINE_SEPARATOR + "\tafter : \"" + addEscapes(s) + "\"")) + ZKMScriptTokenMgrError.LINE_SEPARATOR + "LEXICAL ERROR " + ((text == null) ? "" : ("while inside a " + text + ".")) + ((text2 == null) ? "" : (" " + text2));
    }

    public static final String addEscapes(final String s) {
        final StringBuffer sb = new StringBuffer();
        for (int i = 0; i < s.length(); ++i) {
            switch (s.charAt(i)) {
                case '\0': break;
                case '\b': sb.append("\\b");
                break;
                case '\t': sb.append("\\t");
                break;
                case '\n': sb.append("\\n");
                break;
                case '\f': sb.append("\\f");
                break;
                case '\r': sb.append("\\r");
                break;
                case '\"': sb.append("\\\"");
                break;
                case '\'': sb.append("\\'");
                break;
                case '\\': sb.append("\\\\");
                break;
                default: final char char1;
                if ((char1 = s.charAt(i)) < ' ' || char1 > '~') {
                    final String text = "0000" + Integer.toString(char1, 16);
                    sb.append("\\u" + text.substring(text.length() - 4, text.length()));
                    break;
                }
                sb.append(char1);
                break;
            }
        }
        return sb.toString();
    }

    @Override
    public String getMessage() {
        switch (this.errorCode) {
            case 1:
            case 2:
            case 3: return "Zelix KlassMaster internal parser error (" + this.errorCode + ")";
            default: return super.getMessage();
        }
    }
}
