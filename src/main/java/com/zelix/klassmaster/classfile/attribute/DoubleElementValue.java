package com.zelix.klassmaster.classfile.attribute;

import com.zelix.klassmaster.classfile.ClassFileComponent;
import com.zelix.klassmaster.classfile.ClassFileInputStream;
import com.zelix.klassmaster.classfile.constpool.ConstantDouble;
import com.zelix.klassmaster.classfile.constpool.ConstantPoolEntry;
import com.zelix.klassmaster.classfile.constpool.ConstantUtf8;
import com.zelix.klassmaster.classfile.constpool.UsedConstantsCollector;
import com.zelix.klassmaster.exceptions.ZKMException;

import java.io.DataOutputStream;
import java.io.IOException;

public class DoubleElementValue extends AnnotationElementValue {
    public ConstantDouble doubleConstant;

    public DoubleElementValue(ClassFileComponent classFileComponent, int value,
            ClassFileInputStream classFileInputStream) throws IOException {
        super(classFileComponent, value);
        int value2 = classFileInputStream.readUnsignedShort();
        ConstantPoolEntry constantPoolEntry = this.getConstantPoolEntry(value2);
        if (constantPoolEntry != null && constantPoolEntry instanceof ConstantDouble) {
            this.doubleConstant = (ConstantDouble) constantPoolEntry;
        } else {
            this.setValid();
            this.setErrorMessage("Invalid component double constant index : " + value2 + (constantPoolEntry != null ? " : tag=" + constantPoolEntry.getTag() : ""));
        }
    }

    @Override
    public void replaceUtf8Constant(ConstantUtf8 constantUtf8, ConstantUtf8 constantUtf81) {}

    @Override
    public void updateAfterMethodRename() {}

    @Override
    public int getByteLength() {
        return 3;
    }

    @Override
    public void updateAfterClassRename(Object context, Object context2) {}

    @Override
    public void collectReferencedMembers(Object context, Object context2, Object context3, Object context4) {}

    @Override
    public boolean isArrayOrClassValue() {
        return false;
    }

    @Override
    public void resolveReferences(Object context, Object context2, Object context3) throws ZKMException, IOException {}

    @Override
    public String getValueTypeDescriptor() {
        return String.valueOf((char) this.getTag());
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
    public void writeRemapped(DataOutputStream dataOutputStream, Object context, Object context2) throws IOException {
        dataOutputStream.writeByte(this.getTag());
        dataOutputStream.writeShort(this.doubleConstant.getIndex());
    }

    @Override
    public void collectUsedConstants(char character, int value, UsedConstantsCollector usedConstantsCollector, char bc) {
        ConstantDouble constantDouble = this.doubleConstant;
        ClassFileComponent classFileComponent = this.getParent();
        constantDouble.registerUsage(usedConstantsCollector, this, classFileComponent);
    }

    @Override
    public void updateAfterFieldRename() {}

    @Override
    public void write(int value, DataOutputStream dataOutputStream, int value2, int bc) throws IOException {
        dataOutputStream.writeByte(this.getTag());
        dataOutputStream.writeShort(this.doubleConstant.getIndex());
    }

    @Override
    public void collectReferencedClasses(Object context) {}
}
