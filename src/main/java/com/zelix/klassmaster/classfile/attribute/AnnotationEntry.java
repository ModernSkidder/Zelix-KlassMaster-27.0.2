package com.zelix.klassmaster.classfile.attribute;

import com.zelix.klassmaster.classfile.ClassFileBase;
import com.zelix.klassmaster.classfile.ClassFileComponent;
import com.zelix.klassmaster.classfile.ClassFileInputStream;
import com.zelix.klassmaster.classfile.ProgramClass;
import com.zelix.klassmaster.classfile.constpool.ConstantPoolEntry;
import com.zelix.klassmaster.classfile.constpool.ConstantUtf8;
import com.zelix.klassmaster.classfile.constpool.UsedConstantsCollector;
import com.zelix.klassmaster.classfile.constpool.Utf8ConstantReplaceable;
import com.zelix.klassmaster.classfile.hierarchy.ClassResolver;
import com.zelix.klassmaster.config.HiddenOptionFlags;
import com.zelix.klassmaster.config.IgnoreMissingReferencesSpec;
import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.script.ScriptEnvironment;
import com.zelix.klassmaster.util.ListMultimap;
import com.zelix.klassmaster.util.MutableInt;

import java.io.DataOutputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public class AnnotationEntry extends ClassFileComponent implements AnnotationElementValueType, Utf8ConstantReplaceable {
    public int arrayDimensions;
    public ClassFileBase annotationClass;
    public boolean valid = true;
    public ConstantUtf8 typeConstant;
    public String errorMessage;
    public int elementCount;
    public AnnotationElementPair[] elements;

    public AnnotationEntry(ClassFileComponent classFileComponent, int value, ConstantPoolEntry constantPoolEntry,
            ClassFileInputStream classFileInputStream, ListMultimap listMultimap) throws IOException {
        super(classFileComponent);
        if (constantPoolEntry != null && constantPoolEntry instanceof ConstantUtf8) {
            this.typeConstant = (ConstantUtf8) constantPoolEntry;
            String value2 = this.typeConstant.getValue();
            if (value2.startsWith("L")) {
                if (value2.endsWith(";")) {
                    listMultimap.addValue(this.typeConstant, this);
                    this.elementCount = classFileInputStream.readUnsignedShort();
                    this.elements = new AnnotationElementPair[this.elementCount];
                    int index2 = 0;
                    int bc = 0;

                    for (int i = this.elementCount; bc < i; i = this.elementCount) {
                        this.elements[index2] = new AnnotationElementPair(this, classFileInputStream, listMultimap);
                        if (!this.elements[index2].isValid()) {
                            this.valid = false;
                            this.errorMessage = this.elements[index2].getErrorMessage();
                            return;
                        }

                        bc = ++index2;
                    }

                    return;
                }

                this.valid = false;
            } else {
                this.valid = false;
            }

            this.errorMessage = "Invalid annotation type '" + value2 + "'";
        } else {
            this.valid = false;
            this.errorMessage = "Invalid type index : "
                    + value
                    + (constantPoolEntry != null ? " : tag=" + constantPoolEntry.getTag() + " : \"" + constantPoolEntry.getDisplayString() + "\"" : "");
        }
    }

    public static AnnotationEntry read(ClassFileComponent classFileComponent, ClassFileInputStream classFileInputStream,
            ListMultimap listMultimap) throws IOException {
        int value = classFileInputStream.readUnsignedShort();
        ConstantPoolEntry constantPoolEntry = classFileComponent.getConstantPoolEntry(value);
        return constantPoolEntry == null
                || !(constantPoolEntry instanceof ConstantUtf8)
                || !((ConstantUtf8) constantPoolEntry).getValue().equals("Lkotlin/Metadata;")
                || !HiddenOptionFlags.TRANSLATE_KOTLIN && !HiddenOptionFlags.TRANSLATE_KOTLIN_METADATA
                ? new AnnotationEntry(classFileComponent, value, constantPoolEntry, classFileInputStream, listMultimap)
                : new KotlinMetadataAnnotation(classFileComponent, value, constantPoolEntry, classFileInputStream, listMultimap);
    }

    public void resolveReferences(ClassResolver classResolver1,
            IgnoreMissingReferencesSpec ignoreMissingReferencesSpec1,
            ScriptEnvironment scriptEnvironment1) throws ZKMException, IOException {
        MutableInt mutableInt = new MutableInt(0);
        String text = ClassFileBase.extractClassName(this.typeConstant.getValue(), mutableInt);
        this.arrayDimensions = mutableInt.getValue();
        if (text != null) {
            this.annotationClass = classResolver1.getClassFile(
                    text, "analyzing annotations in class '" + this.getDisplayLocationName() + "' (C)", ignoreMissingReferencesSpec1
            );
        }

        int index = 0;
        int index2 = 0;

        for (int i = this.elementCount; index2 < i; i = this.elementCount) {
            this.elements[index].resolveReferences(this.annotationClass, classResolver1, ignoreMissingReferencesSpec1, scriptEnvironment1);
            index2 = ++index;
        }
    }

    public String getResolvedTypeName() {
        if (this.valid) {
            return this.annotationClass != null ? this.annotationClass.getOriginalClassName() : this.getTypeName();
        }
        return null;
    }

    @Override
    public void updateAfterMethodRename() {
        int index = 0;
        int index2 = 0;

        for (int i = this.elementCount; index2 < i; i = this.elementCount) {
            this.elements[index].updateAfterMethodRename();
            index2 = ++index;
        }
    }

    public String getElementClassValue(String text, boolean flag) {
        int index = 0;
        int index2 = 0;

        for (int i = this.elementCount; index2 < i; i = this.elementCount) {
            String resolvedElementName;
            if (flag) {
                resolvedElementName = this.elements[index].getResolvedElementName();
            } else {
                resolvedElementName = this.elements[index].getElementName();
            }

            if (text.equals(resolvedElementName)) {
                return this.elements[index].getClassValueName();
            }

            index2 = ++index;
        }

        return null;
    }

    @Override
    public void updateAfterFieldRename() {
        int index = 0;
        int index2 = 0;

        for (int i = this.elementCount; index2 < i; i = this.elementCount) {
            this.elements[index].updateAfterFieldRename();
            index2 = ++index;
        }
    }

    public void collectReferencedMembers(Set set1, Set set2, Set set3, Set set4) {
        if (this.annotationClass != null && this.annotationClass.isProgramClass()) {
            set1.add((ProgramClass) this.annotationClass);
        }

        int index = 0;
        int index2 = index;

        for (int i = this.elementCount; index2 < i; i = this.elementCount) {
            this.elements[index].collectReferencedMembers(this.annotationClass, set1, set2, set3, set4);
            index2 = ++index;
        }
    }

    @Override
    public void collectUsedConstants(char bd, int be, UsedConstantsCollector usedConstantsCollector, char bf) {
        if (this.valid) {
            this.typeConstant.registerUsage(usedConstantsCollector, this, this.getParent());
            int index = 0;
            int index2 = 0;

            for (int i = this.elementCount; index2 < i; i = this.elementCount) {
                this.elements[index].collectUsedConstants('\u0000', 1103830477, usedConstantsCollector, '鞍');
                index2 = ++index;
            }
        }
    }

    @Override
    public void updateAfterClassRename(Object hashMap2, Object hashMap3) {
        HashMap hashMap1 = (HashMap) hashMap3;
        HashMap hashMap = (HashMap) hashMap2;
        if (this.annotationClass != null) {
            String text = ClassFileBase.extractClassName(this.typeConstant.getValue());
            if (!this.annotationClass.getClassName().equals(text)) {
                String value = ClassFileBase.toTypeDescriptor(this.annotationClass.getClassName(), this.arrayDimensions);
                this.typeConstant.setValue(value);
            }

            int index = 0;
            int index2 = index;

            for (int i = this.elementCount; index2 < i; i = this.elementCount) {
                this.elements[index].updateAfterClassRename(hashMap, hashMap1);
                index2 = ++index;
            }
        }
    }

    @Override
    public int getByteLength() {
        int value = 4;
        int index = 0;
        int bc = 0;

        for (int i = this.elementCount; bc < i; i = this.elementCount) {
            value += this.elements[index].getByteLength();
            bc = ++index;
        }

        return value;
    }

    public ClassFileBase getAnnotationClass() {
        return this.annotationClass;
    }

    public String getTypeName() {
        if (this.valid) {
            String value = this.typeConstant.getValue();
            return value.substring(1, value.length() - 1);
        }
        return null;
    }

    public String getErrorMessage(Object context, Object context2, Object context3) {
        return this.errorMessage;
    }

    @Override
    public void replaceUtf8Constant(ConstantUtf8 constantUtf8, ConstantUtf8 constantUtf81) {
        if (this.typeConstant == constantUtf8) {
            this.typeConstant = constantUtf81;
        }
    }

    @Override
    public void collectReferencedClasses(Object set) {
        Set set1 = (Set) set;
        if (this.valid) {
            if (this.annotationClass != null) {
                set1.add(this.annotationClass);
            }

            int index = 0;
            int index2 = 0;

            for (int i = this.elementCount; index2 < i; i = this.elementCount) {
                this.elements[index].collectReferencedClasses(set1);
                index2 = ++index;
            }
        }
    }

    @Override
    public void writeRemapped(DataOutputStream dataOutputStream, Object map,
            Object scriptEnvironment) throws IOException {
        ScriptEnvironment scriptEnvironment1 = (ScriptEnvironment) scriptEnvironment;
        Map map1 = (Map) map;
        ConstantUtf8 constantUtf8 = (ConstantUtf8) map1.get(this.typeConstant);
        DataOutputStream dataOutputStream1;
        int bd;
        if (constantUtf8 != null) {
            dataOutputStream.writeShort(constantUtf8.getIndex());
            dataOutputStream1 = dataOutputStream;
            bd = this.elementCount;
        } else {
            dataOutputStream.writeShort(this.typeConstant.getIndex());
            dataOutputStream1 = dataOutputStream;
            bd = this.elementCount;
        }

        dataOutputStream1.writeShort(bd);
        int index = 0;
        int index2 = 0;

        for (int i = this.elementCount; index2 < i; i = this.elementCount) {
            this.elements[index].writeRemapped(dataOutputStream, map1, scriptEnvironment1);
            index2 = ++index;
        }
    }

    public String getTypeDescriptor() {
        return this.typeConstant.getValue();
    }

    @Override
    public boolean isValid() {
        return this.valid;
    }

    @Override
    public void write(int index, DataOutputStream dataOutputStream, int value, int bc) throws IOException {
        long bj = ((long) index << 32 | (long) value << 48 >>> 32 | (long) bc << 48 >>> 48) ^ 0L;
        int bd = (int) ((((long) index << 32 | (long) value << 48 >>> 32 | (long) bc << 48 >>> 48) ^ 0L) >>> 32);
        int be = (int) ((((long) index << 32 | (long) value << 48 >>> 32 | (long) bc << 48 >>> 48) ^ 0L) << 32 >>> 48);
        int bf = (int) (bj << 48 >>> 48);
        dataOutputStream.writeShort(this.typeConstant.getIndex());
        dataOutputStream.writeShort(this.elementCount);
        int bg = 0;
        int bi = 0;
        int elementCount = this.elementCount;

        while (true) {
            if (bi < elementCount) {
                this.elements[bg].write(bd, dataOutputStream, (char) be, (char) bf);
            } else if (index > 0) {
                return;
            }

            bi = ++bg;
            elementCount = this.elementCount;
        }
    }
}
