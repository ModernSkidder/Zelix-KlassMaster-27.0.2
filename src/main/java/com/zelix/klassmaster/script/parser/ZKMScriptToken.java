package com.zelix.klassmaster.script.parser;

import com.zelix.klassmaster.util.ZKMAssert;

public class ZKMScriptToken {
    public static final String[] PARAMETER_DESCRIPTIONS = new String[9];

    static {
        PARAMETER_DESCRIPTIONS[0] = "";
        PARAMETER_DESCRIPTIONS[2] = " \"package name\" parameter";
        PARAMETER_DESCRIPTIONS[3] = " \"class name\" parameter";
        PARAMETER_DESCRIPTIONS[4] = " \"field name\" parameter";
        PARAMETER_DESCRIPTIONS[5] = " \"method name\" parameter";
        PARAMETER_DESCRIPTIONS[6] = " \"link class name\" parameter";
        PARAMETER_DESCRIPTIONS[7] = " \"link search path\" parameter";
        PARAMETER_DESCRIPTIONS[8] = " \"link method name\" parameter";
    }

    public int endColumn;
    public int beginColumn;
    public int kind;
    public ZKMScriptToken specialToken;
    public String image;
    public int lastColumn;
    public int parameterKind;
    public ZKMScriptToken next;
    public int endLine;

    public static final ZKMScriptToken newToken(int value) {
        switch (value) {
            default:
                return new ZKMScriptToken();
        }
    }

    public String getParameterDescription() {
        return PARAMETER_DESCRIPTIONS[this.parameterKind];
    }

    @Override
    public final String toString() {
        String text;
        if (this.image == null) {
            return "<" + ZKMAssert.getSimpleClassName(this) + " NULL >";
        }

        text = this.image;

        return text;
    }

    public void setParameterKind(int parameterKind) {
        this.parameterKind = parameterKind;
    }
}
