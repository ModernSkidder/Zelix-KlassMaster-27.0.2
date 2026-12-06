package com.zelix.klassmaster.classfile.insn;

public class TracedObjectType implements TrackedValue {
    private static final String OBJECT_CLASS_NAME = "java/lang/Object";
    public Instruction sourceInstruction;
    public String className;

    public TracedObjectType(Instruction instruction1, String text) {
        this.sourceInstruction = instruction1;
        if (text.startsWith("[")) {
            this.className = OBJECT_CLASS_NAME;
        } else {
            this.className = text;
        }
    }

    @Override
    public String getNormalizedName() {
        return this.getStringValue();
    }

    @Override
    public int hashCode() {
        boolean strictMergeDisabled = StackFrameState.isStrictMergeDisabled();
        int hCode = 0;
        boolean flag = strictMergeDisabled;
        String text;
        if (!flag) {
            if (this.sourceInstruction != null) {
                hCode = this.sourceInstruction.hashCode();
            }

            text = this.className;
        } else {
            text = this.className;
        }

        if (text != null) {
            hCode ^= this.className.hashCode();
        }

        return hCode;
    }

    @Override
    public boolean isPending() {
        return false;
    }

    @Override
    public boolean equals(Object tracedObjectType) {
        boolean strictMergeEnabled = StackFrameState.isStrictMergeEnabled();
        boolean flag = tracedObjectType instanceof TracedObjectType;
        if (strictMergeEnabled) {
            if (flag) {
                boolean flag2;
                TracedObjectType tracedObjectType1;
                label75:
                {
                    tracedObjectType1 = (TracedObjectType) tracedObjectType;
                    TracedObjectType tracedObjectType2 = this;
                    if (strictMergeEnabled) {
                        if (this.sourceInstruction != null) {
                            label63:
                            {
                                Instruction instruction1;
                                if (strictMergeEnabled) {
                                    if (tracedObjectType1.sourceInstruction == null) {
                                        break label63;
                                    }

                                    instruction1 = this.sourceInstruction;
                                } else {
                                    instruction1 = tracedObjectType1.sourceInstruction;
                                }

                                flag2 = instruction1.equals(tracedObjectType1.sourceInstruction);
                                if (strictMergeEnabled) {
                                    break label75;
                                }
                            }

                            flag2 = false;
                            if (strictMergeEnabled) {
                                break label75;
                            }
                        }

                        tracedObjectType2 = tracedObjectType1;
                    }

                    flag2 = tracedObjectType2.sourceInstruction == null;
                }

                flag = flag2;
                if (strictMergeEnabled) {
                    if (flag2) {
                        TracedObjectType tracedObjectType3 = this;
                        if (strictMergeEnabled) {
                            if (this.className != null) {
                                String text;
                                if (strictMergeEnabled) {
                                    if (tracedObjectType1.className == null) {
                                        return false;
                                    }

                                    text = this.className;
                                } else {
                                    text = tracedObjectType1.className;
                                }

                                return text.equals(tracedObjectType1.className);
                            }

                            tracedObjectType3 = tracedObjectType1;
                        }

                        return tracedObjectType3.className == null;
                    }

                    flag = false;
                }

                return flag;
            }

            flag = false;
        }

        return flag;
    }

    @Override
    public String getStringValue() {
        return this.className;
    }

    @Override
    public boolean isConstant() {
        return true;
    }

    @Override
    public int getPendingInstructionIndex() {
        return -1;
    }

    @Override
    public String getDisplayText() {
        return this.className;
    }

    @Override
    public boolean isKnown() {
        return true;
    }

    @Override
    public String getCombinedValueKey() {
        return this.getStringValue();
    }
}
