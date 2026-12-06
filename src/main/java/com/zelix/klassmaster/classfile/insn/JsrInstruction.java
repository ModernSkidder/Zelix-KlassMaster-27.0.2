package com.zelix.klassmaster.classfile.insn;

import com.zelix.klassmaster.classfile.ClassFileInputStream;
import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.util.ListMultimap;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class JsrInstruction extends BranchInstruction {
    public JsrInstruction(LabelInstruction labelInstruction) {
        super(168, labelInstruction);
    }

    public JsrInstruction(ClassFileInputStream classFileInputStream, int value,
            ListMultimap listMultimap) throws IOException {
        super(168, classFileInputStream, value, listMultimap);
    }

    @Override
    public boolean isJsr() {
        return true;
    }

    @Override
    public StackFrameState computeFrameAfter(StackFrameState stackFrameState, Object context, Object context2,
            Object context3) throws ZKMException, IOException {
        VerifierType[] verifierTypes = stackFrameState.getStack();
        VerifierType[] verifierTypes1 = stackFrameState.getLocals();
        int index = verifierTypes.length;
        VerifierType[] verifierTypes2 = VerifierType.createArray(index + 1);
        System.arraycopy(verifierTypes, 0, verifierTypes2, 0, index);
        verifierTypes2[index] = VerifierType.RETURN_ADDRESS;
        return new StackFrameState(verifierTypes2, verifierTypes1, stackFrameState.getSubroutineLocals(), stackFrameState.getHeldMonitors());
    }

    @Override
    public List expandWideJump() {
        int relativeOffset = this.getRelativeOffset();
        if (relativeOffset >= -32768 && relativeOffset <= 32767) {
            return null;
        }

        ArrayList arrayList = new ArrayList(1);
        arrayList.add(new WideJumpInstruction(201, this.targetLabel));
        return arrayList;
    }
}
