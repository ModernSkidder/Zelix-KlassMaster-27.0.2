package com.zelix.klassmaster.classfile.insn;

import java.util.ArrayList;
import java.util.List;

public class LabeledCodeInsertion extends CodeInsertion {
    public boolean existingBranchTarget;
    public LabelInstruction targetLabel;

    public LabeledCodeInsertion(boolean existingBranchTarget, LabelInstruction labelInstruction, int value, int value2) {
        super((Instruction) null, value, value2, 0);
        this.existingBranchTarget = existingBranchTarget;
        this.targetLabel = labelInstruction;
    }

    public void appendInstructions(List list1) {
        int count = list1.size();

        for (int i = 0; i < count; i++) {
            this.instructions.add(list1.get(i));
        }
    }

    public void prependInstructions(List list1) {
        if (this.instructions.size() == 0) {
            for (int i = 0; i < list1.size(); i++) {
                this.instructions.add(list1.get(i));
            }
        } else {
            ArrayList arrayList = new ArrayList(this.instructions.size() + list1.size());

            for (int i = 0; i < list1.size(); i++) {
                arrayList.add(list1.get(i));
            }

            for (int i = 0; i < this.instructions.size(); i++) {
                arrayList.add(this.instructions.get(i));
            }

            this.instructions = arrayList;
        }
    }

    public boolean isExistingBranchTarget() {
        return this.existingBranchTarget;
    }

    public LabelInstruction getTargetLabel() {
        return this.targetLabel;
    }
}
