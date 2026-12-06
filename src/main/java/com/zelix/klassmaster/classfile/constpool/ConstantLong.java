package com.zelix.klassmaster.classfile.constpool;

import com.zelix.klassmaster.classfile.ClassFileInputStream;
import com.zelix.klassmaster.exceptions.InvalidEditException;
import com.zelix.klassmaster.exceptions.ZKMException;

import java.io.DataOutputStream;
import java.io.IOException;

public class ConstantLong extends NumericConstantEntry implements ConstantKeyProvider {
    public static final ConstantPoolTag TAG = ConstantPoolTag.LONG;
    public long value;
    public boolean inProgramPool;

    public ConstantLong(int value2, AbstractConstantPool abstractConstantPool, ConstantLong constantLong1) {
        super(value2, abstractConstantPool);
        this.value = constantLong1.value;
        this.inProgramPool = constantLong1.inProgramPool;
    }

    public ConstantLong(AbstractConstantPool abstractConstantPool, long value, boolean inProgramPool) {
        super(0, abstractConstantPool);
        this.value = value;
        this.inProgramPool = inProgramPool;
    }

    public ConstantLong(AbstractConstantPool abstractConstantPool, long value) {
        super(0, abstractConstantPool);
        this.value = value;
        this.inProgramPool = false;
    }

    public ConstantLong(int value2, ClassFileInputStream classFileInputStream,
            AbstractConstantPool abstractConstantPool) throws IOException {
        super(value2, abstractConstantPool);
        this.value = classFileInputStream.readLong();
        this.inProgramPool = abstractConstantPool.isProgramPool();
    }

    public boolean isInProgramPool() {
        return this.inProgramPool;
    }

    @Override
    public String getValueString() {
        return String.valueOf(this.value);
    }

    @Override
    public String getConstantKey() {
        return String.valueOf(this.value);
    }

    @Override
    public void setValueFromString(String value2) throws ZKMException, IOException {
        long value3;
        try {
            value3 = Long.valueOf(value2);
        } catch (NumberFormatException numberFormatException) {
            throw new InvalidEditException(value2 + " is not a valid long");
        }

        this.value = value3;
        this.notifyObservers();
    }

    @Override
    public String getEditableValue() {
        return this.getValueString();
    }

    @Override
    public boolean registerUsage(UsedConstantsCollector usedConstantsCollector, Object context, Object context2) {
        return usedConstantsCollector.markUsed(this, context, context2);
    }

    @Override
    public String getTypeName() {
        return "long";
    }

    public boolean hasValue(long value2) {
        return this.value == value2;
    }

    @Override
    public ConstantPoolTag getTag() {
        return TAG;
    }

    @Override
    public void writeTo(DataOutputStream dataOutputStream) throws IOException {
        dataOutputStream.writeByte(TAG.getTagValue());
        dataOutputStream.writeLong(this.value);
    }

    @Override
    public int getSlotCount() {
        return 2;
    }

    public long getValue() {
        return this.value;
    }

    public void setValue(long value) {
        this.value = value;
    }
}
