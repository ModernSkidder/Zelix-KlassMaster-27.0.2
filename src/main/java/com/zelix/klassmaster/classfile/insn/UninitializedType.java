package com.zelix.klassmaster.classfile.insn;

public class UninitializedType extends UninitializedThisValueType {
    public TypeInstruction newInstruction;

    public UninitializedType(String text, TypeInstruction typeInstruction) {
        super(text);
        this.newInstruction = typeInstruction;
    }

    public TypeInstruction getNewInstruction() {
        return this.newInstruction;
    }

    @Override
    public boolean isUninitializedThis() {
        return false;
    }
}
