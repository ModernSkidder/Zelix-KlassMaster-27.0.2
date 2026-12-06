package com.zelix.klassmaster.obfuscator.reflection;

import com.zelix.klassmaster.classfile.insn.StackFrameState;
import com.zelix.klassmaster.classfile.insn.TrackedValue;

public class NullReflectionValue implements TrackedValue {
    private static final String NULL_DISPLAY = "<null>";
    public int cachedHashCode = this.getClass().getName().hashCode();

    @Override
    public int hashCode() {
        return this.cachedHashCode;
    }

    @Override
    public String getNormalizedName() {
        return this.getStringValue();
    }

    @Override
    public boolean isPending() {
        return false;
    }

    @Override
    public int getPendingInstructionIndex() {
        return -1;
    }

    @Override
    public String getDisplayText() {
        return NULL_DISPLAY;
    }

    @Override
    public String getStringValue() {
        return null;
    }

    @Override
    public boolean isKnown() {
        return true;
    }

    @Override
    public boolean isConstant() {
        return true;
    }

    @Override
    public String getCombinedValueKey() {
        return this.getStringValue();
    }

    @Override
    public boolean equals(Object context) {
        boolean strictMergeDisabled = StackFrameState.isStrictMergeDisabled();
        boolean flag = context instanceof NullReflectionValue;
        if (!strictMergeDisabled) {
            if (flag) {
                return true;
            }

            flag = false;
        }

        return flag;
    }
}
