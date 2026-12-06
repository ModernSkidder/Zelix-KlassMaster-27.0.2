package com.zelix.klassmaster.classfile.constpool;

import com.zelix.klassmaster.classfile.*;
import com.zelix.klassmaster.classfile.attribute.BootstrapMethodEntry;
import com.zelix.klassmaster.classfile.hierarchy.*;
import com.zelix.klassmaster.config.HiddenOptionFlags;
import com.zelix.klassmaster.config.IgnoreMissingReferencesSpec;
import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.util.ZKMUtils;

import java.io.IOException;
import java.util.*;

public class ResolvedInvokeDynamic extends ResolvedDynamicRef implements ConstantKeyProvider {
    public static final ConstantPoolTag TAG = ConstantPoolTag.INVOKE_DYNAMIC;
    public AbstractMethodInfo targetMethod;
    public AbstractMethodInfo lambdaImplMethod;

    public ResolvedInvokeDynamic(int value, AbstractConstantPool abstractConstantPool, int value2,
            ResolvedNameAndType resolvedNameAndType) {
        super(value, abstractConstantPool, value2, resolvedNameAndType);
    }

    public ResolvedInvokeDynamic(AbstractConstantPool abstractConstantPool, ResolvedNameAndType resolvedNameAndType,
            BootstrapMethodEntry bootstrapMethodEntry) {
        super(abstractConstantPool, resolvedNameAndType, bootstrapMethodEntry);
    }

    public ResolvedInvokeDynamic(int value, ResolvedNameAndType resolvedNameAndType,
            ResolvedInvokeDynamic resolvedInvokeDynamic1) {
        super(value, resolvedNameAndType, resolvedInvokeDynamic1);
        this.targetMethod = resolvedInvokeDynamic1.targetMethod;
        this.lambdaImplMethod = resolvedInvokeDynamic1.lambdaImplMethod;
    }

    public AbstractMethodInfo getLambdaImplMethod() {
        return this.lambdaImplMethod;
    }

    public void addReturnTypeIfSupertype(ClassFileBase classFileBase, Set set1) {
        String returnPart = MethodSignature.getReturnPart(super.nameAndType.getDescriptor());
        if (returnPart.length() > 2 && returnPart.charAt(returnPart.length() - 1) == ';') {
            String text = returnPart.substring(1, returnPart.length() - 1);
            if (!text.equals(classFileBase.getClassName())) {
                ClassHierarchyNode classHierarchyNode = ClassHierarchyNode.findNode(text);
                if (classHierarchyNode != null && classHierarchyNode.isProgramClass()) {
                    ClassHierarchyNode classHierarchyNode1 = ClassHierarchyNode.findNode(classFileBase.getClassName());
                    if (classHierarchyNode1 != null) {
                        HashMap hashMap = ZKMUtils.createHashMap(13);
                        classHierarchyNode1.collectAllSubtypes(hashMap);
                        if (hashMap.containsKey(classHierarchyNode)) {
                            set1.add(classHierarchyNode.getProgramClass());
                        }
                    }
                }
            }
        }
    }

    @Override
    public ConstantPoolTag getTag() {
        return TAG;
    }

    @Override
    public String getConstantKey() {
        return super.nameAndType.getConstantKey() + '~' + this.bootstrapMethod.getUniqueKey();
    }

    public void setParameterDescriptor(String text) {
        String descriptor = super.nameAndType.getDescriptor();
        String descriptor2 = '(' + text + descriptor.substring(descriptor.indexOf(41));
        super.nameAndType.setDescriptor(descriptor2);
    }

    public AbstractMethodInfo findMethodInHierarchy(ClassFileBase classFileBase, MethodSignature methodSignature1,
            Integer integer, String text, ClassMemberLookup classMemberLookup1, ClassResolver classResolver1,
            IgnoreMissingReferencesSpec ignoreMissingReferencesSpec1) throws ZKMException, IOException {
        HashSet hashSet = ZKMUtils.createHashSet();
        classFileBase.getClassName();
        ClassFileBase classFileBase1 = classFileBase;
        AbstractMethodInfo abstractMethodInfo = null;

        while (abstractMethodInfo == null && classFileBase1 != null) {
            Integer integer1 = classFileBase1.hasReleaseVersion() ? classFileBase1.getReleaseVersion() : integer;
            abstractMethodInfo = ResolvedMethodRef.findMethodInClass(classFileBase1, methodSignature1, classMemberLookup1);
            hashSet.add(classFileBase1);
            String superclassName = classFileBase1.getSuperclassName();
            if (superclassName == null) {
                break;
            }

            classFileBase1 = classResolver1.getVersionedClass(superclassName, integer1, text, ignoreMissingReferencesSpec1);
        }

        if (abstractMethodInfo == null) {
            classFileBase1 = classFileBase;

            while (abstractMethodInfo == null && classFileBase1 != null) {
                abstractMethodInfo = ResolvedMethodRef.findMethodInSuperInterfaces(
                        classFileBase1, methodSignature1, integer, classMemberLookup1, classResolver1, hashSet, text, ignoreMissingReferencesSpec1
                );
                if (abstractMethodInfo == null) {
                    String superclassName2 = classFileBase1.getSuperclassName();
                    if (superclassName2 == null) {
                        break;
                    }

                    Integer integer2 = classFileBase1.hasReleaseVersion() ? classFileBase1.getReleaseVersion() : integer;
                    classFileBase1 = classResolver1.getVersionedClass(superclassName2, integer2, text, ignoreMissingReferencesSpec1);
                }
            }
        }

        return abstractMethodInfo;
    }

    public AbstractMethodInfo getTargetMethod() {
        return this.targetMethod;
    }

    public void resolveTargetMethod(Set set1, ClassMemberLookup classMemberLookup1, ClassResolver classResolver1,
            IgnoreMissingReferencesSpec ignoreMissingReferencesSpec1) throws ZKMException, IOException {
        String name = super.nameAndType.getName();
        String returnPart = MethodSignature.getReturnPart(super.nameAndType.getDescriptor());
        if (this.bootstrapMethod.getBootstrapClassName().equals("java/lang/runtime/ObjectMethods")) {
            List list1 = MethodSignature.splitParameterDescriptors(super.nameAndType.getDescriptor());
            if (list1.size() >= 1) {
                String text = (String) list1.get(0);
                if (text.startsWith("L") && text.endsWith(";")) {
                    String text2 = text.substring(1, text.length() - 1);
                    ProgramClass programClass1 = ClassHierarchyNode.findProgramClass(text2);
                    if (programClass1 != null) {
                        MethodSignature methodSignature1;
                        if (name.equals("toString")) {
                            methodSignature1 = new MethodSignature(name, "()Ljava/lang/String;");
                        } else if (name.equals("equals")) {
                            methodSignature1 = new MethodSignature(name, "(Ljava/lang/Object;)Z");
                        } else if (name.equals("hashCode")) {
                            methodSignature1 = new MethodSignature(name, "()I");
                        } else {
                            methodSignature1 = null;
                        }

                        this.targetMethod = programClass1.findMethodBySignature(methodSignature1);
                    }
                }
            }
        } else if (this.bootstrapMethod.getBootstrapClassName().equals("java/lang/runtime/SwitchBootstraps")) {
            MemberInfo memberInfo2 = this.bootstrapMethod.getMethodHandle().getMemberRef().getResolvedMember();
            if (memberInfo2 != null && memberInfo2.isMethod()) {
                this.targetMethod = (AbstractMethodInfo) memberInfo2;
            }
        } else if (this.bootstrapMethod.getBootstrapClassName().equals("java/lang/runtime/TemplateRuntime")) {
            MemberInfo memberInfo3 = this.bootstrapMethod.getMethodHandle().getMemberRef().getResolvedMember();
            if (memberInfo3 != null && memberInfo3.isMethod()) {
                this.targetMethod = (AbstractMethodInfo) memberInfo3;
            }
        } else if (this.bootstrapMethod.getBootstrapClassName().equals("java/lang/invoke/StringConcatFactory")) {
            MemberInfo memberInfo4 = this.bootstrapMethod.getMethodHandle().getMemberRef().getResolvedMember();
            if (memberInfo4 != null && memberInfo4.isMethod()) {
                this.targetMethod = (AbstractMethodInfo) memberInfo4;
            }
        } else {
            ConstantPoolEntry[] constantPoolEntrys = this.bootstrapMethod.copyArguments();
            if (constantPoolEntrys.length == 3
                    && constantPoolEntrys[0] instanceof ResolvedMethodType
                    && constantPoolEntrys[1] instanceof ResolvedMethodHandleConstant
                    && constantPoolEntrys[2] instanceof ResolvedMethodType
                    && HiddenOptionFlags.FOLLOW_LAMBDA_METHOD_HANDLES) {
                ResolvedMethodHandleConstant resolvedMethodHandleConstant = (ResolvedMethodHandleConstant) constantPoolEntrys[1];
                ResolvedMemberRef resolvedMemberRef = resolvedMethodHandleConstant.getMemberRef();
                MemberInfo memberInfo5 = resolvedMemberRef.getResolvedMember();
                if (memberInfo5 != null && memberInfo5.isMethod()) {
                    AbstractMethodInfo abstractMethodInfo = (AbstractMethodInfo) memberInfo5;
                    if (abstractMethodInfo.isProgramMember()) {
                        set1.add((MethodInfo) abstractMethodInfo);
                        List list2 = MethodSignature.splitParameterDescriptors(abstractMethodInfo.getDescriptor());
                        MemberInfo memberInfo1 = this.bootstrapMethod.getMethodHandle().getMemberRef().getResolvedMember();
                        if (memberInfo1 != null) {
                            ClassFileBase classFileBase = memberInfo1.getOwningClass();
                            if (classFileBase != null
                                    && classFileBase.getClassName().equals("java/lang/invoke/LambdaMetafactory")
                                    && memberInfo1.getSourceName().equals("metafactory")) {
                                abstractMethodInfo.markLambdaImplementation();
                                List list3 = MethodSignature.splitParameterDescriptors(super.nameAndType.getDescriptor());
                                ResolvedMethodType resolvedMethodType = (ResolvedMethodType) constantPoolEntrys[2];
                                String descriptor = resolvedMethodType.getDescriptor();
                                List list4 = MethodSignature.splitParameterDescriptors(descriptor);
                                if (!abstractMethodInfo.isInstanceNonConstructor() || !list3.isEmpty()) {
                                    if (abstractMethodInfo.isInstanceNonConstructor()) {
                                        String text3 = (String) list3.remove(0);
                                    }

                                    if (list2.size() > list3.size()) {}

                                    int value = list2.size() - list4.size();
                                    int lambdaArgCount = list2.size() - value;
                                    abstractMethodInfo.setLambdaArgCount(lambdaArgCount);
                                    this.lambdaImplMethod = abstractMethodInfo;
                                }
                            }
                        }
                    }
                }
            }

            if (returnPart.charAt(0) == '[' || ConstantPoolEntry.isPrimitiveDescriptor(returnPart)) {
                return;
            }

            String text4 = returnPart.substring(1, returnPart.length() - 1);
            ConstantPoolEntry[] constantPoolEntrys1 = this.bootstrapMethod.copyArguments();
            HashSet hashSet = ZKMUtils.createHashSet();

            for (int i = 0; i < constantPoolEntrys1.length; i++) {
                if (constantPoolEntrys1[i] instanceof ResolvedMethodType) {
                    hashSet.add(((ResolvedMethodType) constantPoolEntrys1[i]).getDescriptor());
                } else if (constantPoolEntrys1[i] instanceof ResolvedMethodHandleConstant) {
                    ResolvedMethodHandleConstant resolvedMethodHandleConstant1 = (ResolvedMethodHandleConstant) constantPoolEntrys1[i];
                    if (resolvedMethodHandleConstant1 != null && resolvedMethodHandleConstant1.isMethodKind()) {
                        hashSet.add(resolvedMethodHandleConstant1.getMemberRef().getDescriptor());
                    }
                }
            }

            ClassFileBase classFileBase1 = this.getOwnerClass();
            Integer integer = classFileBase1.hasReleaseVersion() ? classFileBase1.getReleaseVersion() : null;
            ClassFileBase classFileBase2 = classResolver1.getVersionedClass(
                    text4, integer, "looking for class '" + ZKMUtils.slashesToDots(text4) + "' which is referenced in class '" + this.getOwnerFilePath() + "'"
            );
            if (!hashSet.isEmpty()) {
                Iterator iterator = hashSet.iterator();

                while (iterator.hasNext()) {
                    String text5 = (String) iterator.next();
                    MethodSignature methodSignature2 = new MethodSignature(name, text5);
                    if (MethodSignature.isSignaturePolymorphic(text4, name, classMemberLookup1) && this.getOwnerClass().supportsJava8()) {
                        ClasspathClassFile classpathClassFile = (ClasspathClassFile) classResolver1.getVersionedClass(
                                "java/lang/invoke/MethodHandle",
                                integer,
                                "looking for class 'java/lang/invoke/MethodHandle' which is referenced in class '" + this.getOwnerFilePath() + "'"
                        );
                        LibraryMethod libraryMethod = classpathClassFile.getOrCreateMethod(methodSignature2);
                        this.targetMethod = libraryMethod;
                        return;
                    }

                    String text6 = "looking for method '"
                            + methodSignature2.getNameWithParameters((Map) null)
                            + "' in class '"
                            + ZKMUtils.slashesToDots(text4)
                            + "' which is referenced in class '"
                            + this.getOwnerFilePath()
                            + "'";
                    this.targetMethod = this.findMethodInHierarchy(
                            classFileBase2, methodSignature2, integer, text6, classMemberLookup1, classResolver1, ignoreMissingReferencesSpec1
                    );
                    if (this.targetMethod != null) {
                        if (this.targetMethod.isProgramMember()) {
                            set1.add((MethodInfo) this.targetMethod);
                        }
                        break;
                    }
                }
            }
        }
    }

    @Override
    public void collectReferencedClasses(Set set1, Set set2, Set set3, Set set4) {
        super.collectReferencedClasses(set1, set2, set3, set4);
        if (this.targetMethod != null) {
            set4.add(this.targetMethod);
            ClassFileBase classFileBase = this.targetMethod.getOwningClass();
            if (!ClassHierarchyNode.isUnknownClass(classFileBase.getClassName())) {
                if (this.targetMethod.isStatic()) {
                    set2.add((ProgramClass) classFileBase);
                } else {
                    set1.add(classFileBase);
                    this.addReturnTypeIfSupertype(classFileBase, set1);
                }
            }
        }
    }

    @Override
    public void collectReferencedProgramClasses(Set set1, Set set2, Set set3, Set set4) {
        super.collectReferencedProgramClasses(set1, set2, set3, set4);
        if (this.targetMethod != null && this.targetMethod.isProgramMember()) {
            set4.add((MethodInfo) this.targetMethod);
            ClassFileBase classFileBase = this.targetMethod.getOwningClass();
            if (this.targetMethod.isStatic()) {
                set2.add((ProgramClass) classFileBase);
            } else {
                set1.add((ProgramClass) classFileBase);
                this.addReturnTypeIfSupertype(classFileBase, set1);
            }
        }
    }

    public final void updateNameFromTarget() {
        if (this.targetMethod != null && !ClassHierarchyNode.isUnknownClass(this.targetMethod.getClassName())) {
            String name = super.nameAndType.getName();
            String jvmName = this.targetMethod.getJvmName();
            if (!name.equals(jvmName)) {
                super.nameAndType.setName(jvmName);
            }
        }
    }
}
