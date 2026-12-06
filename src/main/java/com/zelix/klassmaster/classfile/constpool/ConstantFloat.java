package com.zelix.klassmaster.classfile.constpool;

import com.zelix.klassmaster.classfile.ClassFileInputStream;
import com.zelix.klassmaster.exceptions.InvalidEditException;
import com.zelix.klassmaster.exceptions.ZKMException;

import java.io.DataOutputStream;
import java.io.IOException;

public class ConstantFloat extends NumericConstantEntry {
    public static final ConstantPoolTag TAG = ConstantPoolTag.FLOAT;
    public float value;

    public ConstantFloat(int value2, ClassFileInputStream classFileInputStream,
            AbstractConstantPool abstractConstantPool) throws IOException {
        super(value2, abstractConstantPool);
        this.value = classFileInputStream.readFloat();
    }

    @Override
    public boolean registerUsage(UsedConstantsCollector usedConstantsCollector, Object context, Object context2) {
        return usedConstantsCollector.markUsed(this, context, context2);
    }

    @Override
    public String getEditableValue() {
        return this.getValueString();
    }

    @Override
    public void setValueFromString(String value2) throws ZKMException, IOException {
        float number;
        try {
            number = Float.valueOf(value2);
        } catch (NumberFormatException numberFormatException) {
            throw new InvalidEditException(value2 + " is not a valid float");
        }

        this.value = number;
        this.notifyObservers();
    }

    @Override
    public ConstantPoolTag getTag() {
        return TAG;
    }

    @Override
    public void writeTo(DataOutputStream dataOutputStream) throws IOException {
        dataOutputStream.writeByte(TAG.getTagValue());
        dataOutputStream.writeFloat(this.value);
    }

    @Override
    public String getValueString() {
        return String.valueOf(this.value);
    }

    @Override
    public String getTypeName() {
        return "float";
    }
}
