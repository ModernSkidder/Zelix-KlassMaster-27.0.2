package com.zelix.klassmaster.classfile.insn;

public class CompactFrameStateKey extends FrameStateKey {
    static {
        new CompactFrameStateKey();
    }

    public CompactFrameStateKey(StackFrameState stackFrameState) {
        VerifierType[] verifierTypes = stackFrameState.getStack();
        StringBuilder stringBuilder = new StringBuilder();
        super.stackSlotCount = 0;
        int count = verifierTypes.length;

        for (int i = 0; i < count; i++) {
            VerifierType verifierType = verifierTypes[i];
            super.stackSlotCount = super.stackSlotCount + verifierType.getSlotSize();
            if (!verifierType.isInitialized()) {
                super.hasUninitializedThis = true;
            }

            stringBuilder.append(verifierType.toDisplayString());
            if (i < count - 1) {
                stringBuilder.append("|");
            }
        }

        stringBuilder.append("||");
        boolean flag = false;
        VerifierType[] verifierTypes1 = stackFrameState.getLocals();
        int bc = verifierTypes1.length;

        for (int i = 0; i < bc; i++) {
            if (!verifierTypes1[i].isInitialized()) {
                if (!flag) {
                    stringBuilder.append("**");
                }

                flag = true;
                super.hasUninitializedThis = true;
            }
        }

        SubroutineLocalsBitSet subroutineLocalsBitSet = stackFrameState.getSubroutineLocals();
        if (subroutineLocalsBitSet != null) {
            stringBuilder.append("|||");
            stringBuilder.append(subroutineLocalsBitSet.getSubroutineEntry().hashCode());
        }

        super.keyString = stringBuilder.toString();
    }

    private CompactFrameStateKey() {
        super.keyString = "";
        super.stackSlotCount = 0;
        super.hasUninitializedThis = true;
    }
}
