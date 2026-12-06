package com.zelix.klassmaster.classfile.insn;

import com.zelix.klassmaster.exceptions.ZKMException;

import java.io.IOException;
import java.io.PrintWriter;

public abstract class MonitorInstruction extends Instruction {
    static {
        try {
            staticInit();
        } catch (Exception exception) {
            throw new ExceptionInInitializerError(exception);
        }
    }

    public VerifierType lockedObjectType;

    public MonitorInstruction(int value) {
        super(value);
    }

    private static void staticInit() {}

    public VerifierType getLockedObjectType() {
        return this.lockedObjectType;
    }

    @Override
    public final void printDisassembly(PrintWriter printWriter,
            StringBuilder stringBuilder) throws UnknownOpcodeException {
        StringBuilder stringBuilder1 = new StringBuilder(100);
        stringBuilder1.append(stringBuilder);
        stringBuilder1.append(stringBuilder);
        stringBuilder1.append(this.getMnemonic());
        String descriptionComment = Instruction.getDescriptionComment(this.opcode);
        if (descriptionComment.length() > 0) {
            stringBuilder1.append("\t" + descriptionComment);
        }

        printWriter.println(stringBuilder1.toString());
    }

    @Override
    public boolean canFallThrough() {
        return true;
    }

    @Override
    public boolean consumesStackSlot(int index, int count) {
        return index >= count;
    }

    @Override
    public int getStackDelta() {
        return -1;
    }

    @Override
    public boolean isExit() {
        return false;
    }

    @Override
    public boolean pushesWideValue() {
        return false;
    }

    @Override
    public boolean requiresTypedValueAt(Object context, Object context2, Object context3) {
        return false;
    }

    @Override
    public boolean isMonitor() {
        return true;
    }

    @Override
    public StackFrameState computeFrameAfter(StackFrameState stackFrameState, Object context, Object context2,
            Object context3) throws ZKMException, IOException {
        VerifierType[] verifierTypes = stackFrameState.getLocals();
        VerifierType[] verifierTypes1 = stackFrameState.getStack();
        int value = verifierTypes1.length;
        SubroutineLocalsBitSet subroutineLocalsBitSet = stackFrameState.getSubroutineLocals();
        VerifierType[] verifierTypes2 = VerifierType.createArray(value - 1);
        System.arraycopy(verifierTypes1, 0, verifierTypes2, 0, value - 1);
        this.lockedObjectType = verifierTypes1[verifierTypes1.length - 1];
        StackFrameState stackFrameState1 = new StackFrameState(verifierTypes2, verifierTypes, subroutineLocalsBitSet, stackFrameState.getHeldMonitors());
        this.updateHeldMonitors(stackFrameState1);
        return stackFrameState1;
    }

    @Override
    public String toAssembly() {
        return this.getMnemonic();
    }

    @Override
    public boolean pushesValue() {
        return false;
    }

    @Override
    public boolean pushesWithoutPopping() {
        return false;
    }

    public abstract void updateHeldMonitors(StackFrameState stackFrameState);
}
