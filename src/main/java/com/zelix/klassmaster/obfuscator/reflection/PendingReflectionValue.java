package com.zelix.klassmaster.obfuscator.reflection;

import com.zelix.klassmaster.classfile.insn.MethodBytecode;
import com.zelix.klassmaster.classfile.insn.StackFrameState;
import com.zelix.klassmaster.classfile.insn.TrackedValue;

public class PendingReflectionValue implements TrackedValue {
    private static final String PENDING_DISPLAY = "<pending>";
    public int callInstructionIndex = -1;
    public MethodBytecode methodBytecode;

    public PendingReflectionValue(int callInstructionIndex, MethodBytecode methodBytecode1) {
        this.callInstructionIndex = callInstructionIndex;
        this.methodBytecode = methodBytecode1;
    }

    public MethodBytecode getMethodBytecode() {
        return this.methodBytecode;
    }

    @Override
    public int getPendingInstructionIndex() {
        return this.callInstructionIndex;
    }

    @Override
    public boolean isPending() {
        return true;
    }

    @Override
    public boolean isKnown() {
        return false;
    }

    @Override
    public String getCombinedValueKey() {
        return this.getStringValue();
    }

    @Override
    public boolean isConstant() {
        return false;
    }

    @Override
    public String getStringValue() {
        return null;
    }

    public String getMethodDescription() {
        return this.methodBytecode.getQualifiedMethodName();
    }

    @Override
    public String getDisplayText() {
        return PENDING_DISPLAY;
    }

    @Override
    public boolean equals(Object pendingReflectionValue) {
        boolean strictMergeEnabled = StackFrameState.isStrictMergeEnabled();
        int value = ((pendingReflectionValue instanceof PendingReflectionValue) ? 1 : 0);
        if (strictMergeEnabled) {
            if ((value != 0)) {
                PendingReflectionValue pendingReflectionValue1 = (PendingReflectionValue) pendingReflectionValue;
                value = this.callInstructionIndex;
                if (strictMergeEnabled) {
                    value = this.callInstructionIndex == pendingReflectionValue1.callInstructionIndex ? 1 : 0;
                }

                return value != 0;
            }

            value = 0;
        }

        return value != 0;
    }

    @Override
    public int hashCode() {
        return this.callInstructionIndex;
    }

    @Override
    public String getNormalizedName() {
        return this.getStringValue();
    }
}
