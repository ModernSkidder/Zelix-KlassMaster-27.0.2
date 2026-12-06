package com.zelix.klassmaster.classfile.constpool;

import com.zelix.klassmaster.classfile.ClassFileInputStream;
import com.zelix.klassmaster.exceptions.InvalidEditException;
import com.zelix.klassmaster.exceptions.ZKMException;

import java.io.DataOutputStream;
import java.io.IOException;

public class ConstantInteger extends NumericConstantEntry implements ConstantKeyProvider {
    public static final ConstantPoolTag TAG = ConstantPoolTag.INTEGER;
    public int value;
    public boolean inProgramPool;

    public ConstantInteger(int value2, AbstractConstantPool abstractConstantPool, ConstantInteger constantInteger1) {
        super(value2, abstractConstantPool);
        this.value = constantInteger1.value;
        this.inProgramPool = constantInteger1.inProgramPool;
    }

    public ConstantInteger(int value2, ClassFileInputStream classFileInputStream,
            AbstractConstantPool abstractConstantPool) throws IOException {
        super(value2, abstractConstantPool);
        this.value = classFileInputStream.readInt();
        this.inProgramPool = abstractConstantPool.isProgramPool();
    }

    public ConstantInteger(AbstractConstantPool abstractConstantPool, int value, boolean inProgramPool) {
        super(0, abstractConstantPool);
        this.value = value;
        this.inProgramPool = inProgramPool;
    }

    @Override
    public String getValueString() {
        return String.valueOf(this.value);
    }

    @Override
    public String getEditableValue() {
        return this.getValueString();
    }

    @Override
    public String getTypeName() {
        return "integer";
    }

    @Override
    public String getConstantKey() {
        return String.valueOf(this.value);
    }

    @Override
    public void writeTo(DataOutputStream dataOutputStream) throws IOException {
        dataOutputStream.writeByte(TAG.getTagValue());
        dataOutputStream.writeInt(this.value);
    }

    public boolean hasValue(int value2) {
        return this.value == value2;
    }

    public boolean isInProgramPool() {
        return this.inProgramPool;
    }

    @Override
    public void setValueFromString(String number) throws ZKMException, IOException {
        int value2;
        try {
            value2 = Integer.parseInt(number);
        } catch (NumberFormatException numberFormatException) {
            throw new InvalidEditException(number + " is not a valid integer");
        }

        this.value = value2;
        this.notifyObservers();
    }

    @Override
    public ConstantPoolTag getTag() {
        return TAG;
    }

    public int getValue() {
        return this.value;
    }

    public void setValue(int value) {
        this.value = value;
    }

    @Override
    public boolean registerUsage(UsedConstantsCollector usedConstantsCollector, Object context, Object context2) {
        return usedConstantsCollector.markUsed(this, context, context2);
    }
}
