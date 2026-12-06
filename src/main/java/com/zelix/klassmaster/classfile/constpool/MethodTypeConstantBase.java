package com.zelix.klassmaster.classfile.constpool;

public abstract class MethodTypeConstantBase extends ConstantPoolEntry {
    public static final ConstantPoolTag TAG = ConstantPoolTag.METHOD_TYPE;

    public MethodTypeConstantBase(int value, AbstractConstantPool abstractConstantPool) {
        super(value, abstractConstantPool);
    }

    @Override
    public ConstantPoolTag getTag() {
        return TAG;
    }
}
