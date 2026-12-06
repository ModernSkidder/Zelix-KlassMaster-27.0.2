package com.zelix.klassmaster.classfile.insn;

import com.zelix.klassmaster.classfile.ClassFileInputStream;
import com.zelix.klassmaster.exceptions.ZKMException;

import java.io.DataOutputStream;
import java.io.IOException;
import java.io.PrintWriter;

public class BipushInstruction extends Instruction {
    public int byteValue;

    public BipushInstruction(ClassFileInputStream classFileInputStream) throws IOException {
        super(16);
        this.byteValue = classFileInputStream.readByte();
    }

    public BipushInstruction(int byteValue) {
        super(16);
        this.byteValue = byteValue;
    }

    @Override
    public boolean pushesWithoutPopping() {
        return true;
    }

    @Override
    public final boolean isExit() {
        return false;
    }

    @Override
    public boolean pushesWideValue() {
        return false;
    }

    @Override
    public String toAssembly() {
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append(this.getMnemonic());
        stringBuilder.append(' ');
        stringBuilder.append(this.byteValue);
        return stringBuilder.toString();
    }

    @Override
    public StackFrameState computeFrameAfter(StackFrameState stackFrameState, Object context, Object context2,
            Object context3) throws ZKMException, IOException {
        VerifierType[] verifierTypes = stackFrameState.getStack();
        VerifierType[] verifierTypes1 = stackFrameState.getLocals();
        int index = verifierTypes.length;
        VerifierType[] verifierTypes2 = VerifierType.createArray(index + 1);
        System.arraycopy(verifierTypes, 0, verifierTypes2, 0, index);
        verifierTypes2[index] = VerifierType.INT;
        return new StackFrameState(verifierTypes2, verifierTypes1, stackFrameState.getSubroutineLocals(), stackFrameState.getHeldMonitors());
    }

    @Override
    public void writeTo(DataOutputStream dataOutputStream) throws IOException {
        super.writeTo(dataOutputStream);
        dataOutputStream.writeByte(this.byteValue);
    }

    @Override
    public final boolean consumesStackSlot(int value, int value2) {
        return false;
    }

    @Override
    public void printDisassembly(PrintWriter printWriter, StringBuilder stringBuilder) throws UnknownOpcodeException {
        StringBuilder stringBuilder1 = new StringBuilder(100);
        stringBuilder1.append(this.toAssembly());
        String descriptionComment = Instruction.getDescriptionComment(this.opcode);
        descriptionComment = Instruction.formatDescription(descriptionComment, String.valueOf(this.byteValue));
        if (descriptionComment.length() > 0) {
            stringBuilder1.append("\t" + descriptionComment);
        }

        printWriter.println(stringBuilder.toString() + stringBuilder.toString() + stringBuilder1);
    }

    @Override
    public int getLength() {
        return 2;
    }

    @Override
    public final boolean canFallThrough() {
        return true;
    }

    @Override
    public final boolean requiresTypedValueAt(Object context, Object context2, Object context3) {
        return false;
    }

    public int getByteValue() {
        return this.byteValue;
    }

    @Override
    public boolean isIntConstantPush() {
        return true;
    }

    @Override
    public boolean pushesValue() {
        return true;
    }

    @Override
    public int getStackDelta() {
        return 1;
    }
}
