package com.zelix.klassmaster.classfile.insn;

import com.zelix.klassmaster.classfile.ClassFileInputStream;
import com.zelix.klassmaster.exceptions.ZKMException;

import java.io.DataOutputStream;
import java.io.IOException;
import java.io.PrintWriter;

public class SipushInstruction extends Instruction {
    public int value;

    public SipushInstruction(int value) {
        super(17);
        this.value = value;
    }

    public SipushInstruction(ClassFileInputStream classFileInputStream) throws IOException {
        super(17);
        this.value = classFileInputStream.readShort();
    }

    @Override
    public boolean pushesWideValue() {
        return false;
    }

    @Override
    public boolean isIntConstantPush() {
        return true;
    }

    @Override
    public boolean pushesWithoutPopping() {
        return true;
    }

    public int getValue() {
        return this.value;
    }

    @Override
    public void printDisassembly(PrintWriter printWriter, StringBuilder stringBuilder) throws UnknownOpcodeException {
        StringBuilder stringBuilder1 = new StringBuilder(100);
        stringBuilder1.append(this.toAssembly());
        String descriptionComment = this.getDescriptionComment();
        descriptionComment = Instruction.formatDescription(descriptionComment, String.valueOf(this.value));
        if (descriptionComment.length() > 0) {
            stringBuilder1.append("\t" + descriptionComment);
        }

        printWriter.println(stringBuilder.toString() + stringBuilder.toString() + stringBuilder1);
    }

    @Override
    public final boolean requiresTypedValueAt(Object context, Object context2, Object context3) {
        return false;
    }

    @Override
    public int getLength() {
        return 3;
    }

    @Override
    public String toAssembly() {
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append(this.getMnemonic());
        stringBuilder.append(' ');
        stringBuilder.append(this.value);
        return stringBuilder.toString();
    }

    @Override
    public final boolean isExit() {
        return false;
    }

    @Override
    public boolean pushesValue() {
        return true;
    }

    @Override
    public final boolean consumesStackSlot(int value2, int value3) {
        return false;
    }

    @Override
    public void writeTo(DataOutputStream dataOutputStream) throws IOException {
        super.writeTo(dataOutputStream);
        dataOutputStream.writeShort(this.value);
    }

    @Override
    public StackFrameState computeFrameAfter(StackFrameState stackFrameState, Object context, Object context2,
            Object context3) throws ZKMException, IOException {
        VerifierType[] verifierTypes = stackFrameState.getLocals();
        VerifierType[] verifierTypes1 = stackFrameState.getStack();
        int index = verifierTypes1.length;
        VerifierType[] verifierTypes2 = VerifierType.createArray(index + 1);
        System.arraycopy(verifierTypes1, 0, verifierTypes2, 0, index);
        verifierTypes2[index] = VerifierType.INT;
        return new StackFrameState(verifierTypes2, verifierTypes, stackFrameState.getSubroutineLocals(), stackFrameState.getHeldMonitors());
    }

    @Override
    public int getStackDelta() {
        return 1;
    }

    @Override
    public final boolean canFallThrough() {
        return true;
    }
}
