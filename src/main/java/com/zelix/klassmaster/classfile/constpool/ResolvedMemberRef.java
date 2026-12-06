package com.zelix.klassmaster.classfile.constpool;

import com.zelix.klassmaster.classfile.ClassFileBase;
import com.zelix.klassmaster.classfile.MemberInfo;
import com.zelix.klassmaster.classfile.MethodSignature;
import com.zelix.klassmaster.classfile.hierarchy.ClassHierarchyNode;
import com.zelix.klassmaster.classfile.hierarchy.ClassMemberLookup;
import com.zelix.klassmaster.classfile.hierarchy.ClassResolver;
import com.zelix.klassmaster.config.IgnoreMissingReferencesSpec;
import com.zelix.klassmaster.exceptions.ClassFileLoadException;
import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.script.ScriptEnvironment;
import com.zelix.klassmaster.util.ListMultimap;

import java.io.DataOutputStream;
import java.io.IOException;
import java.util.Map;

public abstract class ResolvedMemberRef extends ConstantPoolEntry
        implements NameAndTypeHolder, ClassConstantReplaceable, ConstantReferenceVisitable {
    static {
        try {
            staticInit();
        } catch (Exception exception) {
            throw new ExceptionInInitializerError(exception);
        }
    }

    public ResolvedClassConstant classConstant;
    public ResolvedNameAndType nameAndType;
    public MemberInfo resolvedMember;

    public ResolvedMemberRef(AbstractConstantPool abstractConstantPool, ResolvedClassConstant resolvedClassConstant,
            ResolvedNameAndType resolvedNameAndType, MemberInfo memberInfo1) {
        super(0, abstractConstantPool);
        this.classConstant = resolvedClassConstant;
        this.nameAndType = resolvedNameAndType;
        this.resolvedMember = memberInfo1;
    }

    public ResolvedMemberRef(AbstractConstantPool abstractConstantPool, ResolvedClassConstant resolvedClassConstant,
            ResolvedNameAndType resolvedNameAndType, ClassMemberLookup classMemberLookup1, ClassResolver classResolver1,
            boolean flag) throws ZKMException, IOException {
        super(0, abstractConstantPool);
        this.classConstant = resolvedClassConstant;
        this.nameAndType = resolvedNameAndType;
        if (flag) {
            this.resolveMember(classMemberLookup1, classResolver1, (IgnoreMissingReferencesSpec) null);
        }
    }

    public ResolvedMemberRef(ConstantMemberRef constantMemberRef, ResolvedClassConstant resolvedClassConstant,
            ResolvedNameAndType resolvedNameAndType, ListMultimap listMultimap) {
        super(constantMemberRef.index, constantMemberRef.constantPool);
        this.classConstant = resolvedClassConstant;
        this.nameAndType = resolvedNameAndType;
        listMultimap.addValue(resolvedClassConstant, this);
    }

    private static void staticInit() {}

    @Override
    public void replaceClassConstant(ResolvedClassConstant resolvedClassConstant,
            ResolvedClassConstant resolvedClassConstant1) {
        if (this.classConstant == resolvedClassConstant) {
            this.classConstant = resolvedClassConstant1;
        }
    }

    public final void syncWithResolvedMember(ScriptEnvironment scriptEnvironment1,
            ClassMemberLookup classMemberLookup1) throws ZKMException, IOException {
        if (this.resolvedMember != null) {
            String className = this.resolvedMember.getClassName();
            String descriptor2 = this.nameAndType.getDescriptor();
            String descriptor3 = this.resolvedMember.getDescriptor();
            if (!ClassHierarchyNode.isUnknownClass(className)) {
                String name = this.nameAndType.getName();
                String jvmName = this.resolvedMember.getJvmName();
                if (!name.equals(jvmName)) {
                    this.nameAndType.setName(jvmName);
                }

                if (!descriptor2.equals(descriptor3)) {
                    this.nameAndType.setDescriptor(descriptor3);
                }
            } else if (scriptEnvironment1 != null && !descriptor2.equals(descriptor3)) {
                boolean signaturePolymorphic = false;

                try {
                    signaturePolymorphic = MethodSignature.isSignaturePolymorphic(this.resolvedMember.getOriginalClassName(), this.resolvedMember.getSourceName(), classMemberLookup1);
                } catch (ClassFileLoadException classFileLoadException) {}

                if (!signaturePolymorphic) {
                    ClassFileBase classFileBase = this.resolvedMember.getOwningClass();
                    String text = this.resolvedMember.isField() ? "field" : "method";
                    String text2 = "Class '"
                            + this.getOwnerJavaName()
                            + "' accesses a "
                            + text
                            + " '"
                            + this.resolvedMember.toDisplayString()
                            + "' in class '"
                            + classFileBase.getOriginalDottedName()
                            + "'. However the descriptor of the "
                            + text
                            + " needs to be changed to '"
                            + ConstantPoolEntry.formatMemberSignature(this.resolvedMember.getSourceName(), descriptor2)
                            + "'.  However this change cannot be made because class '"
                            + classFileBase.getOriginalDottedName()
                            + "' has not been opened for obfuscation.";
                    scriptEnvironment1.logWarning(text2);
                }
            }
        }
    }

    @Override
    public final void writeRemappedTo(DataOutputStream dataOutputStream, Map map1) throws IOException {
        dataOutputStream.writeByte(this.getTag().getTagValue());
        ConstantPoolEntry constantPoolEntry = (ConstantPoolEntry) map1.get(this.classConstant);
        if (constantPoolEntry != null) {
            dataOutputStream.writeShort(constantPoolEntry.getIndex());
        } else {
            dataOutputStream.writeShort(this.classConstant.getIndex());
        }

        ResolvedNameAndType resolvedNameAndType = (ResolvedNameAndType) map1.get(this.nameAndType);
        if (resolvedNameAndType != null) {
            dataOutputStream.writeShort(resolvedNameAndType.getIndex());
        } else {
            dataOutputStream.writeShort(this.nameAndType.getIndex());
        }
    }

    public final boolean matches(String text, String text2, String text3) {
        return this.classConstant.getClassName().equals(text) && this.getMemberName().equals(text2) && this.getDescriptor().equals(text3);
    }

    public ResolvedClassConstant getClassConstant() {
        return this.classConstant;
    }

    public final MemberInfo getResolvedMember() {
        return this.resolvedMember;
    }

    public final String getMemberName() {
        return this.nameAndType.getName();
    }

    @Override
    public final void writeTo(DataOutputStream dataOutputStream) throws IOException {
        dataOutputStream.writeByte(this.getTag().getTagValue());
        dataOutputStream.writeShort(this.classConstant.getIndex());
        dataOutputStream.writeShort(this.nameAndType.getIndex());
    }

    public final String getReferencedClassName() {
        return this.classConstant.getClassName();
    }

    public String getMemberRefKey() {
        return this.classConstant.getClassName() + '~' + this.nameAndType.getConstantKey();
    }

    public final ResolvedNameAndType getNameAndType() {
        return this.nameAndType;
    }

    @Override
    public final String getDisplayString() {
        return this.classConstant.getValueString() + "." + this.nameAndType.getDisplayString();
    }

    @Override
    public boolean registerUsage(UsedConstantsCollector usedConstantsCollector, Object context, Object context2) {
        return usedConstantsCollector.markUsed(this, context, context2);
    }

    @Override
    public ResolvedNameAndType replaceNameAndType(ResolvedNameAndType resolvedNameAndType) {
        ResolvedNameAndType resolvedNameAndType1 = this.nameAndType;
        this.nameAndType = resolvedNameAndType;
        return resolvedNameAndType1;
    }

    public final String getDescriptor() {
        return this.nameAndType.getDescriptor();
    }

    @Override
    public final String getValueString() {
        return this.classConstant.getValueString() + " " + this.nameAndType.getValueString();
    }

    public abstract void resolveMember(ClassMemberLookup classMemberLookup1, ClassResolver classResolver1,
            IgnoreMissingReferencesSpec ignoreMissingReferencesSpec1) throws ZKMException, IOException;
}
