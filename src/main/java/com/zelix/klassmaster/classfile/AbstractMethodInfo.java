package com.zelix.klassmaster.classfile;

import com.zelix.klassmaster.classfile.attribute.*;
import com.zelix.klassmaster.classfile.constpool.AbstractConstantPool;
import com.zelix.klassmaster.classfile.constpool.ConstantPoolEntry;
import com.zelix.klassmaster.classfile.constpool.ConstantUtf8;
import com.zelix.klassmaster.classfile.hierarchy.ClassMemberLookup;
import com.zelix.klassmaster.classfile.hierarchy.MethodOverrideAnalyzer;
import com.zelix.klassmaster.classfile.insn.MethodBytecode;
import com.zelix.klassmaster.classfile.insn.MethodKey;
import com.zelix.klassmaster.engine.ProcessingStatistics;
import com.zelix.klassmaster.exceptions.ClassFileFormatException;
import com.zelix.klassmaster.exceptions.ClassFileLoadException;
import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.exceptions.ZKMProcessingException;
import com.zelix.klassmaster.obfuscator.parameters.ChangedMethodDescriptor;
import com.zelix.klassmaster.util.EmptyEnumeration;
import com.zelix.klassmaster.util.ListMultimap;
import com.zelix.klassmaster.util.MutableInt;
import com.zelix.klassmaster.util.ZKMUtils;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.*;
import java.util.Map.Entry;

public abstract class AbstractMethodInfo extends MemberInfo {
    public List parameterTypes;
    public String methodName;
    public boolean lambdaImplementation;
    public boolean placeholder;
    public String lowerCaseName;
    public String descriptor;
    public int codeAttributeIndex_int = -1;
    public int exceptionsAttributeIndex = -1;
    public int lambdaArgCount = -1;

    public AbstractMethodInfo(ClassFileComponent classFileComponent, ClassFileInputStream classFileInputStream,
            ListMultimap listMultimap) throws ClassFileFormatException, IOException {
        super(classFileComponent, classFileInputStream, listMultimap);
        this.cacheNameAndDescriptor();
    }

    public AbstractMethodInfo(ClassFileBase classFileBase, ConstantUtf8 constantUtf8, ConstantUtf8 constantUtf81,
            Attribute[] attributes1, int value) {
        super(classFileBase, constantUtf8, constantUtf81, attributes1, value);
        this.cacheNameAndDescriptor();
    }

    public AbstractMethodInfo(ClassFileComponent classFileComponent, ClassFileInputStream classFileInputStream,
            ListMultimap listMultimap, PrintWriter printWriter) throws ClassFileFormatException, IOException {
        super(classFileComponent, classFileInputStream, listMultimap, printWriter);
        this.cacheNameAndDescriptor();
    }

    public static String formatMethodSignature(String text, String text2) {
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append(text);
        stringBuilder.append('(');
        List list1 = ConstantPoolEntry.parseParameterTypes(text2, true);
        int count = list1.size();

        for (int i = 0; i < count; i++) {
            String text3 = (String) list1.get(i);
            stringBuilder.append(ConstantPoolEntry.descriptorToJavaType(text3));
            if (i < count - 1) {
                stringBuilder.append(", ");
            }
        }

        stringBuilder.append(')');
        return stringBuilder.toString();
    }

    public static int getSlotSize(String text) {
        if (text.equals("D")) {
            return 2;
        }
        return text.equals("J") ? 2 : 1;
    }

    public static void sortMostSpecificFirst(String[] strings,
            ClassMemberLookup classMemberLookup1) throws ZKMException, IOException {
        for (int i = 0; i < strings.length - 1; i++) {
            int index = i;
            String text = strings[i];

            for (int j = i + 1; j < strings.length; j++) {
                String text2 = strings[j];
                if (classMemberLookup1.isSubclass(text2, text) || classMemberLookup1.implementsInterface(text2, text)) {
                    index = j;
                    text = text2;
                }
            }

            if (index > i) {
                strings[index] = strings[i];
                strings[i] = text;
            }
        }
    }

    public static AbstractMethodInfo selectMostSpecificReturnType(AbstractMethodInfo[] abstractMethodInfos,
            ClassMemberLookup classMemberLookup1) throws ZKMException, IOException {
        if (abstractMethodInfos != null && abstractMethodInfos.length != 0) {
            if (abstractMethodInfos.length == 1) {
                return abstractMethodInfos[0];
            }

            HashMap hashMap = ZKMUtils.createHashMap();
            int value = 0;
            String[] strings = new String[abstractMethodInfos.length];

            for (int i = 0; i < abstractMethodInfos.length; i++) {
                String returnDescriptor = abstractMethodInfos[i].getReturnDescriptor();
                int bc = 0;

                while (returnDescriptor.charAt(bc) == '[') {
                    bc++;
                }

                if (i == 0) {
                    value = bc;
                } else if (bc != value) {
                    return null;
                }

                if (bc > 0) {
                    returnDescriptor = returnDescriptor.substring(bc);
                }

                if (returnDescriptor.endsWith(";")) {
                    returnDescriptor = returnDescriptor.substring(1, returnDescriptor.length() - 1);
                }

                strings[i] = returnDescriptor;
            }

            int bd;
            try {
                sortMostSpecificFirst(strings, classMemberLookup1);
                bd = 0;
            } catch (ClassFileLoadException classFileLoadException) {
                return null;
            }

            while (true) {
                try {
                    if (bd >= strings.length - 1) {
                        return (AbstractMethodInfo) hashMap.get(strings[0]);
                    }

                    if (!classMemberLookup1.isSubclass(strings[bd], strings[bd + 1]) && !classMemberLookup1.implementsInterface(strings[bd], strings[bd + 1])) {
                        return null;
                    }
                } catch (ClassFileLoadException classFileLoadException1) {
                    return null;
                }

                bd++;
            }
        } else {
            return null;
        }
    }

    @Override
    public boolean isField() {
        return false;
    }

    public final boolean isParameterSlotsShuffled() {
        return this.hasStateFlag(8);
    }

    public final boolean hasChangedParameters() {
        return this.hasStateFlag(2);
    }

    public final MethodSignature getSignature() {
        return new MethodSignature(this.getJvmName(), this.getDescriptor());
    }

    public void addToInheritedMethods(MethodOverrideAnalyzer methodOverrideAnalyzer, Map map1, boolean flag,
            Object context) {
        if (!this.isConstructor() && !this.isStaticInitializer() && !this.isStatic() && (this.isAbstract() || !this.isStrictlyPrivate())) {
            MethodSignature methodSignature1 = this.getSignature();
            ClassFileBase classFileBase = (ClassFileBase) map1.put(methodSignature1, context);
            if (classFileBase != null) {
                map1.put(methodSignature1, classFileBase);
            }

            if (flag) {
                methodOverrideAnalyzer.reserveSignature(methodSignature1);
            }
        }
    }

    public final boolean hadMethodParameters() {
        return this.hasStateFlag(32);
    }

    public final boolean isConstructor() {
        return this.methodName.equals("<init>");
    }

    public abstract void collectCodeTypeReferences(Set set1, Set set2, Set set3, Set set4) throws ZKMProcessingException;

    public final void setHadLocalVariableTable(boolean flag) {
        this.setStateFlag(16);
    }

    public String getOriginalNameWithParameters() {
        return this.getOriginalMemberName() + MethodSignature.formatParameterTypes(this.getOriginalParameterDescriptor(), null);
    }

    public void cacheNameAndDescriptor() {
        if (this.isValid()) {
            this.descriptor = this.descriptorConstant.getValue();
            this.methodName = this.nameConstant.getValue();
            this.lowerCaseName = this.getSourceName().toLowerCase();
            this.parameterTypes = ConstantPoolEntry.parseParameterTypes(this.descriptor, true);
        }
    }

    @Override
    public String toOriginalDisplayString() {
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append(ConstantPoolEntry.descriptorToJavaType(this.getOriginalDescriptor()));
        stringBuilder.append(" ");
        stringBuilder.append(this.getOriginalMemberName());
        stringBuilder.append('(');
        List list1 = ConstantPoolEntry.parseParameterTypes(this.getOriginalDescriptor(), false);

        for (int i = 0; i < list1.size(); i++) {
            stringBuilder.append(ConstantPoolEntry.descriptorToJavaType((String) list1.get(i)));
            stringBuilder.append(i < list1.size() - 1 ? ", " : "");
        }

        stringBuilder.append(')');
        return stringBuilder.toString();
    }

    public boolean isLambdaImplementation() {
        return this.lambdaImplementation;
    }

    public String getParameterDescriptor() {
        int value = this.descriptor.lastIndexOf(41);
        return this.descriptor.substring(0, value + 1);
    }

    public int getCreationKind() {
        return this.creationKind;
    }

    public ArrayList getExceptionClassNames() {
        ArrayList arrayList = new ArrayList();
        ExceptionsAttribute exceptionsAttribute = null;
        if (this.exceptionsAttributeIndex != -1) {
            exceptionsAttribute = (ExceptionsAttribute) this.attributes[this.exceptionsAttributeIndex];
        }

        if (exceptionsAttribute != null) {
            for (int i = 0; i < exceptionsAttribute.getExceptionCount(); i++) {
                arrayList.add(exceptionsAttribute.getExceptionClass(i).getClassName());
            }
        }

        return arrayList;
    }

    public final List getWidenedParameterTypes() {
        List list1 = ConstantPoolEntry.getParameterTypes(this.descriptor);
        int count = list1.size();

        for (int i = 0; i < count; i++) {
            String text = (String) list1.get(i);
            if (text.equals("B") || text.equals("C") || text.equals("S") || text.equals("Z")) {
                list1.set(i, "I");
            }
        }

        return list1;
    }

    public String getReturnTypeName() {
        return ConstantPoolEntry.descriptorToJavaType(this.descriptor, false, true);
    }

    public void updateParameterAnnotations(ChangedMethodDescriptor changedMethodDescriptor) {
        for (int i = 0; i < this.attributeCount; i++) {
            if (this.attributes[i] instanceof ParameterAnnotationsAttribute) {
                ((ParameterAnnotationsAttribute) this.attributes[i]).insertAddedParameters(changedMethodDescriptor);
            }
        }
    }

    public final void collectStatistics(ProcessingStatistics processingStatistics1) {
        if (this.codeAttributeIndex_int != -1) {
            ((CodeAttributeBody) this.attributes[this.codeAttributeIndex_int]).recordStatistics(processingStatistics1);
        }
    }

    public final void markVarargs() {
        this.accessFlags.markVarargs();
    }

    @Override
    public String getJvmName() {
        return this.methodName;
    }

    public String getOriginalParameterDescriptor() {
        int value = this.originalDescriptor.lastIndexOf(41);
        return this.originalDescriptor.substring(0, value + 1);
    }

    public abstract MethodBytecode getBytecode() throws ZKMProcessingException;

    public MethodSignature getOriginalSignature() {
        return new MethodSignature(this.getOriginalName(), this.getOriginalDescriptor());
    }

    public String getNameWithParameters(HashMap hashMap) {
        return this.getSourceName() + MethodSignature.formatParameterTypes(this.getParameterDescriptor(), hashMap);
    }

    public List getParameterTypes() {
        return this.parameterTypes != null ? Collections.unmodifiableList(this.parameterTypes) : Collections.emptyList();
    }

    public int getLambdaArgCount() {
        return this.lambdaArgCount;
    }

    public void setLambdaArgCount(int lambdaArgCount) {
        this.lambdaArgCount = lambdaArgCount;
    }

    public final boolean isStaticInitializer() {
        return this.methodName.equals("<clinit>");
    }

    @Override
    public final String getDescriptor() {
        return this.descriptor;
    }

    @Override
    public final void setDescriptor(String descriptor2) throws ZKMException, IOException {
        this.descriptor = descriptor2;
        this.parameterTypes = ConstantPoolEntry.parseParameterTypes(this.descriptor, true);
        super.setDescriptor(descriptor2);
    }

    public final String getSourceNameAndDescriptor() {
        return this.getSourceName() + this.getDescriptor();
    }

    public final String buildDeclarationWithParamNames(Map map1) {
        return this.buildDeclaration(true, map1);
    }

    public boolean hasLambdaArgCount() {
        return this.lambdaArgCount > -1;
    }

    @Override
    public String getLowerCaseName() {
        return this.lowerCaseName;
    }

    @Override
    public final boolean isBridge() {
        return this.accessFlags.isBridge();
    }

    public final String getNameAndDescriptor() {
        return this.methodName + this.descriptor;
    }

    public final void setParameterSlotsShuffled() {
        this.setStateFlag(8);
    }

    public final void setVarargs() {
        this.accessFlags.setVarargs();
    }

    public int getParameterCount() {
        return this.parameterTypes != null ? this.parameterTypes.size() : 0;
    }

    @Override
    public String toDisplayString() {
        return this.getModifierString() + this.getSignature().toDisplayString();
    }

    public Enumeration enumerateParameterAnnotationTypes(int value) {
        HashSet hashSet = null;

        for (int i = 0; i < this.attributeCount; i++) {
            if (hashSet == null) {
                hashSet = ZKMUtils.createHashSet(13);
            }

            if (this.attributes[i] instanceof ParameterAnnotationsAttribute) {
                String[] strings = ((ParameterAnnotationsAttribute) this.attributes[i]).getOriginalAnnotationTypes(value);

                for (int j = 0; j < strings.length; j++) {
                    hashSet.add(strings[j]);
                }
            }
        }

        return hashSet == null ? new EmptyEnumeration() : Collections.enumeration(hashSet);
    }

    public MethodKey toMethodKey() {
        return new MethodKey(this.getOwnerClassName(), this.getJvmName(), this.getDescriptor());
    }

    public final void setHadMethodParameters() {
        this.setStateFlag(32);
    }

    public final String buildDeclaration() {
        return this.buildDeclaration(true);
    }

    public final String buildDeclaration(boolean flag) {
        return this.buildDeclaration(flag, (Map) null);
    }

    public final void setBridge() {
        this.accessFlags.setBridge();
    }

    public void updateMethodParametersAttribute(ChangedMethodDescriptor changedMethodDescriptor,
            AbstractConstantPool abstractConstantPool, List list1) {
        for (int i = 0; i < this.attributeCount; i++) {
            if (this.attributes[i] instanceof MethodParametersAttribute) {
                MethodParametersAttribute methodParametersAttribute = (MethodParametersAttribute) this.attributes[i];
                this.getWidenedParameterTypes();
                this.isStatic();
                AbstractConstantPool abstractConstantPool1 = abstractConstantPool;
                methodParametersAttribute.insertAddedParameters(changedMethodDescriptor, abstractConstantPool1, list1);
                break;
            }
        }
    }

    public Enumeration enumerateDeclaredParameterAnnotationTypes(int value) {
        HashSet hashSet = null;

        for (int i = 0; i < this.attributeCount; i++) {
            if (hashSet == null) {
                hashSet = ZKMUtils.createHashSet(13);
            }

            if (this.attributes[i] instanceof ParameterAnnotationsAttribute) {
                String[] strings = ((ParameterAnnotationsAttribute) this.attributes[i]).getAnnotationTypes(value);

                for (int j = 0; j < strings.length; j++) {
                    hashSet.add(strings[j]);
                }
            }
        }

        return hashSet == null ? new EmptyEnumeration() : Collections.enumeration(hashSet);
    }

    public final int getArgumentSlotCount() {
        int index = this.accessFlags.isStatic() ? 0 : 1;

        for (int i = 0; i < this.parameterTypes.size(); i++) {
            if (((String) this.parameterTypes.get(i)).equals("D")) {
                index += 2;
            } else if (((String) this.parameterTypes.get(i)).equals("J")) {
                index += 2;
            } else {
                index++;
            }
        }

        return index;
    }

    public final void setHasChangedParameters() {
        this.setStateFlag(2);
    }

    public List getParameterTypeNames() {
        return ConstantPoolEntry.getParameterJavaTypes(this.descriptor);
    }

    public final boolean isVarargs() {
        return this.accessFlags.isVarargs();
    }

    public void markLambdaImplementation() {
        this.lambdaImplementation = true;
    }

    @Override
    public final void setName(String name) throws ZKMException, IOException {
        if (this.isConstructor()) {
            this.setChanged();
            this.notifyObservers(new MutableInt(0), this, null);
        } else {
            this.methodName = name;
            super.setName(name);
        }

        this.lowerCaseName = this.getSourceName().toLowerCase();
    }

    public final boolean isNameChanged() {
        return this.hasStateFlag(4);
    }

    public final void setNameChanged(boolean flag) {
        if (flag) {
            this.setStateFlag(4);
        } else {
            this.clearStateFlag(4);
        }
    }

    public final String buildDeclaration(boolean flag, Map map1) {
        String[] strings = null;
        String text;
        if (map1 != null) {
            int count = 0;
            Iterator iterator = map1.keySet().iterator();

            while (iterator.hasNext()) {
                Integer integer = (Integer) iterator.next();
                if (integer > count) {
                    count = integer;
                }
            }

            strings = new String[count + 1];
            iterator = map1.entrySet().iterator();

            while (iterator.hasNext()) {
                Entry entry = (Entry) iterator.next();
                strings[((Integer) (entry.getKey()))] = (String) entry.getValue();
            }

            text = "local";
        } else {
            text = "local";
        }

        String text2 = text;
        StringBuilder stringBuilder = new StringBuilder();
        int index = this.accessFlags.isStatic() ? 0 : 1;

        for (int i = 0; i < this.parameterTypes.size(); i++) {
            if (flag) {
                stringBuilder.append(ConstantPoolEntry.descriptorToJavaType((String) this.parameterTypes.get(i)));
                stringBuilder.append(" ");
                if (strings != null && strings.length > index && strings[index] != null) {
                    stringBuilder.append(strings[index]);
                } else {
                    stringBuilder.append(text2 + index);
                }

                if (i < this.parameterTypes.size() - 1) {
                    stringBuilder.append(", ");
                }

                index += getSlotSize((String) this.parameterTypes.get(i));
            } else {
                stringBuilder.append(ConstantPoolEntry.descriptorToJavaType((String) this.parameterTypes.get(i)));
                stringBuilder.append(i < this.parameterTypes.size() - 1 ? ", " : "");
            }
        }

        String modifierString;
        if (this.methodName.equals("<init>")) {
            modifierString = this.accessFlags.getModifierString() + this.getClassSimpleName() + "(" + stringBuilder + ")";
        } else if (this.methodName.equals("<clinit>")) {
            modifierString = this.accessFlags.getModifierString();
        } else {
            modifierString = this.accessFlags.getModifierString()
                    + ConstantPoolEntry.descriptorToJavaType(this.descriptor)
                    + " "
                    + this.methodName
                    + "("
                    + stringBuilder
                    + ")";
        }

        return modifierString;
    }

    public final boolean hadLocalVariableTable() {
        return this.hasStateFlag(16);
    }

    public abstract void collectReachableMethods(Set set1, Set set2) throws ZKMProcessingException;

    public FieldNameTypeSignature getNameTypeSignature() {
        return new FieldNameTypeSignature(this.getJvmName(), this.getDescriptor());
    }

    public String getReturnDescriptor() {
        int value = this.descriptor.lastIndexOf(41);
        return this.descriptor.substring(value + 1);
    }

    public boolean isInstanceNonConstructor() {
        return !this.isStatic() && !this.isConstructor();
    }

    public boolean isSameMethod(AbstractMethodInfo abstractMethodInfo1) {
        boolean flag = this.methodName.equals(abstractMethodInfo1.methodName);
        if (flag) {
            flag = this.descriptor.equals(abstractMethodInfo1.descriptor);

            if (flag) {
                flag = this.getClassName().equals(abstractMethodInfo1.getClassName());

                if (flag) {
                    return true;
                }
            }
        }

        flag = false;

        return flag;
    }

    @Override
    public final String getSourceName() {
        if (this.methodName.equals("<init>")) {
            return this.getClassSimpleName();
        }
        return this.methodName.equals("<clinit>") ? "static" : this.methodName;
    }

    public final String formatNameAndParameters(boolean flag) {
        StringBuilder stringBuilder = new StringBuilder();
        StringBuilder stringBuilder1;
        char bc;
        if (flag) {
            stringBuilder.append(this.getJvmName());
            stringBuilder1 = stringBuilder;
            bc = '(';
        } else {
            stringBuilder.append(this.getSourceName());
            stringBuilder1 = stringBuilder;
            bc = '(';
        }

        stringBuilder1.append(bc);
        int count = this.parameterTypes.size();

        for (int i = 0; i < count; i++) {
            String text = (String) this.parameterTypes.get(i);
            stringBuilder.append(ConstantPoolEntry.descriptorToJavaType(text));
            if (i < count - 1) {
                stringBuilder.append(", ");
            }
        }

        stringBuilder.append(')');
        return stringBuilder.toString();
    }
}
