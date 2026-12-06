package com.zelix.klassmaster.classfile.attribute;

import com.zelix.klassmaster.classfile.*;
import com.zelix.klassmaster.classfile.constpool.ConstantPoolEntry;
import com.zelix.klassmaster.classfile.constpool.ConstantUtf8;
import com.zelix.klassmaster.classfile.constpool.UsedConstantsCollector;
import com.zelix.klassmaster.classfile.hierarchy.ClassResolver;
import com.zelix.klassmaster.config.HiddenOptionFlags;
import com.zelix.klassmaster.config.IgnoreMissingReferencesSpec;
import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.script.ScriptEnvironment;
import com.zelix.klassmaster.util.*;

import java.io.DataOutputStream;
import java.io.IOException;
import java.util.*;

public class KotlinMetadataAnnotation extends AnnotationEntry {
    public int kind;
    public String[] data1;
    public String[] data2;
    public String extraString;
    public String packageName;
    public int[] metadataVersion;
    public int[] bytecodeVersion;
    public Integer extraInt;

    public KotlinMetadataAnnotation(ClassFileComponent classFileComponent, int value,
            ConstantPoolEntry constantPoolEntry, ClassFileInputStream classFileInputStream,
            ListMultimap listMultimap) throws IOException {
        super(classFileComponent, value, constantPoolEntry, classFileInputStream, listMultimap);
        int index = 0;
        int bg = 0;

        for (int i = super.elementCount; bg < i; i = super.elementCount) {
            AnnotationElementPair annotationElementPair = super.elements[index];
            AnnotationElementValue annotationElementValue = annotationElementPair.getValue();
            switch (annotationElementPair.getElementName()) {
                case "k":
                    this.kind = ((IntElementValue) annotationElementValue).getIntValue();
                    break;
                case "d1":
                    if (!annotationElementValue.isArrayOrClassValue()) {
                        break;
                    }

                    AnnotationElementValue[] annotationElementValues3 = ((NestedAnnotationElementValue) annotationElementValue).getElementValues();
                    this.data1 = new String[annotationElementValues3.length];

                    for (int j = 0; j < annotationElementValues3.length; j++) {
                        AnnotationElementValue annotationElementValue4 = annotationElementValues3[j];
                        if (annotationElementValue4 instanceof StringElementValue) {
                            StringElementValue stringElementValue3 = (StringElementValue) annotationElementValue4;
                            this.data1[j] = stringElementValue3.getStringValue();
                        }
                    }
                    break;
                case "d2":
                    if (!annotationElementValue.isArrayOrClassValue()) {
                        break;
                    }

                    AnnotationElementValue[] annotationElementValues2 = ((NestedAnnotationElementValue) annotationElementValue).getElementValues();
                    this.data2 = new String[annotationElementValues2.length];

                    for (int j = 0; j < annotationElementValues2.length; j++) {
                        AnnotationElementValue annotationElementValue3 = annotationElementValues2[j];
                        if (annotationElementValue3 instanceof StringElementValue) {
                            StringElementValue stringElementValue2 = (StringElementValue) annotationElementValue3;
                            this.data2[j] = stringElementValue2.getStringValue();
                        }
                    }
                    break;
                case "xs":
                    if (annotationElementValue instanceof StringElementValue) {
                        StringElementValue stringElementValue1 = (StringElementValue) annotationElementValue;
                        this.extraString = stringElementValue1.getStringValue();
                    }
                    break;
                case "pn":
                    if (annotationElementValue instanceof StringElementValue) {
                        StringElementValue stringElementValue = (StringElementValue) annotationElementValue;
                        this.packageName = stringElementValue.getStringValue();
                    }
                    break;
                case "mv":
                    if (!annotationElementValue.isArrayOrClassValue()) {
                        break;
                    }

                    AnnotationElementValue[] annotationElementValues1 = ((NestedAnnotationElementValue) annotationElementValue).getElementValues();
                    this.metadataVersion = new int[annotationElementValues1.length];

                    for (int j = 0; j < annotationElementValues1.length; j++) {
                        AnnotationElementValue annotationElementValue2 = annotationElementValues1[j];
                        if (annotationElementValue2 instanceof IntElementValue) {
                            IntElementValue intElementValue2 = (IntElementValue) annotationElementValue2;
                            this.metadataVersion[j] = intElementValue2.getIntValue();
                        }
                    }
                    break;
                case "bv":
                    if (!annotationElementValue.isArrayOrClassValue()) {
                        break;
                    }

                    AnnotationElementValue[] annotationElementValues = ((NestedAnnotationElementValue) annotationElementValue).getElementValues();
                    this.bytecodeVersion = new int[annotationElementValues.length];

                    for (int j = 0; j < annotationElementValues.length; j++) {
                        AnnotationElementValue annotationElementValue1 = annotationElementValues[j];
                        if (annotationElementValue1 instanceof IntElementValue) {
                            IntElementValue intElementValue1 = (IntElementValue) annotationElementValue1;
                            this.bytecodeVersion[j] = intElementValue1.getIntValue();
                        }
                    }
                    break;
                case "xi":
                    if (annotationElementValue instanceof IntElementValue) {
                        IntElementValue intElementValue = (IntElementValue) annotationElementValue;
                        this.extraInt = intElementValue.getIntValue();
                    }
            }

            bg = ++index;
        }
    }

    @Override
    public void collectReferencedClasses(Object set) {
        Set set1 = (Set) set;
        if (super.valid) {
            if (super.annotationClass != null) {
                set1.add(super.annotationClass);
            }

            int index = 0;
            int index2 = 0;

            for (int i = super.elementCount; index2 < i; i = super.elementCount) {
                super.elements[index].collectReferencedClasses(set1);
                index2 = ++index;
            }
        }
    }

    @Override
    public void writeRemapped(DataOutputStream dataOutputStream, Object map,
            Object scriptEnvironment) throws IOException {
        ScriptEnvironment scriptEnvironment1 = (ScriptEnvironment) scriptEnvironment;
        Map map1 = (Map) map;
        ConstantUtf8 constantUtf8 = (ConstantUtf8) map1.get(super.typeConstant);
        DataOutputStream dataOutputStream1;
        int bd;
        if (constantUtf8 != null) {
            dataOutputStream.writeShort(constantUtf8.getIndex());
            dataOutputStream1 = dataOutputStream;
            bd = super.elementCount;
        } else {
            dataOutputStream.writeShort(super.typeConstant.getIndex());
            dataOutputStream1 = dataOutputStream;
            bd = super.elementCount;
        }

        dataOutputStream1.writeShort(bd);
        int index = 0;
        int index2 = 0;

        for (int i = super.elementCount; index2 < i; i = super.elementCount) {
            super.elements[index].writeRemapped(dataOutputStream, map1, scriptEnvironment1);
            index2 = ++index;
        }
    }

    @Override
    public int getByteLength() {
        return super.getByteLength();
    }

    @Override
    public void replaceUtf8Constant(ConstantUtf8 constantUtf8, ConstantUtf8 constantUtf81) {
        if (super.typeConstant == constantUtf8) {
            super.typeConstant = constantUtf81;
        }
    }

    @Override
    public ClassFileBase getAnnotationClass() {
        return super.annotationClass;
    }

    @Override
    public boolean isValid() {
        return super.isValid();
    }

    @Override
    public void collectReferencedMembers(Set set1, Set set2, Set set3, Set set4) {
        if (super.annotationClass != null && super.annotationClass.isProgramClass()) {
            set1.add((ProgramClass) super.annotationClass);
        }

        int index = 0;
        int index2 = index;

        for (int i = super.elementCount; index2 < i; i = super.elementCount) {
            super.elements[index].collectReferencedMembers(super.annotationClass, set1, set2, set3, set4);
            index2 = ++index;
        }
    }

    @Override
    public String getElementClassValue(String text, boolean flag) {
        int index = 0;
        int index2 = 0;

        for (int i = super.elementCount; index2 < i; i = super.elementCount) {
            String resolvedElementName;
            if (flag) {
                resolvedElementName = super.elements[index].getResolvedElementName();
            } else {
                resolvedElementName = super.elements[index].getElementName();
            }

            if (text.equals(resolvedElementName)) {
                return super.elements[index].getClassValueName();
            }

            index2 = ++index;
        }

        return null;
    }

    @Override
    public String getTypeName() {
        if (super.valid) {
            String value = super.typeConstant.getValue();
            return value.substring(1, value.length() - 1);
        }
        return null;
    }

    @Override
    public String getErrorMessage(Object integer2, Object integer3, Object integer4) {
        int value = (Integer) integer3;
        int value2 = (Integer) integer4;
        long bg = (long) ((Integer) integer2).intValue() << 48 | (long) value << 32 >>> 16;
        long bh = (bg | (long) value2 << 48 >>> 48) ^ 0L;
        int bc = (int) (((bg | (long) value2 << 48 >>> 48) ^ 0L) >>> 48);
        int bd = (int) (((bg | (long) value2 << 48 >>> 48) ^ 0L) << 16 >>> 32);
        int be = (int) (bh << 48 >>> 48);
        char bf = (char) bc;
        Integer integer1 = Integer.valueOf((char) be);
        Integer integer = bd;
        return super.getErrorMessage(Integer.valueOf(bf), integer, integer1);
    }

    @Override
    public String getTypeDescriptor() {
        return super.typeConstant.getValue();
    }

    @Override
    public void updateAfterClassRename(Object context, Object hashMap2) {
        HashMap hashMap = (HashMap) hashMap2;
        if (super.annotationClass != null) {
            String text = ClassFileBase.extractClassName(super.typeConstant.getValue());
            if (!super.annotationClass.getClassName().equals(text)) {
                String value = ClassFileBase.toTypeDescriptor(super.annotationClass.getClassName(), super.arrayDimensions);
                super.typeConstant.setValue(value);
            }

            this.getOwningClass();
            int intValue = 0;
            int index = 0;
            int be = 0;

            for (int i = super.elementCount; be < i; i = super.elementCount) {
                AnnotationElementPair annotationElementPair = super.elements[index];
                AnnotationElementValue annotationElementValue = annotationElementPair.getValue();
                switch (annotationElementPair.getElementName()) {
                    case "k":
                        intValue = ((IntElementValue) annotationElementValue).getIntValue();
                        break;
                    case "d1":
                        if (intValue != 4 || !annotationElementValue.isArrayOrClassValue()) {
                            break;
                        }

                        AnnotationElementValue[] annotationElementValues1 = ((NestedAnnotationElementValue) annotationElementValue).getElementValues();

                        for (int j = 0; j < annotationElementValues1.length; j++) {
                            AnnotationElementValue annotationElementValue2 = annotationElementValues1[j];
                            if (annotationElementValue2 instanceof StringElementValue) {
                                StringElementValue stringElementValue2 = (StringElementValue) annotationElementValue2;
                                String stringValue = stringElementValue2.getStringValue();
                                if (ZKMStringUtils.countChar(stringValue, '/') >= 1) {
                                    BooleanFlag booleanFlag2 = new BooleanFlag();
                                    String stringValue2 = ConstantPoolEntry.remapClassNameString(stringValue, hashMap, booleanFlag2);
                                    if (booleanFlag2.getValue() && !stringValue2.equals(stringValue)) {
                                        stringElementValue2.setStringValue(stringValue2);
                                    }
                                }
                            }
                        }
                        break;
                    case "d2":
                        if (!annotationElementValue.isArrayOrClassValue()) {
                            break;
                        }

                        AnnotationElementValue[] annotationElementValues = ((NestedAnnotationElementValue) annotationElementValue).getElementValues();
                        int bc = 0;

                        for (; bc < annotationElementValues.length; bc++) {
                            AnnotationElementValue annotationElementValue1 = annotationElementValues[bc];
                            if (annotationElementValue1 instanceof StringElementValue) {
                                StringElementValue stringElementValue1 = (StringElementValue) annotationElementValue1;
                                String stringValue3 = stringElementValue1.getStringValue();
                                if (stringValue3.startsWith("(") && stringValue3.indexOf(41) < stringValue3.length() && ZKMStringUtils.countChar(stringValue3, ')') == 1) {
                                    String parameterPart = MethodSignature.getParameterPart(stringValue3);
                                    String returnPart = MethodSignature.getReturnPart(stringValue3);
                                    String text2 = '(' + ConstantPoolEntry.remapDescriptorClassNames(parameterPart.substring(1, parameterPart.length() - 1), hashMap) + ')';
                                    String text3 = ConstantPoolEntry.remapClassNameString(returnPart, hashMap, new BooleanFlag());
                                    if (!text2.equals(parameterPart) || !text3.equals(returnPart)) {
                                        stringElementValue1.setStringValue(text2 + text3);
                                    }
                                } else if (stringValue3.startsWith("L") && stringValue3.endsWith(";") || ZKMStringUtils.countChar(stringValue3, '/') >= 1) {
                                    BooleanFlag booleanFlag1 = new BooleanFlag();
                                    String stringValue4 = ConstantPoolEntry.remapClassNameString(stringValue3, hashMap, booleanFlag1);
                                    if (booleanFlag1.getValue() && !stringValue4.equals(stringValue3)) {
                                        stringElementValue1.setStringValue(stringValue4);
                                    }
                                }
                            }
                        }
                        break;
                    case "xs":
                        if (annotationElementValue instanceof StringElementValue) {
                            StringElementValue stringElementValue = (StringElementValue) annotationElementValue;
                            String stringValue5 = stringElementValue.getStringValue();
                            if (ZKMStringUtils.countChar(stringValue5, '/') >= 1) {
                                BooleanFlag booleanFlag = new BooleanFlag();
                                String stringValue6 = ConstantPoolEntry.remapClassNameString(stringValue5, hashMap, booleanFlag);
                                if (booleanFlag.getValue() && !stringValue6.equals(stringValue5)) {
                                    stringElementValue.setStringValue(stringValue6);
                                }
                            }
                        }
                    case "mv":
                    case "bv":
                    case "pn":
                    case "xi":
                }

                be = ++index;
            }
        }
    }

    @Override
    public void updateAfterFieldRename() {
        if (super.annotationClass != null && super.annotationClass.getOriginalClassName().equals("kotlin/Metadata")) {
            ClassFileBase classFileBase = this.getOwningClass();
            AbstractMethodInfo[] abstractMethodInfos = classFileBase.getDeclaredMethods();
            AbstractFieldInfo[] abstractFieldInfos = classFileBase.getFields();
            HashSet hashSet = ZKMUtils.createHashSet(ZKMUtils.getPrimeCapacity(abstractFieldInfos.length));

            for (AbstractMethodInfo abstractMethodInfo : abstractMethodInfos) {
                hashSet.add(abstractMethodInfo.getOriginalMemberName());
            }

            ListMultimap listMultimap = new ListMultimap(abstractFieldInfos.length);

            for (AbstractFieldInfo abstractFieldInfo : abstractFieldInfos) {
                listMultimap.addValue(abstractFieldInfo.getOriginalMemberName(), abstractFieldInfo);
            }

            int index = 0;
            int bc = 0;

            for (int i = super.elementCount; bc < i; i = super.elementCount) {
                AnnotationElementPair annotationElementPair = super.elements[index];
                if (annotationElementPair.getElementName().equals("d2")) {
                    NestedAnnotationElementValue nestedAnnotationElementValue = (NestedAnnotationElementValue) annotationElementPair.getValue();

                    for (AnnotationElementValue annotationElementValue : nestedAnnotationElementValue.getElementValues()) {
                        if (annotationElementValue instanceof StringElementValue) {
                            StringElementValue stringElementValue = (StringElementValue) annotationElementValue;
                            String stringValue = stringElementValue.getStringValue();
                            List list1 = listMultimap.getValues(stringValue);
                            if (list1 != null && !hashSet.contains(stringValue)) {
                                boolean flag = true;
                                String sourceName = null;
                                Iterator iterator = list1.iterator();

                                while (iterator.hasNext()) {
                                    AbstractFieldInfo abstractFieldInfo1 = (AbstractFieldInfo) iterator.next();
                                    if (sourceName == null) {
                                        sourceName = abstractFieldInfo1.getSourceName();
                                    } else if (!sourceName.equals(abstractFieldInfo1.getSourceName())) {
                                        flag = false;
                                        break;
                                    }
                                }

                                if (flag && !stringValue.equals(sourceName)) {
                                    stringElementValue.setStringValue(sourceName);
                                }
                            }
                        }
                    }
                }

                bc = ++index;
            }
        } else {
            int index2 = 0;
            int be = index2;

            for (int i = super.elementCount; be < i; i = super.elementCount) {
                super.elements[index2].updateAfterFieldRename();
                be = ++index2;
            }
        }
    }

    @Override
    public String getResolvedTypeName() {
        if (super.valid) {
            return super.annotationClass != null ? super.annotationClass.getOriginalClassName() : this.getTypeName();
        }
        return null;
    }

    @Override
    public void updateAfterMethodRename() {
        if ((HiddenOptionFlags.TRANSLATE_KOTLIN || HiddenOptionFlags.TRANSLATE_KOTLIN_METADATA)
                && super.annotationClass != null
                && super.annotationClass.getOriginalClassName().equals("kotlin/Metadata")) {
            ClassFileBase classFileBase = this.getOwningClass();
            AbstractFieldInfo[] abstractFieldInfos = classFileBase.getFields();
            HashSet hashSet = ZKMUtils.createHashSet(ZKMUtils.getPrimeCapacity(abstractFieldInfos.length));

            for (AbstractFieldInfo abstractFieldInfo : abstractFieldInfos) {
                hashSet.add(abstractFieldInfo.getOriginalMemberName());
            }

            AbstractMethodInfo[] abstractMethodInfos = classFileBase.getDeclaredMethods();
            ListMultimap listMultimap = new ListMultimap(abstractMethodInfos.length);

            for (AbstractMethodInfo abstractMethodInfo : abstractMethodInfos) {
                listMultimap.addValue(abstractMethodInfo.getOriginalMemberName(), abstractMethodInfo);
            }

            int index = 0;
            int bc = 0;

            for (int i = super.elementCount; bc < i; i = super.elementCount) {
                AnnotationElementPair annotationElementPair = super.elements[index];
                if (annotationElementPair.getElementName().equals("d2")) {
                    AnnotationElementValue annotationElementValue1 = annotationElementPair.getValue();
                    if (annotationElementValue1.isArrayOrClassValue()) {
                        NestedAnnotationElementValue nestedAnnotationElementValue = (NestedAnnotationElementValue) annotationElementValue1;

                        for (AnnotationElementValue annotationElementValue : nestedAnnotationElementValue.getElementValues()) {
                            if (annotationElementValue instanceof StringElementValue) {
                                StringElementValue stringElementValue = (StringElementValue) annotationElementValue;
                                String stringValue = stringElementValue.getStringValue();
                                List list1 = listMultimap.getValues(stringValue);
                                if (list1 != null && !hashSet.contains(stringValue)) {
                                    boolean flag = true;
                                    String sourceName = null;
                                    Iterator iterator = list1.iterator();

                                    while (iterator.hasNext()) {
                                        AbstractMethodInfo abstractMethodInfo1 = (AbstractMethodInfo) iterator.next();
                                        if (sourceName == null) {
                                            sourceName = abstractMethodInfo1.getSourceName();
                                        } else if (!sourceName.equals(abstractMethodInfo1.getSourceName())) {
                                            flag = false;
                                            break;
                                        }
                                    }

                                    if (flag && !stringValue.equals(sourceName)) {
                                        stringElementValue.setStringValue(sourceName);
                                    }
                                }
                            }
                        }
                    }
                }

                bc = ++index;
            }
        } else {
            int index2 = 0;
            int be = index2;

            for (int i = super.elementCount; be < i; i = super.elementCount) {
                super.elements[index2].updateAfterMethodRename();
                be = ++index2;
            }
        }
    }

    @Override
    public void resolveReferences(ClassResolver classResolver1,
            IgnoreMissingReferencesSpec ignoreMissingReferencesSpec1,
            ScriptEnvironment scriptEnvironment1) throws ZKMException, IOException {
        MutableInt mutableInt = new MutableInt(0);
        String text = ClassFileBase.extractClassName(super.typeConstant.getValue(), mutableInt);
        super.arrayDimensions = mutableInt.getValue();
        if (text != null) {
            super.annotationClass = classResolver1.getClassFile(
                    text, "analyzing annotations in class '" + this.getDisplayLocationName() + "' (C)", ignoreMissingReferencesSpec1
            );
        }

        int index = 0;
        int index2 = 0;

        for (int i = super.elementCount; index2 < i; i = super.elementCount) {
            super.elements[index].resolveReferences(super.annotationClass, classResolver1, ignoreMissingReferencesSpec1, scriptEnvironment1);
            index2 = ++index;
        }
    }

    @Override
    public void collectUsedConstants(char bd, int be, UsedConstantsCollector usedConstantsCollector, char bf) {
        if (super.valid) {
            super.typeConstant.registerUsage(usedConstantsCollector, this, this.getParent());
            int index = 0;
            int index2 = 0;

            for (int i = super.elementCount; index2 < i; i = super.elementCount) {
                super.elements[index].collectUsedConstants('\u0000', 1103830477, usedConstantsCollector, '鞍');
                index2 = ++index;
            }
        }
    }

    @Override
    public void write(int value, DataOutputStream dataOutputStream, int value2, int bc) throws IOException {
        long bj = ((long) value << 32 | (long) value2 << 48 >>> 32 | (long) bc << 48 >>> 48) ^ 0L;
        int bd = (int) ((((long) value << 32 | (long) value2 << 48 >>> 32 | (long) bc << 48 >>> 48) ^ 0L) >>> 32);
        int be = (int) ((((long) value << 32 | (long) value2 << 48 >>> 32 | (long) bc << 48 >>> 48) ^ 0L) << 32 >>> 48);
        int bf = (int) (bj << 48 >>> 48);
        dataOutputStream.writeShort(super.typeConstant.getIndex());
        dataOutputStream.writeShort(super.elementCount);
        int bg = 0;
        int bi = 0;

        for (int i = super.elementCount; bi < i; i = super.elementCount) {
            super.elements[bg].write(bd, dataOutputStream, (char) be, (char) bf);
            bi = ++bg;
        }
    }
}
