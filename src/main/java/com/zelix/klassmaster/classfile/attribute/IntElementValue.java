package com.zelix.klassmaster.classfile.attribute;

import com.zelix.klassmaster.classfile.ClassFileComponent;
import com.zelix.klassmaster.classfile.ClassFileInputStream;
import com.zelix.klassmaster.classfile.constpool.ConstantInteger;
import com.zelix.klassmaster.classfile.constpool.ConstantPoolEntry;
import com.zelix.klassmaster.classfile.constpool.ConstantUtf8;
import com.zelix.klassmaster.classfile.constpool.UsedConstantsCollector;
import com.zelix.klassmaster.exceptions.ZKMException;

import java.io.DataOutputStream;
import java.io.IOException;

public class IntElementValue extends AnnotationElementValue {
    public ConstantInteger intConstant;

    public IntElementValue(ClassFileComponent classFileComponent, int value,
            ClassFileInputStream classFileInputStream) throws IOException {
        super(classFileComponent, value);
        int value2 = classFileInputStream.readUnsignedShort();
        ConstantPoolEntry constantPoolEntry = this.getConstantPoolEntry(value2);
        if (constantPoolEntry != null && constantPoolEntry instanceof ConstantInteger) {
            this.intConstant = (ConstantInteger) constantPoolEntry;
        } else {
            this.setValid();
            this.setErrorMessage("Invalid component constant index : " + value2 + (constantPoolEntry != null ? " : tag=" + constantPoolEntry.getTag() : ""));
        }
    }

    public Integer getIntValue() {
        return this.isValid() ? this.intConstant.getValue() : null;
    }

    @Override
    public void collectReferencedClasses(Object context) {}

    @Override
    public void collectUsedConstants(char character, int value, UsedConstantsCollector usedConstantsCollector, char bc) {
        this.intConstant.registerUsage(usedConstantsCollector, this, this.getParent());
    }

    @Override
    public int getByteLength() {
        return 3;
    }

    @Override
    public void replaceUtf8Constant(ConstantUtf8 constantUtf8, ConstantUtf8 constantUtf81) {}

    @Override
    public void updateAfterClassRename(Object context, Object context2) {}

    @Override
    public void collectReferencedMembers(Object context, Object context2, Object context3, Object context4) {}

    @Override
    public void resolveReferences(Object context, Object context2, Object context3) throws ZKMException, IOException {}

    @Override
    public void updateAfterMethodRename() {}

    @Override
    public String getValueTypeDescriptor() {
        return String.valueOf((char) this.getTag());
    }

    @Override
    public void writeRemapped(DataOutputStream dataOutputStream, Object context, Object context2) throws IOException {
        dataOutputStream.writeByte(this.getTag());
        dataOutputStream.writeShort(this.intConstant.getIndex());
    }

    @Override
    public boolean hasClassValue() {
        return false;
    }

    @Override
    public String getClassValueName() {
        return null;
    }

    @Override
    public void write(int value, DataOutputStream dataOutputStream, int value2, int bc) throws IOException {
        dataOutputStream.writeByte(this.getTag());
        dataOutputStream.writeShort(this.intConstant.getIndex());
    }

    @Override
    public boolean isArrayOrClassValue() {
        return false;
    }

    @Override
    public void updateAfterFieldRename() {}
}
