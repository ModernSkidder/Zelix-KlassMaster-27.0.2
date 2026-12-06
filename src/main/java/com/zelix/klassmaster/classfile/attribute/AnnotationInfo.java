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
import com.zelix.klassmaster.config.IgnoreMissingReferencesSpec;
import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.script.ScriptEnvironment;
import com.zelix.klassmaster.util.ListMultimap;
import com.zelix.klassmaster.util.MutableInt;
import com.zelix.klassmaster.util.SetMultiMap;

import java.io.DataOutputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class AnnotationInfo extends ClassFileComponent implements AnnotationElementValueType, Utf8ConstantReplaceable {
    public int arrayDimensions;
    public ClassFileBase annotationClass;
    public boolean valid = true;
    public TypeAnnotation typeTarget;
    public String errorMessage;
    public ConstantUtf8 typeConstant;
    public int elementCount;
    public AnnotationElementPair[] elements;

    public AnnotationInfo(TypeAnnotationsAttribute typeAnnotationsAttribute, ClassFileInputStream classFileInputStream,
            ListMultimap listMultimap, ListMultimap listMultimap1) throws IOException {
        super(typeAnnotationsAttribute);
        this.typeTarget = new TypeAnnotation(this, classFileInputStream, listMultimap1);
        if (!this.typeTarget.isValid()) {
            this.valid = false;
            this.errorMessage = this.typeTarget.getErrorMessage();
        } else {
            int value = classFileInputStream.readUnsignedShort();
            ConstantPoolEntry constantPoolEntry = this.getConstantPoolEntry(value);
            if (constantPoolEntry != null) {
                if (constantPoolEntry instanceof ConstantUtf8) {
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
                    return;
                }

                this.valid = false;
            } else {
                this.valid = false;
            }

            this.errorMessage = "Invalid type index : "
                    + value
                    + (constantPoolEntry != null ? " : tag=" + constantPoolEntry.getTag() + " : \"" + constantPoolEntry.getDisplayString() + "\"" : "");
        }
    }

    @Override
    public void write(int value, DataOutputStream dataOutputStream, int index, int bc) throws IOException {
        long bm = (long) value << 32 | (long) index << 48 >>> 32 | (long) bc << 48 >>> 48;
        long bn = ((long) value << 32 | (long) index << 48 >>> 32 | (long) bc << 48 >>> 48) ^ 0L;
        int bd = (int) ((((long) value << 32 | (long) index << 48 >>> 32 | (long) bc << 48 >>> 48) ^ 0L) >>> 32);
        int be = (int) ((((long) value << 32 | (long) index << 48 >>> 32 | (long) bc << 48 >>> 48) ^ 0L) << 32 >>> 48);
        int bf = (int) (bn << 48 >>> 48);
        bn = bm ^ 0L;
        int bg = (int) ((bm ^ 0L) >>> 32);
        int bh = (int) ((bm ^ 0L) << 32 >>> 48);
        int bi = (int) (bn << 48 >>> 48);
        this.typeTarget.write(bg, dataOutputStream, (char) bh, (char) bi);
        dataOutputStream.writeShort(this.typeConstant.getIndex());
        dataOutputStream.writeShort(this.elementCount);
        int bj = 0;
        int bk = 0;
        int elementCount = this.elementCount;

        while (true) {
            if (bk < elementCount) {
                this.elements[bj].write(bd, dataOutputStream, (char) be, (char) bf);
            } else if (index > 0) {
                return;
            }

            bk = ++bj;
            elementCount = this.elementCount;
        }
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

    public void resolveReferences(ClassResolver classResolver1,
            IgnoreMissingReferencesSpec ignoreMissingReferencesSpec1,
            ScriptEnvironment scriptEnvironment1) throws ZKMException, IOException {
        MutableInt mutableInt = new MutableInt(0);
        String text = ClassFileBase.extractClassName(this.typeConstant.getValue(), mutableInt);
        if (text != null) {
            ClassFileBase classFileBase = this.getOwningClass();
            Integer integer = classFileBase.hasReleaseVersion() ? classFileBase.getReleaseVersion() : null;
            this.annotationClass = classResolver1.getVersionedClass(
                    text, integer, "analyzing annotations in class '" + this.getDisplayLocationName() + "' (D)", ignoreMissingReferencesSpec1
            );
        }

        this.arrayDimensions = mutableInt.getValue();
        int index = 0;
        int index2 = 0;

        for (int i = this.elementCount; index2 < i; i = this.elementCount) {
            this.elements[index].resolveReferences(this.annotationClass, classResolver1, ignoreMissingReferencesSpec1, scriptEnvironment1);
            index2 = ++index;
        }
    }

    public boolean removeDeadLabelTargets(HashSet hashSet, SetMultiMap setMultiMap) {
        return this.typeTarget.unlinkRemovedLabels(hashSet, setMultiMap);
    }

    @Override
    public void collectUsedConstants(char index, int be, UsedConstantsCollector usedConstantsCollector, char bf) {
        this.typeConstant.registerUsage(usedConstantsCollector, this, this.getParent());
        int index2 = 0;
        int bc = 0;

        for (int i = this.elementCount; bc < i; i = this.elementCount) {
            if (index >= 0) {
                this.elements[index2].collectUsedConstants('\u0000', 1103830477, usedConstantsCollector, '鞍');
                index2++;
            }

            bc = index2;
        }

        this.typeTarget.collectUsedConstants('\u0000', 1103830477, usedConstantsCollector, '鞍');
    }

    @Override
    public void writeRemapped(DataOutputStream dataOutputStream, Object map,
            Object scriptEnvironment) throws IOException {
        ScriptEnvironment scriptEnvironment1 = (ScriptEnvironment) scriptEnvironment;
        Map map1 = (Map) map;
        this.typeTarget.writeRemapped(dataOutputStream, map1, scriptEnvironment1);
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

    @Override
    public int getByteLength() {
        int byteLength = this.typeTarget.getByteLength();
        byteLength += 4;
        int index = 0;
        int bc = 0;

        for (int i = this.elementCount; bc < i; i = this.elementCount) {
            byteLength += this.elements[index].getByteLength();
            bc = ++index;
        }

        return byteLength;
    }

    public ClassFileBase getAnnotationClass() {
        return this.annotationClass;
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

    public boolean referencesTypeArguments() {
        return this.typeTarget.requiresSignature();
    }

    @Override
    public boolean isValid() {
        return this.valid;
    }

    @Override
    public void updateAfterClassRename(Object hashMap2, Object hashMap3) {
        HashMap hashMap = (HashMap) hashMap2;
        HashMap hashMap1 = (HashMap) hashMap3;
        if (this.annotationClass != null) {
            String text = ClassFileBase.extractClassName(this.typeConstant.getValue());
            if (!this.annotationClass.getClassName().equals(text)) {
                String value = ClassFileBase.toTypeDescriptor(this.annotationClass.getClassName(), this.arrayDimensions);
                this.typeConstant.setValue(value);
            }
        }

        int index = 0;
        int index2 = index;

        for (int i = this.elementCount; index2 < i; i = this.elementCount) {
            this.elements[index].updateAfterClassRename(hashMap, hashMap1);
            index2 = ++index;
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

            this.typeTarget.collectReferencedClasses(set1);
        }
    }

    public void collectLabelReferences(SetMultiMap setMultiMap) {
        this.typeTarget.registerLabelTargets(setMultiMap);
    }

    @Override
    public void replaceUtf8Constant(ConstantUtf8 constantUtf8, ConstantUtf8 constantUtf81) {
        if (this.typeConstant == constantUtf8) {
            this.typeConstant = constantUtf81;
        }
    }

    public boolean isThrowsTarget() {
        return this.typeTarget.isThrowsTarget();
    }

    public String getErrorMessage() {
        return this.errorMessage;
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

        this.typeTarget.finishReferenceCollection();
    }
}
