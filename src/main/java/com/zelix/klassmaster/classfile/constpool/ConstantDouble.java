package com.zelix.klassmaster.classfile.constpool;

import com.zelix.klassmaster.classfile.ClassFileInputStream;
import com.zelix.klassmaster.exceptions.InvalidEditException;
import com.zelix.klassmaster.exceptions.ZKMException;

import java.io.DataOutputStream;
import java.io.IOException;

public class ConstantDouble extends NumericConstantEntry {
    public static final ConstantPoolTag TAG = ConstantPoolTag.DOUBLE;
    public double value;

    public ConstantDouble(int value2, ClassFileInputStream classFileInputStream,
            AbstractConstantPool abstractConstantPool) throws IOException {
        super(value2, abstractConstantPool);
        this.value = classFileInputStream.readDouble();
    }

    @Override
    public void writeTo(DataOutputStream dataOutputStream) throws IOException {
        dataOutputStream.writeByte(TAG.getTagValue());
        dataOutputStream.writeDouble(this.value);
    }

    @Override
    public int getSlotCount() {
        return 2;
    }

    @Override
    public boolean registerUsage(UsedConstantsCollector usedConstantsCollector, Object context, Object context2) {
        return usedConstantsCollector.markUsed(this, context, context2);
    }

    @Override
    public String getValueString() {
        return String.valueOf(this.value);
    }

    @Override
    public String getTypeName() {
        return "double";
    }

    @Override
    public void setValueFromString(String value2) throws ZKMException, IOException {
        double number;
        try {
            number = Double.valueOf(value2);
        } catch (NumberFormatException numberFormatException) {
            throw new InvalidEditException(value2 + " is not a valid double");
        }

        this.value = number;
        this.notifyObservers();
    }

    @Override
    public ConstantPoolTag getTag() {
        return TAG;
    }

    @Override
    public String getEditableValue() {
        return this.getValueString();
    }
}
