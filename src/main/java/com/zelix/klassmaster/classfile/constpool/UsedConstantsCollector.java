package com.zelix.klassmaster.classfile.constpool;

import com.zelix.klassmaster.classfile.insn.Instruction;
import com.zelix.klassmaster.classfile.insn.MethodBytecode;
import com.zelix.klassmaster.util.NonNullSet;
import com.zelix.klassmaster.util.SetMultiMap;
import com.zelix.klassmaster.util.ZKMUtils;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class UsedConstantsCollector {
    public Set usedStrings;
    public Set usedConstantDynamics;
    public Set usedInvokeDynamics;
    public Set usedMethodTypes;
    public Set usedMethodHandles;
    public Set usedModules;
    public Set usedPackages;
    public SetMultiMap ldcConstantToMethods;
    public SetMultiMap ldcWideConstantToMethods;
    public SetMultiMap methodToLdcConstants;
    public SetMultiMap methodToLdcWideConstants;
    private Set usedUtf8s;
    private Set usedNameAndTypes;
    private Set usedMemberRefs;
    private Set usedClasses;
    private Set usedLiterals;
    private boolean trackLdcUsage;

    public UsedConstantsCollector(int value) {
        this(value, false);
    }

    public UsedConstantsCollector(int value, boolean trackLdcUsage) {
        int primeCapacity = ZKMUtils.getPrimeCapacity(value);
        this.usedUtf8s = ZKMUtils.createHashSet(primeCapacity);
        this.usedNameAndTypes = ZKMUtils.createHashSet(primeCapacity);
        this.usedMemberRefs = ZKMUtils.createHashSet(primeCapacity);
        this.usedClasses = ZKMUtils.createHashSet(primeCapacity);
        this.usedStrings = ZKMUtils.createHashSet(primeCapacity);
        this.usedLiterals = ZKMUtils.createHashSet(primeCapacity);
        this.usedConstantDynamics = ZKMUtils.createHashSet(primeCapacity);
        this.usedInvokeDynamics = ZKMUtils.createHashSet(primeCapacity);
        this.usedMethodTypes = ZKMUtils.createHashSet(primeCapacity);
        this.usedMethodHandles = ZKMUtils.createHashSet(primeCapacity);
        this.usedModules = ZKMUtils.createHashSet(primeCapacity);
        this.usedPackages = ZKMUtils.createHashSet(primeCapacity);
        this.trackLdcUsage = trackLdcUsage;
        if (trackLdcUsage) {
            this.ldcConstantToMethods = new SetMultiMap(primeCapacity);
            this.ldcWideConstantToMethods = new SetMultiMap(primeCapacity);
            this.methodToLdcConstants = new SetMultiMap();
            this.methodToLdcWideConstants = new SetMultiMap();
        }
    }

    public boolean isUtf8Used(ConstantUtf8 constantUtf8) {
        return this.usedUtf8s.contains(constantUtf8);
    }

    public Set getUsedUtf8s() {
        return new NonNullSet(this.usedUtf8s);
    }

    private boolean markNameAndTypeUsed(ResolvedNameAndType resolvedNameAndType) {
        boolean flag = this.usedNameAndTypes.add(resolvedNameAndType);
        if (flag) {
            this.markUtf8Used(resolvedNameAndType.getNameUtf8());
            this.markUtf8Used(resolvedNameAndType.getDescriptorUtf8());
        }

        return flag;
    }

    public boolean isPackageUsed(Object context) {
        return this.usedPackages.contains(context);
    }

    public boolean markMethodTypeUsed(ResolvedMethodType resolvedMethodType) {
        boolean flag = this.usedMethodTypes.add(resolvedMethodType);
        if (flag) {
            this.markUtf8Used(resolvedMethodType.getDescriptorUtf8());
        }

        return flag;
    }

    public boolean isFloatUsed(Object context) {
        return this.usedLiterals.contains(context);
    }

    public Set getUsedClasses() {
        return new NonNullSet(this.usedClasses);
    }

    public List getLdcConstants() {
        return this.trackLdcUsage ? new ArrayList(this.ldcConstantToMethods.keySet()) : null;
    }

    public boolean markInvokeDynamicUsed(ResolvedInvokeDynamic resolvedInvokeDynamic) {
        boolean flag = this.usedInvokeDynamics.add(resolvedInvokeDynamic);
        if (flag) {
            this.markNameAndTypeUsed(resolvedInvokeDynamic.getNameAndType());
        }

        return flag;
    }

    public boolean isStringUsed(Object context) {
        return this.usedStrings.contains(context);
    }

    public boolean isIntegerUsed(Object context) {
        return this.usedLiterals.contains(context);
    }

    public boolean isInvokeDynamicUsed(Object context) {
        return this.usedInvokeDynamics.contains(context);
    }

    public List getLdcWideConstants() {
        return this.trackLdcUsage ? new ArrayList(this.ldcWideConstantToMethods.keySet()) : null;
    }

    public boolean markStringUsed(ResolvedStringConstant resolvedStringConstant) {
        this.usedStrings.add(resolvedStringConstant);
        boolean flag = this.usedLiterals.add(resolvedStringConstant);
        if (flag) {
            this.markUtf8Used(resolvedStringConstant.getValueUtf8());
        }

        return flag;
    }

    public boolean markMethodHandleUsed(ResolvedMethodHandleConstant resolvedMethodHandleConstant) {
        boolean flag = this.usedMethodHandles.add(resolvedMethodHandleConstant);
        if (flag) {
            this.markMemberRefUsed(resolvedMethodHandleConstant.getMemberRef());
        }

        return flag;
    }

    private boolean markUtf8Used(ConstantUtf8 constantUtf8) {
        return this.usedUtf8s.add(constantUtf8);
    }

    public boolean isMethodTypeUsed(Object context) {
        return this.usedMethodTypes.contains(context);
    }

    public boolean markDoubleUsed(Object context) {
        return this.usedLiterals.add(context);
    }

    public Set getLdcReferencingMethods(ConstantPoolEntry constantPoolEntry) {
        HashSet hashSet = ZKMUtils.createHashSet();
        Set set1 = this.ldcConstantToMethods.getValues(constantPoolEntry);
        SetMultiMap setMultiMap;
        if (set1 != null) {
            hashSet.addAll(set1);
            setMultiMap = this.ldcWideConstantToMethods;
        } else {
            setMultiMap = this.ldcWideConstantToMethods;
        }

        Set set2 = setMultiMap.getValues(constantPoolEntry);
        if (set2 != null) {
            hashSet.addAll(set2);
        }

        return hashSet;
    }

    public boolean isDoubleUsed(Object context) {
        return this.usedLiterals.contains(context);
    }

    public Set getUsedMethodTypes() {
        return new NonNullSet(this.usedMethodTypes);
    }

    public boolean markFloatUsed(Object context) {
        return this.usedLiterals.add(context);
    }

    public boolean markModuleUsed(ResolvedConstantModule resolvedConstantModule) {
        boolean flag = this.usedModules.add(resolvedConstantModule);
        if (flag) {
            this.markUtf8Used(resolvedConstantModule.getNameUtf8());
        }

        return flag;
    }

    public Set getUsedInvokeDynamics() {
        return new NonNullSet(this.usedInvokeDynamics);
    }

    public Set getUsedNameAndTypes() {
        return new NonNullSet(this.usedNameAndTypes);
    }

    public boolean markUsed(ConstantPoolEntry constantPoolEntry, Object instruction, Object methodBytecode) {
        if (this.trackLdcUsage && instruction instanceof Instruction && methodBytecode instanceof MethodBytecode) {
            Instruction instruction1 = (Instruction) instruction;
            MethodBytecode methodBytecode1 = (MethodBytecode) methodBytecode;
            if (instruction1.getOpcode() == 18) {
                this.ldcConstantToMethods.addValue(constantPoolEntry, methodBytecode1);
                this.methodToLdcConstants.addValue(methodBytecode1, constantPoolEntry);
            } else if (instruction1.getOpcode() == 19) {
                this.ldcWideConstantToMethods.addValue(constantPoolEntry, methodBytecode1);
                this.methodToLdcWideConstants.addValue(methodBytecode1, constantPoolEntry);
            }
        }

        switch (ConstantTagSwitchMap.TAG_SWITCH_TABLE[constantPoolEntry.getTag().ordinal()]) {
            case 1:
                return this.markUtf8Used((ConstantUtf8) constantPoolEntry);
            case 2:
                return this.markIntegerUsed((ConstantInteger) constantPoolEntry);
            case 3:
                return this.markFloatUsed((ConstantFloat) constantPoolEntry);
            case 4:
                return this.markLongUsed((ConstantLong) constantPoolEntry);
            case 5:
                return this.markDoubleUsed((ConstantDouble) constantPoolEntry);
            case 6:
                return this.markClassUsed((ResolvedClassConstant) constantPoolEntry);
            case 7:
                return this.markStringUsed((ResolvedStringConstant) constantPoolEntry);
            case 8:
                return this.markMemberRefUsed((ResolvedMemberRef) constantPoolEntry);
            case 9:
                return this.markMemberRefUsed((ResolvedMemberRef) constantPoolEntry);
            case 10:
                return this.markMemberRefUsed((ResolvedMemberRef) constantPoolEntry);
            case 11:
                return this.markNameAndTypeUsed((ResolvedNameAndType) constantPoolEntry);
            case 12:
                return this.markMethodHandleUsed((ResolvedMethodHandleConstant) constantPoolEntry);
            case 13:
                return this.markMethodTypeUsed((ResolvedMethodType) constantPoolEntry);
            case 14:
                return this.markConstantDynamicUsed((ResolvedConstantDynamic) constantPoolEntry);
            case 15:
                return this.markInvokeDynamicUsed((ResolvedInvokeDynamic) constantPoolEntry);
            case 16:
                return this.markModuleUsed((ResolvedConstantModule) constantPoolEntry);
            case 17:
                return this.markPackageUsed((ResolvedPackageConstant) constantPoolEntry);
            default:
                return false;
        }
    }

    public Set getUsedConstantDynamics() {
        return new NonNullSet(this.usedConstantDynamics);
    }

    public boolean isUsed(ConstantPoolEntry constantPoolEntry) {
        switch (ConstantTagSwitchMap.TAG_SWITCH_TABLE[constantPoolEntry.getTag().ordinal()]) {
            case 1:
                return this.isUtf8Used((ConstantUtf8) constantPoolEntry);
            case 2:
                return this.isIntegerUsed((ConstantInteger) constantPoolEntry);
            case 3:
                return this.isFloatUsed((ConstantFloat) constantPoolEntry);
            case 4:
                return this.isLongUsed((ConstantLong) constantPoolEntry);
            case 5:
                return this.isDoubleUsed((ConstantDouble) constantPoolEntry);
            case 6:
                return this.isClassUsed((ResolvedClassConstant) constantPoolEntry);
            case 7:
                return this.isStringUsed((ResolvedStringConstant) constantPoolEntry);
            case 8:
                return this.isMemberRefUsed((ResolvedMemberRef) constantPoolEntry);
            case 9:
                return this.isMemberRefUsed((ResolvedMemberRef) constantPoolEntry);
            case 10:
                return this.isMemberRefUsed((ResolvedMemberRef) constantPoolEntry);
            case 11:
                return this.isNameAndTypeUsed((ResolvedNameAndType) constantPoolEntry);
            case 12:
                return this.isMethodHandleUsed((ResolvedMethodHandleConstant) constantPoolEntry);
            case 13:
                return this.isMethodTypeUsed((ResolvedMethodType) constantPoolEntry);
            case 14:
                return this.isConstantDynamicUsed((ResolvedConstantDynamic) constantPoolEntry);
            case 15:
                return this.isInvokeDynamicUsed((ResolvedInvokeDynamic) constantPoolEntry);
            case 16:
                return this.isModuleUsed((ResolvedConstantModule) constantPoolEntry);
            case 17:
                return this.isPackageUsed((ResolvedPackageConstant) constantPoolEntry);
            default:
                return false;
        }
    }

    public Set getUsedLiterals() {
        return new NonNullSet(this.usedLiterals);
    }

    public boolean markPackageUsed(ResolvedPackageConstant resolvedPackageConstant) {
        boolean flag = this.usedPackages.add(resolvedPackageConstant);
        if (flag) {
            this.markUtf8Used(resolvedPackageConstant.getNameUtf8());
        }

        return flag;
    }

    public boolean markIntegerUsed(Object context) {
        return this.usedLiterals.add(context);
    }

    public boolean isNameAndTypeUsed(ResolvedNameAndType resolvedNameAndType) {
        return this.usedNameAndTypes.contains(resolvedNameAndType);
    }

    private boolean markLongUsed(ConstantLong constantLong) {
        return this.usedLiterals.add(constantLong);
    }

    public boolean isMemberRefUsed(ResolvedMemberRef resolvedMemberRef) {
        return this.usedMemberRefs.contains(resolvedMemberRef);
    }

    private boolean markClassUsed(ResolvedClassConstant resolvedClassConstant) {
        boolean flag = this.usedClasses.add(resolvedClassConstant);
        if (flag) {
            this.markUtf8Used(resolvedClassConstant.getNameUtf8());
        }

        return flag;
    }

    private boolean markMemberRefUsed(ResolvedMemberRef resolvedMemberRef) {
        boolean flag = this.usedMemberRefs.add(resolvedMemberRef);
        if (flag) {
            this.markClassUsed(resolvedMemberRef.getClassConstant());
            this.markNameAndTypeUsed(resolvedMemberRef.getNameAndType());
        }

        return flag;
    }

    public boolean isModuleUsed(Object context) {
        return this.usedModules.contains(context);
    }

    public boolean isMethodHandleUsed(Object context) {
        return this.usedMethodHandles.contains(context);
    }

    public boolean markConstantDynamicUsed(ResolvedConstantDynamic resolvedConstantDynamic) {
        boolean flag = this.usedConstantDynamics.add(resolvedConstantDynamic);
        if (flag) {
            this.markNameAndTypeUsed(resolvedConstantDynamic.getNameAndType());
        }

        return flag;
    }

    public boolean isLongUsed(ConstantLong constantLong) {
        return this.usedLiterals.contains(constantLong);
    }

    public boolean isClassUsed(ResolvedClassConstant resolvedClassConstant) {
        return this.usedClasses.contains(resolvedClassConstant);
    }

    public boolean isConstantDynamicUsed(Object context) {
        return this.usedConstantDynamics.contains(context);
    }

    public Set getUsedMethodHandles() {
        return new NonNullSet(this.usedMethodHandles);
    }

    public Set getUsedMemberRefs() {
        return new NonNullSet(this.usedMemberRefs);
    }
}
