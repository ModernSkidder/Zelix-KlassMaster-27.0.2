package com.zelix.klassmaster.obfuscator.reflection;

import com.zelix.klassmaster.classfile.insn.StackFrameState;
import com.zelix.klassmaster.classfile.insn.TrackedValue;

public class LiteralStringValue implements TrackedValue {
    public final String value;

    public LiteralStringValue(String text) {
        this.value = text;
    }

    @Override
    public boolean isKnown() {
        return true;
    }

    @Override
    public int getPendingInstructionIndex() {
        return -1;
    }

    @Override
    public String getStringValue() {
        return this.value;
    }

    @Override
    public String getCombinedValueKey() {
        return this.getStringValue();
    }

    @Override
    public boolean isConstant() {
        return true;
    }

    @Override
    public boolean equals(Object literalStringValue) {
        boolean strictMergeEnabled = StackFrameState.isStrictMergeEnabled();
        boolean flag = literalStringValue instanceof LiteralStringValue;
        if (strictMergeEnabled) {
            if (flag) {
                LiteralStringValue literalStringValue1 = (LiteralStringValue) literalStringValue;
                LiteralStringValue literalStringValue2 = this;
                if (strictMergeEnabled) {
                    if (this.value != null) {
                        String text;
                        if (strictMergeEnabled) {
                            if (literalStringValue1.value == null) {
                                return false;
                            }

                            text = this.value;
                        } else {
                            text = literalStringValue1.value;
                        }

                        return text.equals(literalStringValue1.value);
                    }

                    literalStringValue2 = literalStringValue1;
                }

                return literalStringValue2.value == null;
            }

            flag = false;
        }

        return flag;
    }

    @Override
    public int hashCode() {
        boolean strictMergeDisabled = StackFrameState.isStrictMergeDisabled();
        String text;
        if (!strictMergeDisabled) {
            if (this.value == null) {
                return 0;
            }

            text = this.value;
        } else {
            text = this.value;
        }

        return text.hashCode();
    }

    @Override
    public String getNormalizedName() {
        return this.getStringValue();
    }

    @Override
    public String getDisplayText() {
        return this.value;
    }

    @Override
    public boolean isPending() {
        return false;
    }
}
