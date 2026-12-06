package com.zelix.klassmaster.classfile.constpool;

import com.zelix.klassmaster.classfile.ClassFileInputStream;
import com.zelix.klassmaster.util.ListMultimap;

import java.io.IOException;

public class ConstantMethodref extends ConstantMemberRef implements ResolvableConstant {
    public static final ConstantPoolTag TAG = ConstantPoolTag.METHODREF;

    public ConstantMethodref(int value, ClassFileInputStream classFileInputStream,
            AbstractConstantPool abstractConstantPool) throws IOException {
        super(value, classFileInputStream, abstractConstantPool);
    }

    @Override
    public ResolvedMemberRef createResolvedRef(ConstantMemberRef constantMemberRef,
            ResolvedClassConstant resolvedClassConstant, ResolvedNameAndType resolvedNameAndType,
            ListMultimap listMultimap) {
        return new ResolvedMethodRefConstant(constantMemberRef, resolvedClassConstant, resolvedNameAndType, listMultimap);
    }

    @Override
    public ConstantPoolTag getTag() {
        return TAG;
    }
}
