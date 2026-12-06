package com.zelix.klassmaster.classfile.constpool;

import com.zelix.klassmaster.classfile.ClassFileInputStream;
import com.zelix.klassmaster.exceptions.ClassFileFormatException;
import com.zelix.klassmaster.util.ListMultimap;

import java.io.DataOutputStream;
import java.io.IOException;

public class ConstantNameAndType extends ConstantPoolEntry implements ResolvableConstant {
    public static final ConstantPoolTag TAG = ConstantPoolTag.NAME_AND_TYPE;
    public int nameIndex;
    public int descriptorIndex;

    public ConstantNameAndType(int value, ClassFileInputStream classFileInputStream,
            AbstractConstantPool abstractConstantPool) throws IOException {
        super(value, abstractConstantPool);
        this.nameIndex = classFileInputStream.readUnsignedShort();
        this.descriptorIndex = classFileInputStream.readUnsignedShort();
    }

    @Override
    public boolean isUnresolved() {
        return true;
    }

    @Override
    public ConstantPoolEntry resolve(ListMultimap listMultimap, ListMultimap listMultimap1, ListMultimap listMultimap2,
            ListMultimap listMultimap3) throws ClassFileFormatException {
        try {
            ConstantPoolEntry constantPoolEntry = this.constantPool.getConstantPoolEntry(this.nameIndex);
            if (!(constantPoolEntry instanceof ConstantUtf8)) {
                String text = this.constantPool.getClassLocation()
                        + " : "
                        + "Invalid Constant Pool name index"
                        + " : "
                        + this.nameIndex
                        + " : "
                        + ConstantPoolEntry.getTagName(this.getTag())
                        + " entry";
                throw new ClassFileFormatException(text);
            }

            ConstantPoolEntry constantPoolEntry1 = this.constantPool.getConstantPoolEntry(this.descriptorIndex);
            if (!(this.constantPool.getConstantPoolEntry(this.descriptorIndex) instanceof ConstantUtf8)) {
                String text2 = this.constantPool.getClassLocation()
                        + " : "
                        + "Invalid Constant Pool descriptor index"
                        + " : "
                        + this.descriptorIndex
                        + " : "
                        + ConstantPoolEntry.getTagName(this.getTag())
                        + " entry";
                throw new ClassFileFormatException(text2);
            }

            String value = ((ConstantUtf8) constantPoolEntry1).getValue();
            if (ConstantPoolEntry.descriptorToJavaType(value, true) == null) {
                String text3 = this.constantPool.getClassLocation()
                        + " : "
                        + "Invalid type descriptor"
                        + " : "
                        + "'"
                        + value
                        + "'"
                        + " : "
                        + ConstantPoolEntry.getTagName(this.getTag())
                        + " entry";
                throw new ClassFileFormatException(text3);
            }

            ResolvedNameAndType resolvedNameAndType = new ResolvedNameAndType(this, (ConstantUtf8) constantPoolEntry, (ConstantUtf8) constantPoolEntry1);
            if (listMultimap != null) {
                listMultimap.addValue((ConstantUtf8) constantPoolEntry, resolvedNameAndType);
                listMultimap.addValue((ConstantUtf8) constantPoolEntry1, resolvedNameAndType);
            }

            return resolvedNameAndType;
        } catch (ArrayIndexOutOfBoundsException arrayIndexOutOfBoundsException) {
            String text4 = this.constantPool.getClassLocation()
                    + " : "
                    + "Constant Pool index out of range"
                    + " : "
                    + arrayIndexOutOfBoundsException.getMessage()
                    + " : "
                    + ConstantPoolEntry.getTagName(this.getTag())
                    + " entry";
            throw new ClassFileFormatException(text4);
        }
    }

    @Override
    public void writeTo(DataOutputStream dataOutputStream) throws IOException {
        dataOutputStream.writeByte(TAG.getTagValue());
        dataOutputStream.writeShort(this.nameIndex);
        dataOutputStream.writeShort(this.descriptorIndex);
    }

    @Override
    public ConstantPoolTag getTag() {
        return TAG;
    }
}
