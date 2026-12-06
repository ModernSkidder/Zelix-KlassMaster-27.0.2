package com.zelix.klassmaster.classfile.attribute;

import com.zelix.klassmaster.classfile.*;
import com.zelix.klassmaster.classfile.constpool.ConstantPoolEntry;
import com.zelix.klassmaster.classfile.constpool.ConstantUtf8;
import com.zelix.klassmaster.classfile.constpool.UsedConstantsCollector;
import com.zelix.klassmaster.classfile.hierarchy.ClassHierarchyNode;
import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.util.BooleanFlag;
import com.zelix.klassmaster.util.ListMultimap;
import com.zelix.klassmaster.util.TwoKeyMap;

import java.io.DataOutputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public class StringElementValue extends AnnotationElementValue {
    public static TwoKeyMap specialElementKinds = new TwoKeyMap();

    static {
        specialElementKinds.putValue("org/springframework/context/annotation/ComponentScan", "basePackages", AnnotationNameKind.PACKAGE);
        specialElementKinds.putValue("org/springframework/context/annotation/ComponentScan", "value", AnnotationNameKind.PACKAGE);
        specialElementKinds.putValue("javax/xml/bind/annotation/XmlType", "propOrder", AnnotationNameKind.FIELD);
    }

    public FieldInfo referencedField;
    public ConstantUtf8 stringConstant;

    public StringElementValue(ClassFileComponent classFileComponent, int value,
            ClassFileInputStream classFileInputStream, ListMultimap listMultimap) throws IOException {
        super(classFileComponent, value);
        int value2 = classFileInputStream.readUnsignedShort();
        ConstantPoolEntry constantPoolEntry = this.getConstantPoolEntry(value2);
        if (constantPoolEntry != null && constantPoolEntry instanceof ConstantUtf8) {
            this.stringConstant = (ConstantUtf8) constantPoolEntry;
            listMultimap.addValue(this.stringConstant, this);
        } else {
            this.setValid();
            this.setErrorMessage("Invalid component string constant index : " + value2 + (constantPoolEntry != null ? " : tag=" + constantPoolEntry.getTag() : ""));
        }
    }

    @Override
    public void collectReferencedClasses(Object set) {
        if (this.isValid()) {
            String text = ConstantPoolEntry.parseClassNameCandidate(this.stringConstant.getValue());
            if (text != null) {
                ClassFileBase classFileBase = ClassHierarchyNode.findClassFile(text);
                if (classFileBase != null) {
                    ((Set) set).add(classFileBase);
                }
            }
        }
    }

    @Override
    public void updateAfterClassRename(Object hashMap2, Object hashMap3) {
        HashMap hashMap = (HashMap) hashMap3;
        HashMap hashMap1 = (HashMap) hashMap2;
        AnnotationNameKind annotationNameKind = (AnnotationNameKind) specialElementKinds.getValue(this.getAnnotationTypeName(), this.getElementName());
        boolean flag = annotationNameKind != null && annotationNameKind.equals(AnnotationNameKind.PACKAGE);
        String value = this.stringConstant.getValue();
        if (flag) {
            String value2 = ConstantPoolEntry.remapQualifiedName(value, hashMap1, true);
            if (!value2.equals(value)) {
                this.stringConstant.setValue(value2);
            }
        } else if (annotationNameKind != AnnotationNameKind.FIELD) {
            BooleanFlag booleanFlag = new BooleanFlag();
            String value3 = ConstantPoolEntry.remapClassNameString(value, hashMap, booleanFlag);
            if (!value3.equals(value)) {
                this.stringConstant.setValue(value3);
            } else if (!booleanFlag.getValue()) {
                value3 = ConstantPoolEntry.remapQualifiedName(value, hashMap1, false);
                if (!value3.equals(value)) {
                    this.stringConstant.setValue(value3);
                }
            }
        }
    }

    @Override
    public void writeRemapped(DataOutputStream dataOutputStream, Object map, Object context) throws IOException {
        dataOutputStream.writeByte(this.getTag());
        ConstantUtf8 constantUtf8 = (ConstantUtf8) ((Map) map).get(this.stringConstant);
        if (constantUtf8 != null) {
            dataOutputStream.writeShort(constantUtf8.getIndex());
        } else {
            dataOutputStream.writeShort(this.stringConstant.getIndex());
        }
    }

    @Override
    public void replaceUtf8Constant(ConstantUtf8 constantUtf8, ConstantUtf8 constantUtf81) {
        if (this.stringConstant == constantUtf8) {
            this.stringConstant = constantUtf81;
        }
    }

    @Override
    public String getValueTypeDescriptor() {
        return "Ljava/lang/String;";
    }

    @Override
    public void resolveReferences(Object context, Object context2, Object context3) throws ZKMException, IOException {
        AnnotationNameKind annotationNameKind = (AnnotationNameKind) specialElementKinds.getValue(this.getAnnotationTypeName(), this.getElementName());
        if (annotationNameKind != null && annotationNameKind == AnnotationNameKind.FIELD) {
            FieldInfo fieldInfo = this.findReferencedField();
            if (fieldInfo != null) {
                this.referencedField = fieldInfo;
            }
        }
    }

    @Override
    public int getByteLength() {
        return 3;
    }

    public String getStringValue() {
        return this.stringConstant.getValueString();
    }

    public void setStringValue(String value) {
        this.stringConstant.setValue(value);
    }

    @Override
    public boolean isArrayOrClassValue() {
        return false;
    }

    @Override
    public boolean hasClassValue() {
        return false;
    }

    public FieldInfo findReferencedField() {
        ClassFileBase classFileBase = this.getOwningClass();
        if (classFileBase.isProgramClass()) {
            AbstractFieldInfo[] abstractFieldInfos = classFileBase.findFieldsByName(this.stringConstant.getValueString());
            if (abstractFieldInfos.length == 1) {
                return (FieldInfo) abstractFieldInfos[0];
            }
        }

        return null;
    }

    @Override
    public String getClassValueName() {
        return null;
    }

    @Override
    public void collectReferencedMembers(Object set, Object context, Object set2, Object context2) {
        String text = ConstantPoolEntry.parseClassNameCandidate(this.stringConstant.getValue());
        TwoKeyMap twoKeyMap;
        if (text != null) {
            if (ClassHierarchyNode.isProgramClassName(text)) {
                ((Set) set).add(ClassHierarchyNode.findProgramClass(text));
                twoKeyMap = specialElementKinds;
            } else {
                twoKeyMap = specialElementKinds;
            }
        } else {
            twoKeyMap = specialElementKinds;
        }

        if ((AnnotationNameKind) twoKeyMap.getValue(this.getAnnotationTypeName(), this.getElementName()) == AnnotationNameKind.FIELD) {
            FieldInfo fieldInfo = this.findReferencedField();
            if (fieldInfo != null) {
                ((Set) set2).add(fieldInfo);
            }
        }
    }

    @Override
    public void updateAfterFieldRename() {
        if (this.referencedField != null && !this.referencedField.getSourceName().equals(this.stringConstant.getValue())) {
            this.stringConstant.setValue(this.referencedField.getSourceName());
        }
    }

    @Override
    public void updateAfterMethodRename() {}

    @Override
    public void collectUsedConstants(char character, int value, UsedConstantsCollector usedConstantsCollector, char bc) {
        this.stringConstant.registerUsage(usedConstantsCollector, this, this.getParent());
    }

    @Override
    public void write(int value, DataOutputStream dataOutputStream, int value2, int bc) throws IOException {
        dataOutputStream.writeByte(this.getTag());
        dataOutputStream.writeShort(this.stringConstant.getIndex());
    }
}
