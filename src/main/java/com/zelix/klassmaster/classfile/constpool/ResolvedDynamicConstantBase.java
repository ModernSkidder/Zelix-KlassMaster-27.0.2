package com.zelix.klassmaster.classfile.constpool;

public abstract class ResolvedDynamicConstantBase extends ConstantPoolEntry {
    public ResolvedDynamicConstantBase(int value, AbstractConstantPool abstractConstantPool) {
        super(value, abstractConstantPool);
    }
}
