package com.zelix.klassmaster.obfuscator.reflection;

import com.zelix.klassmaster.classfile.constpool.ResolvedStringConstant;
import com.zelix.klassmaster.classfile.insn.StackFrameState;
import com.zelix.klassmaster.classfile.insn.StringConstantNameRef;

public class ClassDescriptorStringValue extends StringConstantNameRef {
    public ClassDescriptorStringValue(ResolvedStringConstant resolvedStringConstant) {
        super(resolvedStringConstant);
    }

    @Override
    public boolean equals(Object classDescriptorStringValue) {
        boolean strictMergeDisabled = StackFrameState.isStrictMergeDisabled();
        if (classDescriptorStringValue != null) {
            boolean flag = this.getClass().equals(classDescriptorStringValue.getClass());
            if (strictMergeDisabled) {
                return flag;
            }

            if (flag) {
                ClassDescriptorStringValue classDescriptorStringValue1 = (ClassDescriptorStringValue) classDescriptorStringValue;
                ClassDescriptorStringValue classDescriptorStringValue2 = this;
                if (!strictMergeDisabled) {
                    if (super.stringConstant != null) {
                        ResolvedStringConstant resolvedStringConstant;
                        if (!strictMergeDisabled) {
                            if (classDescriptorStringValue1.stringConstant == null) {
                                return false;
                            }

                            resolvedStringConstant = super.stringConstant;
                        } else {
                            resolvedStringConstant = classDescriptorStringValue1.stringConstant;
                        }

                        return resolvedStringConstant.equals(classDescriptorStringValue1.stringConstant);
                    }

                    classDescriptorStringValue2 = classDescriptorStringValue1;
                }

                return classDescriptorStringValue2.stringConstant == null;
            }
        }

        return false;
    }

    @Override
    public String getNormalizedName() {
        String editableValue = null;
        if (super.stringConstant != null) {
            editableValue = super.stringConstant.getEditableValue();
            int index = editableValue.lastIndexOf("[");
            if (index > -1) {
                editableValue = editableValue.substring(index + 1);
            }

            if (editableValue.endsWith(";")) {
                editableValue = editableValue.substring(1, editableValue.length() - 1);
            }
        }

        return editableValue;
    }

    @Override
    public int hashCode() {
        boolean strictMergeDisabled = StackFrameState.isStrictMergeDisabled();
        ResolvedStringConstant resolvedStringConstant;
        if (!strictMergeDisabled) {
            if (super.stringConstant == null) {
                return 0;
            }

            resolvedStringConstant = super.stringConstant;
        } else {
            resolvedStringConstant = super.stringConstant;
        }

        return resolvedStringConstant.hashCode() + 1;
    }
}
