package com.zelix.klassmaster.classfile.insn;

public abstract class FrameStateKey {
    public String keyString;
    public int stackSlotCount;
    public boolean hasUninitializedThis;

    @Override
    public int hashCode() {
        return this.keyString.hashCode();
    }

    @Override
    public boolean equals(Object frameStateKey) {
        boolean strictMergeEnabled = StackFrameState.isStrictMergeEnabled();
        boolean flag = frameStateKey instanceof FrameStateKey;
        if (strictMergeEnabled) {
            if (flag) {
                return this.keyString.equals(((FrameStateKey) frameStateKey).keyString);
            }

            flag = false;
        }

        return flag;
    }

    public boolean hasUninitializedThisType() {
        return this.hasUninitializedThis;
    }
}
