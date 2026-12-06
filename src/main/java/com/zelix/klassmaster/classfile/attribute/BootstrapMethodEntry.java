package com.zelix.klassmaster.classfile.attribute;

import com.zelix.klassmaster.classfile.*;
import com.zelix.klassmaster.classfile.constpool.*;
import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.util.ListMultimap;

import java.io.DataOutputStream;
import java.io.IOException;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.StringTokenizer;

public class BootstrapMethodEntry extends ClassFileComponent
        implements StringConstantReplaceable, ClassConstantReplaceable, ConstantIntegerReplacer, LongConstantReplaceable {
    public String errorMessage;
    public boolean valid = true;
    public ResolvedMethodHandleConstant methodHandle;
    public ConstantPoolEntry[] arguments;
    public int index;

    public BootstrapMethodEntry(BootstrapMethodsAttribute bootstrapMethodsAttribute1,
            ResolvedMethodHandleConstant resolvedMethodHandleConstant, ConstantPoolEntry[] constantPoolEntrys,
            int index) {
        super(bootstrapMethodsAttribute1);
        this.methodHandle = resolvedMethodHandleConstant;
        this.arguments = constantPoolEntrys;
        this.index = index;
    }

    public BootstrapMethodEntry(ClassFileComponent classFileComponent, ClassFileInputStream classFileInputStream,
            int index2, ListMultimap listMultimap, ListMultimap listMultimap1, ListMultimap listMultimap2,
            ListMultimap listMultimap3) throws IOException {
        super(classFileComponent);
        this.setIndex(index2);
        int value = classFileInputStream.readUnsignedShort();
        int bc = classFileInputStream.readUnsignedShort();
        ConstantPoolEntry constantPoolEntry = this.getConstantPoolEntry(value);
        if (constantPoolEntry instanceof ResolvedMethodHandleConstant) {
            this.methodHandle = (ResolvedMethodHandleConstant) constantPoolEntry;
        } else {
            this.valid = false;
            this.errorMessage = "Invalid bootstrap method handle entry '" + ConstantPoolEntry.getTagName(constantPoolEntry.getTag()) + "'";
        }

        if (this.valid) {
            this.arguments = new ConstantPoolEntry[bc];

            for (int i = 0; i < bc; i++) {
                int be = classFileInputStream.readUnsignedShort();
                ConstantPoolEntry constantPoolEntry1 = this.getConstantPoolEntry(be);
                if (!(constantPoolEntry1 instanceof ResolvedClassConstant)
                        && !(constantPoolEntry1 instanceof LoadableConstant)
                        && !(constantPoolEntry1 instanceof ResolvedMethodHandleConstant)
                        && !(constantPoolEntry1 instanceof ResolvedMethodType)
                        && !(constantPoolEntry1 instanceof ResolvedConstantDynamic)) {
                    this.valid = false;
                    this.errorMessage = "Invalid bootstrap method argument entry '" + ConstantPoolEntry.getTagName(constantPoolEntry1.getTag()) + "'";
                    break;
                }

                if (constantPoolEntry1 instanceof ResolvedStringConstant) {
                    listMultimap.addValue((ResolvedStringConstant) constantPoolEntry1, this);
                } else if (constantPoolEntry1 instanceof ConstantInteger) {
                    listMultimap1.addValue((ConstantInteger) constantPoolEntry1, this);
                } else if (constantPoolEntry1 instanceof ConstantLong) {
                    listMultimap2.addValue((ConstantLong) constantPoolEntry1, this);
                } else if (constantPoolEntry1 instanceof ResolvedClassConstant) {
                    listMultimap3.addValue((ResolvedClassConstant) constantPoolEntry1, this);
                }

                this.arguments[i] = constantPoolEntry1;
            }
        }
    }

    public boolean isValid() {
        return this.valid;
    }

    public String getBootstrapClassName() {
        return this.methodHandle != null ? this.methodHandle.getMemberClassName() : null;
    }

    public void writeRemapped(DataOutputStream dataOutputStream, Map map1) throws IOException {
        dataOutputStream.writeShort(this.methodHandle.getIndex());
        dataOutputStream.writeShort(this.arguments.length);

        for (ConstantPoolEntry constantPoolEntry : this.arguments) {
            ConstantPoolEntry constantPoolEntry1 = (ConstantPoolEntry) map1.get(constantPoolEntry);
            if (constantPoolEntry1 != null) {
                dataOutputStream.writeShort(constantPoolEntry1.getIndex());
            } else {
                dataOutputStream.writeShort(constantPoolEntry.getIndex());
            }
        }
    }

    public String getUniqueKey() {
        return String.valueOf(this.getIndex()) + '~' + System.identityHashCode(this);
    }

    public void write(DataOutputStream dataOutputStream) throws IOException {
        dataOutputStream.writeShort(this.methodHandle.getIndex());
        dataOutputStream.writeShort(this.arguments.length);

        for (ConstantPoolEntry constantPoolEntry : this.arguments) {
            dataOutputStream.writeShort(constantPoolEntry.getIndex());
        }
    }

    public void renumberEntries() {
        ((BootstrapMethodsAttribute) this.getParent()).renumberEntries();
    }

    public String getErrorMessage() {
        return this.errorMessage;
    }

    @Override
    public void replaceLongConstant(ConstantLong constantLong, ConstantLong constantLong1) {
        for (int i = 0; i < this.arguments.length; i++) {
            if (this.arguments[i] == constantLong) {
                this.arguments[i] = constantLong1;
                break;
            }
        }
    }

    public boolean isInvokeStaticHandle() {
        return this.methodHandle.isInvokeStatic();
    }

    public ConstantPoolEntry[] copyArguments() {
        ConstantPoolEntry[] constantPoolEntrys = new ConstantPoolEntry[this.arguments.length];
        System.arraycopy(this.arguments, 0, constantPoolEntrys, 0, this.arguments.length);
        return constantPoolEntrys;
    }

    public void collectReferencedProgramClasses(Set set1, Set set2, Set set3, Set set4) {
        this.methodHandle.collectReferencedProgramClasses(set1, set2, set3, set4);

        for (ConstantPoolEntry constantPoolEntry : this.arguments) {
            switch (ConstantKindSwitchMap.TAG_SWITCH[constantPoolEntry.getTag().ordinal()]) {
                case 1:
                case 2:
                case 3:
                case 4:
                case 5:
                default:
                    break;
                case 6:
                    String className = ((ResolvedClassConstant) constantPoolEntry).getClassName();
                    ProgramClass programClass1 = ConstantPoolEntry.findProgramClassByDescriptor(className);
                    if (programClass1 != null) {
                        programClass1 = this.selectMatchingProgramClass(programClass1);
                        if (!className.startsWith("[")) {
                            set2.add(programClass1);
                        } else {
                            set1.add(programClass1);
                        }
                    }
                    break;
                case 7:
                    ((ResolvedMethodHandleConstant) constantPoolEntry).collectReferencedProgramClasses(set1, set2, set3, set4);
                    break;
                case 8:
                    ((ResolvedMethodType) constantPoolEntry).collectReferencedProgramClasses(set2);
                    break;
                case 9:
                    ((ResolvedConstantDynamic) constantPoolEntry).collectReferencedProgramClasses(set1, set2, set3, set4);
            }
        }
    }

    public int getByteLength() {
        return 4 + this.arguments.length * 2;
    }

    @Override
    public void collectUsedConstants(char character, int value, UsedConstantsCollector usedConstantsCollector, char bc) {
        this.methodHandle.registerUsage(usedConstantsCollector, this, this.getParent());

        for (ConstantPoolEntry constantPoolEntry : this.arguments) {
            usedConstantsCollector.markUsed(constantPoolEntry, this, this.getParent());
        }
    }

    public Set getNestedBootstrapEntries() {
        HashSet hashSet = new HashSet(13);

        for (ConstantPoolEntry constantPoolEntry : this.arguments) {
            if (constantPoolEntry instanceof ResolvedConstantDynamic) {
                ResolvedConstantDynamic resolvedConstantDynamic = (ResolvedConstantDynamic) constantPoolEntry;
                hashSet.add(resolvedConstantDynamic.getBootstrapMethod());
            }
        }

        return hashSet;
    }

    public ResolvedMethodHandleConstant getMethodHandle() {
        return this.methodHandle;
    }

    @Override
    public void replaceStringConstant(ResolvedStringConstant resolvedStringConstant,
            ResolvedStringConstant resolvedStringConstant1) {
        for (int i = 0; i < this.arguments.length; i++) {
            if (this.arguments[i] == resolvedStringConstant) {
                this.arguments[i] = resolvedStringConstant1;
                break;
            }
        }
    }

    public int getIndex() {
        return this.index;
    }

    public void setIndex(int index) {
        this.index = index;
    }

    public void collectMethodHandleTargets(Set set1) {
        for (ConstantPoolEntry constantPoolEntry : this.arguments) {
            if (constantPoolEntry.getTag() == ConstantPoolTag.METHOD_HANDLE) {
                ((ResolvedMethodHandleConstant) constantPoolEntry).collectProgramMethods(set1);
            }
        }
    }

    @Override
    public void replaceClassConstant(ResolvedClassConstant resolvedClassConstant,
            ResolvedClassConstant resolvedClassConstant1) {
        for (int i = 0; i < this.arguments.length; i++) {
            if (this.arguments[i] == resolvedClassConstant) {
                this.arguments[i] = resolvedClassConstant1;
                break;
            }
        }
    }

    public void truncateArguments() {
        ConstantPoolEntry[] constantPoolEntrys = new ConstantPoolEntry[0 + 1];
        System.arraycopy(this.arguments, 0, constantPoolEntrys, 0, constantPoolEntrys.length);
        this.arguments = constantPoolEntrys;
    }

    public void updateObjectMethodsNames() throws ZKMException, IOException {
        if (this.valid && this.getBootstrapClassName().equals("java/lang/runtime/ObjectMethods") && this.arguments != null && this.arguments.length >= 2) {
            int index2 = 1;
            ConstantPoolEntry constantPoolEntry = this.arguments[index2++];
            if (constantPoolEntry instanceof ResolvedStringConstant) {
                ResolvedStringConstant resolvedStringConstant = (ResolvedStringConstant) constantPoolEntry;
                String editableValue = resolvedStringConstant.getEditableValue();
                StringBuilder stringBuilder = new StringBuilder();
                StringTokenizer stringTokenizer = new StringTokenizer(editableValue, ";");
                int count = stringTokenizer.countTokens();

                for (int i = 0; i < count; i++) {
                    if (i > 0) {
                        stringBuilder.append(";");
                    }

                    String text = stringTokenizer.nextToken();
                    if (index2 < this.arguments.length) {
                        ConstantPoolEntry constantPoolEntry1 = this.arguments[index2++];
                        if (constantPoolEntry1 instanceof ResolvedMethodHandleConstant) {
                            MemberInfo memberInfo1 = ((ResolvedMethodHandleConstant) constantPoolEntry1).getReferencedMember();
                            if (memberInfo1 != null) {
                                stringBuilder.append(memberInfo1.getSourceName());
                            } else {
                                stringBuilder.append(text);
                            }
                        } else {
                            stringBuilder.append(text);
                        }
                    } else {
                        stringBuilder.append(text);
                    }
                }

                String valueFromString = stringBuilder.toString();
                if (!valueFromString.equals(editableValue)) {
                    resolvedStringConstant.setValueFromString(valueFromString);
                }
            }
        }
    }

    public void collectReferencedClasses(Set set1, Set set2, Set set3, Set set4) {
        this.methodHandle.collectReferencedClasses(set1, set2, set3, set4);

        for (ConstantPoolEntry constantPoolEntry : this.arguments) {
            switch (ConstantKindSwitchMap.TAG_SWITCH[constantPoolEntry.getTag().ordinal()]) {
                case 1:
                case 2:
                case 3:
                case 4:
                case 5:
                default:
                    break;
                case 6:
                    String className = ((ResolvedClassConstant) constantPoolEntry).getClassName();
                    ClassFileBase classFileBase = ConstantPoolEntry.lookupClassByDescriptor(className);
                    if (classFileBase != null) {
                        Set set5;
                        if (!className.startsWith("[")) {
                            set5 = set2;
                        } else {
                            set5 = set1;
                        }

                        if (classFileBase.isMultiRelease()) {
                            set5.addAll(classFileBase.getAllVersions());
                        } else {
                            set5.add(classFileBase);
                        }
                    }
                    break;
                case 7:
                    ((ResolvedMethodHandleConstant) constantPoolEntry).collectReferencedClasses(set1, set2, set3, set4);
                    break;
                case 8:
                    ((ResolvedMethodType) constantPoolEntry).collectReferencedClasses(set2);
            }
        }
    }

    public boolean matchesBootstrapMethod() {
        return this.methodHandle.getMemberClassName().equals("java/lang/invoke/StringConcatFactory")
                && this.methodHandle.getMemberName().equals("makeConcatWithConstants")
                && this.methodHandle
                .getMemberDescriptor()
                .equals(
                        "(Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/invoke/CallSite;"
                );
    }

    @Override
    public void replaceIntegerConstant(ConstantInteger constantInteger, ConstantInteger constantInteger1) {
        for (int i = 0; i < this.arguments.length; i++) {
            if (this.arguments[i] == constantInteger) {
                this.arguments[i] = constantInteger1;
                break;
            }
        }
    }

    public String describe() {
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append('[');
        stringBuilder.append(this.methodHandle.getValueString());
        stringBuilder.append(" : ");
        stringBuilder.append('[');

        for (int i = 0; i < this.arguments.length; i++) {
            stringBuilder.append(this.arguments[i].getValueString());
            if (i < this.arguments.length - 1) {
                stringBuilder.append(',');
            }
        }

        stringBuilder.append(']');
        stringBuilder.append(']');
        return stringBuilder.toString();
    }
}
