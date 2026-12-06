package com.zelix.klassmaster.classfile.constpool;

public abstract class ClassConstantBase extends ConstantPoolEntry {
    public static final ConstantPoolTag CLASS_TAG = ConstantPoolTag.CLASS;

    public ClassConstantBase(int value, AbstractConstantPool abstractConstantPool) {
        super(value, abstractConstantPool);
    }

    @Override
    public ConstantPoolTag getTag() {
        return CLASS_TAG;
    }

    public abstract String getDottedClassName();

    public abstract String getClassName();

    public abstract void setClassName(String text);
}
