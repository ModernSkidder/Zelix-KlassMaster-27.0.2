package com.zelix.klassmaster.classfile.insn;

public interface LocalVariableProvider {
    LocalVariableSlot lookupSlot(int value, LocalVariableAccessKind localVariableAccessKind, int value2);
}
