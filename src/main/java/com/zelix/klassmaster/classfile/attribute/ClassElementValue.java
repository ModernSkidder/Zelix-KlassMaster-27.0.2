package com.zelix.klassmaster.classfile.attribute;

import com.zelix.klassmaster.classfile.ClassFileBase;
import com.zelix.klassmaster.classfile.ClassFileComponent;
import com.zelix.klassmaster.classfile.ClassFileInputStream;
import com.zelix.klassmaster.classfile.ProgramClass;
import com.zelix.klassmaster.classfile.constpool.ConstantPoolEntry;
import com.zelix.klassmaster.classfile.constpool.ConstantUtf8;
import com.zelix.klassmaster.classfile.constpool.UsedConstantsCollector;
import com.zelix.klassmaster.classfile.hierarchy.ClassResolver;
import com.zelix.klassmaster.config.IgnoreMissingReferencesSpec;
import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.util.ListMultimap;
import com.zelix.klassmaster.util.MutableInt;

import java.io.DataOutputStream;
import java.io.IOException;
import java.util.Map;
import java.util.Set;

public class ClassElementValue extends AnnotationElementValue {
    public int arrayDimensions;
    public ClassFileBase referencedClass;
    public ConstantUtf8 classConstant;

    public ClassElementValue(ClassFileComponent classFileComponent, int value,
            ClassFileInputStream classFileInputStream, ListMultimap listMultimap) throws IOException {
        super(classFileComponent, value);
        int value2 = classFileInputStream.readUnsignedShort();
        ConstantPoolEntry constantPoolEntry = this.getConstantPoolEntry(value2);
        if (constantPoolEntry != null && constantPoolEntry instanceof ConstantUtf8) {
            this.classConstant = (ConstantUtf8) constantPoolEntry;
            listMultimap.addValue(this.classConstant, this);
        } else {
            this.setValid();
            this.setErrorMessage("Invalid component string class index : " + value2 + (constantPoolEntry != null ? " : tag=" + constantPoolEntry.getTag() : ""));
        }
    }

    @Override
    public void updateAfterFieldRename() {}

    @Override
    public void updateAfterMethodRename() {}

    @Override
    public void collectUsedConstants(char character, int value, UsedConstantsCollector usedConstantsCollector, char bc) {
        this.classConstant.registerUsage(usedConstantsCollector, this, this.getParent());
    }

    @Override
    public void resolveReferences(Object classResolver, Object ignoreMissingReferencesSpec,
            Object context) throws ZKMException, IOException {
        IgnoreMissingReferencesSpec ignoreMissingReferencesSpec1 = (IgnoreMissingReferencesSpec) ignoreMissingReferencesSpec;
        ClassResolver classResolver1 = (ClassResolver) classResolver;
        MutableInt mutableInt = new MutableInt(0);
        String text = ClassFileBase.extractClassName(this.classConstant.getValue(), mutableInt);
        this.arrayDimensions = mutableInt.getValue();
        if (text != null) {
            this.referencedClass = classResolver1.getClassFile(
                    text, "analyzing annotations in class '" + this.getDisplayLocationName() + "' (A)", ignoreMissingReferencesSpec1
            );
        }
    }

    @Override
    public String getValueTypeDescriptor() {
        return "Ljava/lang/Class;";
    }

    @Override
    public boolean isArrayOrClassValue() {
        return true;
    }

    @Override
    public void replaceUtf8Constant(ConstantUtf8 constantUtf8, ConstantUtf8 constantUtf81) {
        if (this.classConstant == constantUtf8) {
            this.classConstant = constantUtf81;
        }
    }

    @Override
    public void updateAfterClassRename(Object context, Object context2) {
        if (this.referencedClass != null) {
            this.classConstant.setValue(ClassFileBase.toTypeDescriptor(this.referencedClass.getClassName(), this.arrayDimensions));
        }
    }

    @Override
    public void write(int value, DataOutputStream dataOutputStream, int value2, int bc) throws IOException {
        dataOutputStream.writeByte(this.getTag());
        dataOutputStream.writeShort(this.classConstant.getIndex());
    }

    @Override
    public boolean hasClassValue() {
        return this.classConstant != null;
    }

    @Override
    public String getClassValueName() {
        if (this.classConstant != null) {
            String value = this.classConstant.getValue();
            return value.startsWith("[") ? value : value.substring(1, value.length() - 1);
        }
        return null;
    }

    @Override
    public int getByteLength() {
        return 3;
    }

    @Override
    public void writeRemapped(DataOutputStream dataOutputStream, Object map, Object context) throws IOException {
        dataOutputStream.writeByte(this.getTag());
        ConstantUtf8 constantUtf8 = (ConstantUtf8) ((Map) map).get(this.classConstant);
        if (constantUtf8 != null) {
            dataOutputStream.writeShort(constantUtf8.getIndex());
        } else {
            dataOutputStream.writeShort(this.classConstant.getIndex());
        }
    }

    @Override
    public void collectReferencedMembers(Object set, Object context, Object context2, Object context3) {
        if (this.referencedClass != null && this.referencedClass.isProgramClass()) {
            ((Set) set).add((ProgramClass) this.referencedClass);
        }
    }

    @Override
    public void collectReferencedClasses(Object set) {
        if (this.isValid() && this.referencedClass != null) {
            ((Set) set).add(this.referencedClass);
        }
    }
}
