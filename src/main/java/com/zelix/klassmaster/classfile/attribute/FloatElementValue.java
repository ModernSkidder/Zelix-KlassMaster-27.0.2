package com.zelix.klassmaster.classfile.attribute;

import com.zelix.klassmaster.classfile.ClassFileComponent;
import com.zelix.klassmaster.classfile.ClassFileInputStream;
import com.zelix.klassmaster.classfile.constpool.ConstantFloat;
import com.zelix.klassmaster.classfile.constpool.ConstantPoolEntry;
import com.zelix.klassmaster.classfile.constpool.ConstantUtf8;
import com.zelix.klassmaster.classfile.constpool.UsedConstantsCollector;
import com.zelix.klassmaster.exceptions.ZKMException;

import java.io.DataOutputStream;
import java.io.IOException;

public class FloatElementValue extends AnnotationElementValue {
    public ConstantFloat floatConstant;

    public FloatElementValue(ClassFileComponent classFileComponent, int value,
            ClassFileInputStream classFileInputStream) throws IOException {
        super(classFileComponent, value);
        int value2 = classFileInputStream.readUnsignedShort();
        ConstantPoolEntry constantPoolEntry = this.getConstantPoolEntry(value2);
        if (constantPoolEntry != null && constantPoolEntry instanceof ConstantFloat) {
            this.floatConstant = (ConstantFloat) constantPoolEntry;
        } else {
            this.setValid();
            this.setErrorMessage("Invalid component float constant index : " + value2 + (constantPoolEntry != null ? " : tag=" + constantPoolEntry.getTag() : ""));
        }
    }

    @Override
    public void writeRemapped(DataOutputStream dataOutputStream, Object context, Object context2) throws IOException {
        dataOutputStream.writeByte(this.getTag());
        dataOutputStream.writeShort(this.floatConstant.getIndex());
    }

    @Override
    public void resolveReferences(Object context, Object context2, Object context3) throws ZKMException, IOException {}

    @Override
    public int getByteLength() {
        return 3;
    }

    @Override
    public void collectReferencedClasses(Object context) {}

    @Override
    public void replaceUtf8Constant(ConstantUtf8 constantUtf8, ConstantUtf8 constantUtf81) {}

    @Override
    public String getValueTypeDescriptor() {
        return String.valueOf((char) this.getTag());
    }

    @Override
    public boolean isArrayOrClassValue() {
        return false;
    }

    @Override
    public void updateAfterFieldRename() {}

    @Override
    public void write(int value, DataOutputStream dataOutputStream, int value2, int bc) throws IOException {
        dataOutputStream.writeByte(this.getTag());
        dataOutputStream.writeShort(this.floatConstant.getIndex());
    }

    @Override
    public void updateAfterClassRename(Object context, Object context2) {}

    @Override
    public String getClassValueName() {
        return null;
    }

    @Override
    public void collectReferencedMembers(Object context, Object context2, Object context3, Object context4) {}

    @Override
    public boolean hasClassValue() {
        return false;
    }

    @Override
    public void updateAfterMethodRename() {}

    @Override
    public void collectUsedConstants(char character, int value, UsedConstantsCollector usedConstantsCollector, char bc) {
        ConstantFloat constantFloat = this.floatConstant;
        ClassFileComponent classFileComponent = this.getParent();
        constantFloat.registerUsage(usedConstantsCollector, this, classFileComponent);
    }
}
