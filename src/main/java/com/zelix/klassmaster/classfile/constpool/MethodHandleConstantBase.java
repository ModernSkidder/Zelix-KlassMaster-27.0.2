package com.zelix.klassmaster.classfile.constpool;

public abstract class MethodHandleConstantBase extends ConstantPoolEntry {
    public static final ConstantPoolTag TAG = ConstantPoolTag.METHOD_HANDLE;

    public MethodHandleConstantBase(int value, AbstractConstantPool abstractConstantPool) {
        super(value, abstractConstantPool);
    }

    @Override
    public final ConstantPoolTag getTag() {
        return TAG;
    }
}
