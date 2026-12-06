package com.zelix.klassmaster.classfile.constpool;

import com.zelix.klassmaster.classfile.ClassFileInputStream;
import com.zelix.klassmaster.util.ZKMAssert;
import com.zelix.klassmaster.util.ZKMUtils;

import java.io.DataOutputStream;
import java.io.IOException;

public class ConstantUtf8 extends ConstantPoolEntry implements ConstantReferenceVisitable, ConstantKeyProvider {
    public static final ConstantPoolTag TAG = ConstantPoolTag.UTF8;
    public String value;

    public ConstantUtf8(int value2, ClassFileInputStream classFileInputStream,
            AbstractConstantPool abstractConstantPool) throws IOException {
        super(value2, abstractConstantPool);
        byte[] array = new byte[classFileInputStream.readUnsignedShort()];
        classFileInputStream.read(array);
        this.value = ZKMUtils.fromModifiedUtf8(array);
        this.value = this.value.intern();
    }

    public ConstantUtf8(int value2, AbstractConstantPool abstractConstantPool, String text) {
        super(value2, abstractConstantPool);
        this.value = text;
    }

    public String getValue() {
        return this.value;
    }

    public void setValue(String text) {
        this.value = text;
        this.value = this.value.intern();
    }

    @Override
    public ConstantPoolTag getTag() {
        return TAG;
    }

    public ConstantUtf8 copyWithIndex(int value2) {
        return new ConstantUtf8(value2, this.constantPool, this.value);
    }

    @Override
    public String getAbbreviatedValue() {
        String text = ZKMUtils.escapeJavaString(this.getValueString());
        if (text.length() > 200) {
            text = text.substring(0, 50) + "...<" + (text.length() - 100) + " CHARS>..." + text.substring(text.length() - 50);
        }

        return text;
    }

    @Override
    public boolean registerUsage(UsedConstantsCollector usedConstantsCollector, Object context, Object context2) {
        return usedConstantsCollector.markUsed(this, context, context2);
    }

    public final int getLength() {
        return this.value.length();
    }

    @Override
    public String getValueString() {
        return this.getValue();
    }

    @Override
    public String getConstantKey() {
        return this.value;
    }

    @Override
    public void writeTo(DataOutputStream dataOutputStream) throws IOException {
        dataOutputStream.writeByte(TAG.getTagValue());
        byte[] values = ZKMUtils.toModifiedUtf8(this.value);
        ZKMAssert.assertTrue(
                values.length <= 65535, new String[]{"String too long in class '" + this.getOwnerLocationDescription() + "' : " + values.length + " : " + this.value.length()}
        );
        dataOutputStream.writeShort(values.length);
        dataOutputStream.write(values);
    }
}
