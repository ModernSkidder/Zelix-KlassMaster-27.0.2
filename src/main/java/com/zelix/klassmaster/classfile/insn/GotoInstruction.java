package com.zelix.klassmaster.classfile.insn;

import com.zelix.klassmaster.classfile.ClassFileInputStream;
import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.util.ListMultimap;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class GotoInstruction extends BranchInstruction {
    public GotoInstruction(ClassFileInputStream classFileInputStream, int value,
            ListMultimap listMultimap) throws IOException {
        super(167, classFileInputStream, value, listMultimap);
    }

    public GotoInstruction(LabelInstruction labelInstruction) {
        super(167, labelInstruction);
    }

    @Override
    public StackFrameState computeFrameAfter(StackFrameState stackFrameState, Object context, Object context2,
            Object context3) throws ZKMException, IOException {
        return new StackFrameState(
                stackFrameState.getStack(), stackFrameState.getLocals(), stackFrameState.getSubroutineLocals(), stackFrameState.getHeldMonitors()
        );
    }

    @Override
    public List expandWideJump() {
        int relativeOffset = this.getRelativeOffset();
        if (relativeOffset >= -32768 && relativeOffset <= 32767) {
            return null;
        }

        ArrayList arrayList = new ArrayList(1);
        arrayList.add(new WideJumpInstruction(200, this.targetLabel));
        return arrayList;
    }
}
