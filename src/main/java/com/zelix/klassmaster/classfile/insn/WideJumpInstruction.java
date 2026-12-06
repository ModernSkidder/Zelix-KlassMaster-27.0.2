package com.zelix.klassmaster.classfile.insn;

import com.zelix.klassmaster.classfile.ClassFileInputStream;
import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.util.ListMultimap;
import com.zelix.klassmaster.util.ZKMAssert;

import java.io.DataOutputStream;
import java.io.IOException;
import java.util.List;
import java.util.Set;

public class WideJumpInstruction extends BranchInstruction {
    static {
        try {
            staticInit();
        } catch (Exception exception) {
            throw new ExceptionInInitializerError(exception);
        }
    }

    public WideJumpInstruction(int value, LabelInstruction labelInstruction) {
        super(value, labelInstruction);
    }

    public WideJumpInstruction(int value, ClassFileInputStream classFileInputStream, int value2,
            ListMultimap listMultimap) throws IOException {
        super(value, classFileInputStream, value2, listMultimap);
    }

    private static void staticInit() {}

    @Override
    public List expandWideJump() {
        return null;
    }

    @Override
    public StackFrameState computeFrameAfter(StackFrameState stackFrameState, Object context, Object context2,
            Object context3) throws ZKMException, IOException {
        VerifierType[] verifierTypes = stackFrameState.getLocals();
        VerifierType[] verifierTypes1 = stackFrameState.getStack();
        int index = verifierTypes1.length;
        Set set1 = stackFrameState.getHeldMonitors();
        switch (this.opcode) {
            case 200:
                return new StackFrameState(verifierTypes1, verifierTypes, stackFrameState.getSubroutineLocals(), set1);
            case 201:
                VerifierType[] verifierTypes2 = VerifierType.createArray(index + 1);
                System.arraycopy(verifierTypes1, 0, verifierTypes2, 0, index);
                verifierTypes2[index] = VerifierType.RETURN_ADDRESS;
                return new StackFrameState(verifierTypes2, verifierTypes, stackFrameState.getSubroutineLocals(), set1);
            default:
                Integer integer = this.opcode;
                ZKMAssert.assertTrueWithCode(integer);
                return null;
        }
    }

    @Override
    public boolean isJsr() {
        return this.getOpcode() == 201;
    }

    @Override
    public int getLength() {
        return 5;
    }

    @Override
    public int readTargetOffset(ClassFileInputStream classFileInputStream) throws IOException {
        int value = classFileInputStream.readInt();
        return this.bytecodeOffset + value;
    }

    @Override
    public void writeRelativeOffset(DataOutputStream dataOutputStream) throws IOException {
        dataOutputStream.writeInt(this.getRelativeOffset());
    }
}
