package com.zelix.klassmaster.classfile.attribute;

import com.zelix.klassmaster.classfile.constpool.ResolvedStringConstant;

public class ConcatRecipePart {
    public final int tokenIndex;
    public final String text;
    public ResolvedStringConstant stringConstant;

    public ConcatRecipePart(int value, String text2, ResolvedStringConstant resolvedStringConstant) {
        this(value, text2);
        this.stringConstant = resolvedStringConstant;
    }

    public ConcatRecipePart(int tokenIndex, String text2) {
        this.tokenIndex = tokenIndex;
        this.text = text2;
    }

    public String getText() {
        return this.text;
    }

    public ResolvedStringConstant getStringConstant() {
        return this.stringConstant;
    }

    public int getTokenIndex() {
        return this.tokenIndex;
    }

    public void clearStringConstant() {
        this.stringConstant = null;
    }
}
