package com.zelix.klassmaster.classfile.constpool;

import com.zelix.klassmaster.classfile.ClassFileInputStream;
import com.zelix.klassmaster.exceptions.ClassFileFormatException;
import com.zelix.klassmaster.util.ListMultimap;

import java.io.IOException;

public class ConstantInvokeDynamic extends DynamicConstantBase {
    public static final ConstantPoolTag TAG = ConstantPoolTag.INVOKE_DYNAMIC;

    public ConstantInvokeDynamic(int value, ClassFileInputStream classFileInputStream,
            AbstractConstantPool abstractConstantPool) throws IOException {
        super(value, classFileInputStream, abstractConstantPool);
    }

    public ResolvedInvokeDynamic resolveInvokeDynamic(ListMultimap listMultimap) throws ClassFileFormatException {
        try {
            ConstantPoolEntry constantPoolEntry = this.constantPool.getConstantPoolEntry(super.nameAndTypeIndex);
            if (constantPoolEntry.isUnresolved()) {
                return null;
            }

            if (!(constantPoolEntry instanceof ResolvedNameAndType)) {
                String text = this.constantPool.getClassLocationDescription()
                        + " : "
                        + "Invalid Constant Pool name and type index"
                        + " : "
                        + super.nameAndTypeIndex
                        + " : "
                        + ConstantPoolEntry.getTagName(constantPoolEntry.getTag())
                        + " : "
                        + ConstantPoolEntry.getTagName(this.getTag())
                        + " entry at "
                        + this.getIndex();
                throw new ClassFileFormatException(text);
            }

            ResolvedInvokeDynamic resolvedInvokeDynamic = new ResolvedInvokeDynamic(
                    this.getIndex(), this.constantPool, super.bootstrapMethodIndex, (ResolvedNameAndType) constantPoolEntry
            );
            if (listMultimap != null) {
                listMultimap.addValue((ResolvedNameAndType) constantPoolEntry, resolvedInvokeDynamic);
            }

            return resolvedInvokeDynamic;
        } catch (ArrayIndexOutOfBoundsException arrayIndexOutOfBoundsException) {
            String text2 = this.constantPool.getClassLocationDescription()
                    + " : "
                    + "Constant Pool index out of range"
                    + " : "
                    + arrayIndexOutOfBoundsException.getMessage()
                    + " : "
                    + ConstantPoolEntry.getTagName(this.getTag())
                    + " entry";
            throw new ClassFileFormatException(text2);
        }
    }

    @Override
    public ConstantPoolEntry resolve(ListMultimap listMultimap1, ListMultimap listMultimap, ListMultimap listMultimap2,
            ListMultimap listMultimap3) throws ClassFileFormatException {
        return this.resolveInvokeDynamic(listMultimap);
    }

    @Override
    public ConstantPoolTag getTag() {
        return TAG;
    }
}
