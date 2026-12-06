package com.zelix.klassmaster.classfile.insn;

public class UninitializedThisValueType extends VerifierType {
    public UninitializedThisValueType(String text) {
        super(text);
    }

    @Override
    public final boolean isInitialized() {
        return false;
    }
}
