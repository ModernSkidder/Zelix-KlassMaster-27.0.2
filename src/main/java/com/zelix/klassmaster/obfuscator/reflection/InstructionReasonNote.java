package com.zelix.klassmaster.obfuscator.reflection;

import com.zelix.klassmaster.classfile.constpool.ResolvedMethodRef;
import com.zelix.klassmaster.classfile.insn.ConstantRefInstruction;
import com.zelix.klassmaster.classfile.insn.Instruction;
import com.zelix.klassmaster.classfile.insn.StackFrameState;
import com.zelix.klassmaster.classfile.insn.TrackedValue;

public class InstructionReasonNote implements TrackedValue {
    private static final String QUOTE_CLOSE_SUFFIX = "'>";
    public Instruction instruction;
    public String reason;

    public InstructionReasonNote(Instruction instruction1, String text) {
        this.instruction = instruction1;
        this.reason = text;
    }

    @Override
    public String getDisplayText() {
        StringBuffer stringBuffer = new StringBuffer();
        stringBuffer.append("<");
        if (this.instruction != null) {
            switch (this.instruction.getOpcode()) {
                case 182:
                case 183:
                case 185:
                    ConstantRefInstruction constantRefInstruction = (ConstantRefInstruction) this.instruction;
                    ResolvedMethodRef resolvedMethodRef = (ResolvedMethodRef) constantRefInstruction.getConstantPoolEntry();
                    stringBuffer.append(
                            constantRefInstruction.getMnemonic() + " " + resolvedMethodRef.getReferencedClassName() + "." + resolvedMethodRef.getMemberName() + " "
                    );
                    break;
                case 184:
                default:
                    stringBuffer.append(this.instruction.getMnemonic() + " ");
            }
        }

        stringBuffer.append("'" + this.reason + QUOTE_CLOSE_SUFFIX);
        return stringBuffer.toString();
    }

    @Override
    public int getPendingInstructionIndex() {
        return -1;
    }

    public String getReason() {
        return this.reason;
    }

    @Override
    public boolean isConstant() {
        return false;
    }

    @Override
    public int hashCode() {
        boolean strictMergeDisabled = StackFrameState.isStrictMergeDisabled();
        int hCode = 0;
        boolean flag = strictMergeDisabled;
        String text;
        if (!flag) {
            if (this.instruction != null) {
                hCode = this.instruction.hashCode();
            }

            text = this.reason;
        } else {
            text = this.reason;
        }

        if (text != null) {
            hCode ^= this.reason.hashCode();
        }

        return hCode;
    }

    @Override
    public boolean isKnown() {
        return false;
    }

    @Override
    public boolean isPending() {
        return false;
    }

    @Override
    public String getCombinedValueKey() {
        return this.getStringValue();
    }

    @Override
    public String getNormalizedName() {
        return this.getStringValue();
    }

    @Override
    public String getStringValue() {
        return null;
    }

    @Override
    public boolean equals(Object instructionReasonNote) {
        boolean strictMergeEnabled = StackFrameState.isStrictMergeEnabled();
        boolean flag = instructionReasonNote instanceof InstructionReasonNote;
        if (strictMergeEnabled) {
            if (flag) {
                boolean flag2;
                InstructionReasonNote instructionReasonNote1;
                label75:
                {
                    instructionReasonNote1 = (InstructionReasonNote) instructionReasonNote;
                    InstructionReasonNote instructionReasonNote2 = this;
                    if (strictMergeEnabled) {
                        if (this.instruction != null) {
                            label63:
                            {
                                Instruction instruction1;
                                if (strictMergeEnabled) {
                                    if (instructionReasonNote1.instruction == null) {
                                        break label63;
                                    }

                                    instruction1 = this.instruction;
                                } else {
                                    instruction1 = instructionReasonNote1.instruction;
                                }

                                flag2 = instruction1.equals(instructionReasonNote1.instruction);
                                if (strictMergeEnabled) {
                                    break label75;
                                }
                            }

                            flag2 = false;
                            if (strictMergeEnabled) {
                                break label75;
                            }
                        }

                        instructionReasonNote2 = instructionReasonNote1;
                    }

                    flag2 = instructionReasonNote2.instruction == null;
                }

                flag = flag2;
                if (strictMergeEnabled) {
                    if (flag2) {
                        InstructionReasonNote instructionReasonNote3 = this;
                        if (strictMergeEnabled) {
                            if (this.reason != null) {
                                String text;
                                if (strictMergeEnabled) {
                                    if (instructionReasonNote1.reason == null) {
                                        return false;
                                    }

                                    text = this.reason;
                                } else {
                                    text = instructionReasonNote1.reason;
                                }

                                return text.equals(instructionReasonNote1.reason);
                            }

                            instructionReasonNote3 = instructionReasonNote1;
                        }

                        return instructionReasonNote3.reason == null;
                    }

                    flag = false;
                }

                return flag;
            }

            flag = false;
        }

        return flag;
    }
}
