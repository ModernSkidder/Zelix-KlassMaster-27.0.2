package com.zelix.klassmaster.classfile.constpool;

import com.zelix.klassmaster.classfile.*;
import com.zelix.klassmaster.classfile.hierarchy.ClassHierarchyNode;
import com.zelix.klassmaster.classfile.hierarchy.ClassResolver;
import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.util.ZKMUtils;

import java.io.IOException;
import java.util.HashSet;
import java.util.Set;

public class ResolvedConstantDynamic extends ResolvedDynamicRef {
    public static ConstantPoolTag TAG;

    static {
        try {
            staticInit();
        } catch (Exception exception) {
            throw new ExceptionInInitializerError(exception);
        }
    }

    public AbstractFieldInfo referencedField;

    public ResolvedConstantDynamic(int value, AbstractConstantPool abstractConstantPool, int value2,
            ResolvedNameAndType resolvedNameAndType) {
        super(value, abstractConstantPool, value2, resolvedNameAndType);
    }

    private static void staticInit() {
        TAG = ConstantPoolTag.CONSTANT_DYNAMIC;
    }

    @Override
    public void collectReferencedProgramClasses(Set set1, Set set2, Set set3, Set set4) {
        super.collectReferencedProgramClasses(set1, set2, set3, set4);
        if (this.referencedField != null && this.referencedField.isProgramMember()) {
            set3.add((FieldInfo) this.referencedField);
            ClassFileBase classFileBase = this.referencedField.getOwningClass();
            if (this.referencedField.isStatic()) {
                set2.add((ProgramClass) classFileBase);
            } else {
                set1.add((ProgramClass) classFileBase);
            }
        }
    }

    @Override
    public ConstantPoolTag getTag() {
        return TAG;
    }

    @Override
    public void collectReferencedClasses(Set set1, Set set2, Set set3, Set set4) {
        super.collectReferencedClasses(set1, set2, set3, set4);
        if (this.referencedField != null) {
            set3.add(this.referencedField);
            ClassFileBase classFileBase = this.referencedField.getOwningClass();
            if (!ClassHierarchyNode.isUnknownClass(classFileBase.getClassName())) {
                if (this.referencedField.isStatic()) {
                    set2.add((ProgramClass) classFileBase);
                } else {
                    set1.add(classFileBase);
                }
            }
        }
    }

    public void resolveTypeClass(ClassResolver classResolver1) throws ZKMException, IOException {
        super.nameAndType.getName();
        String returnPart = MethodSignature.getReturnPart(super.nameAndType.getDescriptor());
        if (returnPart.charAt(0) != '[' && !ConstantPoolEntry.isPrimitiveDescriptor(returnPart)) {
            String text = returnPart.substring(1, returnPart.length() - 1);
            ConstantPoolEntry[] constantPoolEntrys = this.bootstrapMethod.copyArguments();
            HashSet hashSet = ZKMUtils.createHashSet();

            for (int i = 0; i < constantPoolEntrys.length; i++) {
                if (constantPoolEntrys[i] instanceof ResolvedMethodType) {
                    hashSet.add(((ResolvedMethodType) constantPoolEntrys[i]).getDescriptor());
                } else if (constantPoolEntrys[i] instanceof ResolvedMethodHandleConstant) {
                    hashSet.add(((ResolvedMethodHandleConstant) constantPoolEntrys[i]).getMemberRef().getDescriptor());
                }
            }

            ClassFileBase classFileBase = this.getOwnerClass();
            Integer integer = classFileBase.hasReleaseVersion() ? classFileBase.getReleaseVersion() : null;
            classResolver1.getVersionedClass(
                    text, integer, "looking for class '" + ZKMUtils.slashesToDots(text) + "' which is referenced in class '" + this.getOwnerFilePath() + "'"
            );
        }
    }
}
