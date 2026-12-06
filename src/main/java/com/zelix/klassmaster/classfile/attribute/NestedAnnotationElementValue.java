package com.zelix.klassmaster.classfile.attribute;

import com.zelix.klassmaster.classfile.ClassFileComponent;
import com.zelix.klassmaster.classfile.ClassFileInputStream;
import com.zelix.klassmaster.classfile.constpool.ConstantUtf8;
import com.zelix.klassmaster.classfile.constpool.UsedConstantsCollector;
import com.zelix.klassmaster.classfile.hierarchy.ClassResolver;
import com.zelix.klassmaster.config.IgnoreMissingReferencesSpec;
import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.script.ScriptEnvironment;
import com.zelix.klassmaster.util.ListMultimap;

import java.io.DataOutputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public class NestedAnnotationElementValue extends AnnotationElementValue {
    private static final String INVALID_NESTED_MESSAGE = "Invalid nested annotation : ";
    public AnnotationElementValue[] elementValues;

    public NestedAnnotationElementValue(ClassFileComponent classFileComponent, int value,
            ClassFileInputStream classFileInputStream, ListMultimap listMultimap) throws IOException {
        super(classFileComponent, value);
        int count = classFileInputStream.readUnsignedShort();
        this.elementValues = new AnnotationElementValue[count];

        for (int i = 0; i < count; i++) {
            AnnotationElementValue annotationElementValue = AnnotationElementValue.readElementValue(this, classFileInputStream, listMultimap);
            if (!annotationElementValue.isValid()) {
                this.setValid();
                this.setErrorMessage(INVALID_NESTED_MESSAGE + annotationElementValue.getErrorMessage());
                return;
            }

            this.elementValues[i] = annotationElementValue;
        }
    }

    @Override
    public void updateAfterClassRename(Object hashMap2, Object hashMap3) {
        HashMap hashMap1 = (HashMap) hashMap3;
        HashMap hashMap = (HashMap) hashMap2;
        int index = 0;
        int index2 = 0;

        for (AnnotationElementValue[] annotationElementValues = this.elementValues;
             index2 < annotationElementValues.length;
             annotationElementValues = this.elementValues
        ) {
            this.elementValues[index].updateAfterClassRename(hashMap, hashMap1);
            index2 = ++index;
        }
    }

    @Override
    public void updateAfterFieldRename() {
        int index = 0;
        int index2 = 0;

        for (AnnotationElementValue[] annotationElementValues = this.elementValues;
             index2 < annotationElementValues.length;
             annotationElementValues = this.elementValues
        ) {
            this.elementValues[index].updateAfterFieldRename();
            index2 = ++index;
        }
    }

    @Override
    public void collectReferencedMembers(Object set, Object set5, Object set6, Object set7) {
        Set set4 = (Set) set6;
        Set set2 = (Set) set;
        Set set1 = (Set) set7;
        Set set3 = (Set) set5;
        int index = 0;
        int index2 = 0;

        for (AnnotationElementValue[] annotationElementValues = this.elementValues;
             index2 < annotationElementValues.length;
             annotationElementValues = this.elementValues
        ) {
            this.elementValues[index].collectReferencedMembers(set2, set3, set4, set1);
            index2 = ++index;
        }
    }

    @Override
    public String getValueTypeDescriptor() {
        String valueTypeDescriptor = null;
        int index = 0;
        int index2 = 0;

        for (AnnotationElementValue[] annotationElementValues = this.elementValues;
             index2 < annotationElementValues.length;
             annotationElementValues = this.elementValues
        ) {
            if (index == 0) {
                valueTypeDescriptor = this.elementValues[index].getValueTypeDescriptor();
                if (valueTypeDescriptor == null) {
                    return null;
                }
            } else {
                String valueTypeDescriptor2 = this.elementValues[index].getValueTypeDescriptor();
                if (valueTypeDescriptor2 == null || !valueTypeDescriptor.equals(valueTypeDescriptor2)) {
                    return null;
                }
            }

            index2 = ++index;
        }

        return valueTypeDescriptor != null ? "[" + valueTypeDescriptor : null;
    }

    public AnnotationElementValue[] getElementValues() {
        return this.elementValues;
    }

    @Override
    public void collectReferencedClasses(Object set) {
        Set set1 = (Set) set;
        if (this.isValid()) {
            int index = 0;
            int index2 = index;

            for (AnnotationElementValue[] annotationElementValues = this.elementValues;
                 index2 < annotationElementValues.length;
                 annotationElementValues = this.elementValues
            ) {
                this.elementValues[index].collectReferencedClasses(set1);
                index2 = ++index;
            }
        }
    }

    @Override
    public void resolveReferences(Object classResolver, Object ignoreMissingReferencesSpec,
            Object scriptEnvironment) throws ZKMException, IOException {
        ClassResolver classResolver1 = (ClassResolver) classResolver;
        ScriptEnvironment scriptEnvironment1 = (ScriptEnvironment) scriptEnvironment;
        IgnoreMissingReferencesSpec ignoreMissingReferencesSpec1 = (IgnoreMissingReferencesSpec) ignoreMissingReferencesSpec;
        int index = 0;
        int index2 = 0;

        for (AnnotationElementValue[] annotationElementValues = this.elementValues;
             index2 < annotationElementValues.length;
             annotationElementValues = this.elementValues
        ) {
            this.elementValues[index].resolveReferences(classResolver1, ignoreMissingReferencesSpec1, scriptEnvironment1);
            index2 = ++index;
        }
    }

    @Override
    public boolean isArrayOrClassValue() {
        return true;
    }

    @Override
    public void write(int value, DataOutputStream dataOutputStream, int value2, int bc) throws IOException {
        long bi = ((long) value << 32 | (long) value2 << 48 >>> 32 | (long) bc << 48 >>> 48) ^ 0L;
        int bd = (int) ((((long) value << 32 | (long) value2 << 48 >>> 32 | (long) bc << 48 >>> 48) ^ 0L) >>> 32);
        int be = (int) ((((long) value << 32 | (long) value2 << 48 >>> 32 | (long) bc << 48 >>> 48) ^ 0L) << 32 >>> 48);
        int bf = (int) (bi << 48 >>> 48);
        dataOutputStream.writeByte(this.getTag());
        dataOutputStream.writeShort(this.elementValues.length);
        int bg = 0;
        int bh = 0;
        AnnotationElementValue[] annotationElementValues = this.elementValues;

        while (true) {
            if (bh < annotationElementValues.length) {
                this.elementValues[bg].write(bd, dataOutputStream, (char) be, (char) bf);
            } else if (bc > 0) {
                return;
            }

            bh = ++bg;
            annotationElementValues = this.elementValues;
        }
    }

    @Override
    public String getClassValueName() {
        return null;
    }

    @Override
    public void collectUsedConstants(char bd, int index, UsedConstantsCollector usedConstantsCollector, char be) {
        int index2 = 0;
        int bc = 0;
        AnnotationElementValue[] annotationElementValues = this.elementValues;

        while (true) {
            if (bc < annotationElementValues.length) {
                this.elementValues[index2].collectUsedConstants('\u0000', 1103830477, usedConstantsCollector, '鞍');
            } else if (index > 0) {
                return;
            }

            bc = ++index2;
            annotationElementValues = this.elementValues;
        }
    }

    @Override
    public boolean hasClassValue() {
        return false;
    }

    @Override
    public void writeRemapped(DataOutputStream dataOutputStream, Object map,
            Object scriptEnvironment) throws IOException {
        Map map1 = (Map) map;
        ScriptEnvironment scriptEnvironment1 = (ScriptEnvironment) scriptEnvironment;
        dataOutputStream.writeByte(this.getTag());
        dataOutputStream.writeShort(this.elementValues.length);
        int index = 0;
        int index2 = 0;

        for (AnnotationElementValue[] annotationElementValues = this.elementValues;
             index2 < annotationElementValues.length;
             annotationElementValues = this.elementValues
        ) {
            this.elementValues[index].writeRemapped(dataOutputStream, map1, scriptEnvironment1);
            index2 = ++index;
        }
    }

    @Override
    public void updateAfterMethodRename() {
        int index = 0;
        int index2 = 0;

        for (AnnotationElementValue[] annotationElementValues = this.elementValues;
             index2 < annotationElementValues.length;
             annotationElementValues = this.elementValues
        ) {
            this.elementValues[index].updateAfterMethodRename();
            index2 = ++index;
        }
    }

    @Override
    public int getByteLength() {
        int value = 1;
        value += 2;
        int index = 0;
        int bc = 0;

        for (AnnotationElementValue[] annotationElementValues = this.elementValues;
             bc < annotationElementValues.length;
             annotationElementValues = this.elementValues
        ) {
            value += this.elementValues[index].getByteLength();
            bc = ++index;
        }

        return value;
    }

    @Override
    public void replaceUtf8Constant(ConstantUtf8 constantUtf8, ConstantUtf8 constantUtf81) {}
}
