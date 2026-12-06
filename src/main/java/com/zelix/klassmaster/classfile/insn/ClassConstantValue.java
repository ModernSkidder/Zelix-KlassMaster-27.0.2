package com.zelix.klassmaster.classfile.insn;

import com.zelix.klassmaster.classfile.constpool.ResolvedClassConstant;

public class ClassConstantValue implements TrackedValue {
    private static String nullText;
    private static long arrayPrefixChar;

    static {
        try {
            staticInit();
        } catch (Exception exception) {
            throw new ExceptionInInitializerError(exception);
        }
    }

    public ResolvedClassConstant classConstant;

    public ClassConstantValue(ResolvedClassConstant resolvedClassConstant) {
        if (resolvedClassConstant == null) {
            throw new IllegalArgumentException();
        }

        this.classConstant = resolvedClassConstant;
    }

    private static void staticInit() {
        nullText = "null";
        arrayPrefixChar = 3827090850312093787L;
    }

    @Override
    public int hashCode() {
        boolean strictMergeDisabled = StackFrameState.isStrictMergeDisabled();
        ResolvedClassConstant resolvedClassConstant;
        if (!strictMergeDisabled) {
            if (this.classConstant == null) {
                return 0;
            }

            resolvedClassConstant = this.classConstant;
        } else {
            resolvedClassConstant = this.classConstant;
        }

        return resolvedClassConstant.hashCode();
    }

    @Override
    public boolean isConstant() {
        return true;
    }

    @Override
    public boolean isPending() {
        return false;
    }

    @Override
    public boolean isKnown() {
        return true;
    }

    @Override
    public int getPendingInstructionIndex() {
        return -1;
    }

    @Override
    public String getStringValue() {
        return this.classConstant != null ? this.classConstant.getClassName() : null;
    }

    @Override
    public String getCombinedValueKey() {
        return this.getStringValue();
    }

    @Override
    public String getNormalizedName() {
        String stringValue = this.getStringValue();
        if (stringValue == null) {
            return null;
        }

        int index = stringValue.lastIndexOf((int) arrayPrefixChar);
        if (index > -1) {
            stringValue = stringValue.substring(index + 1);
        }

        if (stringValue.endsWith(";")) {
            stringValue = stringValue.substring(1, stringValue.length() - 1);
        }

        return stringValue;
    }

    @Override
    public boolean equals(Object classConstantValue) {
        boolean strictMergeDisabled = StackFrameState.isStrictMergeDisabled();
        boolean flag = classConstantValue instanceof ClassConstantValue;
        if (!strictMergeDisabled) {
            if (flag) {
                ClassConstantValue classConstantValue1 = (ClassConstantValue) classConstantValue;
                ClassConstantValue classConstantValue2 = this;
                if (!strictMergeDisabled) {
                    if (this.classConstant != null) {
                        ResolvedClassConstant resolvedClassConstant;
                        if (!strictMergeDisabled) {
                            if (classConstantValue1.classConstant == null) {
                                return false;
                            }

                            resolvedClassConstant = this.classConstant;
                        } else {
                            resolvedClassConstant = classConstantValue1.classConstant;
                        }

                        return resolvedClassConstant.equals(classConstantValue1.classConstant);
                    }

                    classConstantValue2 = classConstantValue1;
                }

                return classConstantValue2.classConstant == null;
            }

            flag = false;
        }

        return flag;
    }

    @Override
    public String getDisplayText() {
        return this.classConstant != null ? this.getNormalizedName() : nullText;
    }
}
