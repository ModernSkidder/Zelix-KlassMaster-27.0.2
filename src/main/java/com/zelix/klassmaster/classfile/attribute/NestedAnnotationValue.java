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

public class NestedAnnotationValue extends AnnotationElementValue {
    private static final String INVALID_NESTED_MESSAGE = "Invalid nested annotation : ";
    public AnnotationEntry annotation;

    public NestedAnnotationValue(ClassFileComponent classFileComponent, int value,
            ClassFileInputStream classFileInputStream, ListMultimap listMultimap) throws IOException {
        super(classFileComponent, value);
        this.annotation = AnnotationEntry.read(this, classFileInputStream, listMultimap);
        if (!this.annotation.isValid()) {
            this.setValid();
            StringBuilder stringBuilder = new StringBuilder().append(INVALID_NESTED_MESSAGE);
            AnnotationEntry annotationEntry = this.annotation;
            Integer integer1 = 9539;
            Integer integer = 761259100;
            this.setErrorMessage(stringBuilder.append(annotationEntry.getErrorMessage(0, integer, integer1)).toString());
        }
    }

    @Override
    public int getByteLength() {
        return 1 + this.annotation.getByteLength();
    }

    @Override
    public void updateAfterMethodRename() {
        this.annotation.updateAfterMethodRename();
    }

    @Override
    public void updateAfterFieldRename() {
        this.annotation.updateAfterFieldRename();
    }

    @Override
    public boolean hasClassValue() {
        return false;
    }

    @Override
    public void write(int value, DataOutputStream dataOutputStream, int value2, int bc) throws IOException {
        long bg = ((long) value << 32 | (long) value2 << 48 >>> 32 | (long) bc << 48 >>> 48) ^ 0L;
        int bd = (int) ((((long) value << 32 | (long) value2 << 48 >>> 32 | (long) bc << 48 >>> 48) ^ 0L) >>> 32);
        int be = (int) ((((long) value << 32 | (long) value2 << 48 >>> 32 | (long) bc << 48 >>> 48) ^ 0L) << 32 >>> 48);
        int bf = (int) (bg << 48 >>> 48);
        dataOutputStream.writeByte(this.getTag());
        this.annotation.write(bd, dataOutputStream, (char) be, (char) bf);
    }

    @Override
    public void resolveReferences(Object classResolver, Object ignoreMissingReferencesSpec,
            Object scriptEnvironment) throws ZKMException, IOException {
        ClassResolver classResolver1 = (ClassResolver) classResolver;
        ScriptEnvironment scriptEnvironment1 = (ScriptEnvironment) scriptEnvironment;
        IgnoreMissingReferencesSpec ignoreMissingReferencesSpec1 = (IgnoreMissingReferencesSpec) ignoreMissingReferencesSpec;
        this.annotation.resolveReferences(classResolver1, ignoreMissingReferencesSpec1, scriptEnvironment1);
    }

    @Override
    public void updateAfterClassRename(Object hashMap2, Object hashMap3) {
        HashMap hashMap1 = (HashMap) hashMap2;
        HashMap hashMap = (HashMap) hashMap3;
        this.annotation.updateAfterClassRename(hashMap1, hashMap);
    }

    @Override
    public String getClassValueName() {
        return null;
    }

    @Override
    public void collectReferencedMembers(Object set, Object set5, Object set6, Object set7) {
        Set set1 = (Set) set;
        Set set3 = (Set) set5;
        Set set4 = (Set) set7;
        Set set2 = (Set) set6;
        this.annotation.collectReferencedMembers(set1, set3, set2, set4);
    }

    @Override
    public boolean isArrayOrClassValue() {
        return false;
    }

    @Override
    public void collectReferencedClasses(Object set) {
        Set set1 = (Set) set;
        if (this.isValid()) {
            this.annotation.collectReferencedClasses(set1);
        }
    }

    @Override
    public void collectUsedConstants(char character, int value, UsedConstantsCollector usedConstantsCollector, char bc) {
        this.annotation.collectUsedConstants('\u0000', 1103830477, usedConstantsCollector, '鞍');
    }

    @Override
    public String getValueTypeDescriptor() {
        return this.annotation.getTypeDescriptor();
    }

    @Override
    public void writeRemapped(DataOutputStream dataOutputStream, Object map,
            Object scriptEnvironment) throws IOException {
        ScriptEnvironment scriptEnvironment1 = (ScriptEnvironment) scriptEnvironment;
        Map map1 = (Map) map;
        dataOutputStream.writeByte(this.getTag());
        this.annotation.writeRemapped(dataOutputStream, map1, scriptEnvironment1);
    }

    @Override
    public void replaceUtf8Constant(ConstantUtf8 constantUtf8, ConstantUtf8 constantUtf81) {}
}
