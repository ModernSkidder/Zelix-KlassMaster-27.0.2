package com.zelix.klassmaster.classfile.insn;

import com.zelix.klassmaster.classfile.ClassFileInputStream;
import com.zelix.klassmaster.util.ListMultimap;

import java.io.DataOutputStream;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;

public class TableSwitchInstruction extends SwitchInstruction {
    public final int lowValue;
    public final int highValue;
    public int caseCount = -1;

    public TableSwitchInstruction(ClassFileInputStream classFileInputStream, int value,
            ListMultimap listMultimap) throws IOException {
        super(170, classFileInputStream, value);
        int value2 = classFileInputStream.readInt();
        this.lowValue = classFileInputStream.readInt();
        this.highValue = classFileInputStream.readInt();
        this.caseCount = this.highValue - this.lowValue + 1;
        this.targetLabels = new LabelInstruction[this.caseCount + 1];
        this.targetOffsets = new ArrayList(this.targetLabels.length);
        int bc = 0;
        int be = 0;

        for (int i = this.caseCount; be < i; i = this.caseCount) {
            int bd = classFileInputStream.readInt();
            Integer integer = Instruction.integerCache.valueOf(super.switchOffset + bd);
            listMultimap.addValue(integer, this);
            this.targetOffsets.add(integer);
            be = ++bc;
        }

        Integer integer1 = Instruction.integerCache.valueOf(super.switchOffset + value2);
        listMultimap.addValue(integer1, this);
        this.targetOffsets.add(integer1);
    }

    public TableSwitchInstruction(LabelInstruction labelInstruction, int highValue,
            LabelInstruction[] labelInstructions) {
        this.lowValue = 0;
        this.highValue = highValue;
        this.caseCount = this.highValue - this.lowValue + 1;
        this.targetLabels = new LabelInstruction[this.caseCount + 1];
        int index = 0;
        int bc = 0;

        for (int i = this.caseCount; bc < i; i = this.caseCount) {
            this.targetLabels[index] = labelInstructions[index];
            bc = ++index;
        }

        this.targetLabels[this.targetLabels.length - 1] = labelInstruction;
    }

    @Override
    public void writeTo(DataOutputStream dataOutputStream) throws IOException {
        super.writeTo(dataOutputStream);
        dataOutputStream.writeInt(this.lowValue);
        dataOutputStream.writeInt(this.highValue);
        int index = 0;
        int index2 = 0;

        for (int i = this.caseCount; index2 < i; i = this.caseCount) {
            LabelInstruction labelInstruction = this.targetLabels[index];
            dataOutputStream.writeInt(labelInstruction.getOffset() - super.switchOffset);
            index2 = ++index;
        }
    }

    @Override
    public int getLength() {
        return 1 + super.paddingSize + 12 + this.caseCount * 4;
    }

    @Override
    public String toAssembly() {
        return this.getMnemonic();
    }

    @Override
    public void printDisassembly(PrintWriter printWriter, StringBuilder stringBuilder) throws UnknownOpcodeException {
        StringBuilder stringBuilder1 = new StringBuilder();
        stringBuilder1.append(this.getMnemonic());
        printWriter.println(stringBuilder.toString() + stringBuilder1.toString());
        Object labelInstruction = this.targetLabels[this.targetLabels.length - 1];
        printWriter.println(stringBuilder.toString() + "\tdefault: goto " + (labelInstruction != null ? ((LabelInstruction) labelInstruction).getLabelName() : labelInstruction));
        int index = 0;
        int bc = 0;

        for (int i = this.caseCount; bc < i; i = this.caseCount) {
            Object labelInstruction2 = this.targetLabels[index];
            int value = this.lowValue + index;
            printWriter.println(stringBuilder.toString() + "\tcase " + value + ": goto " + (labelInstruction2 != null ? ((LabelInstruction) labelInstruction2).getLabelName() : labelInstruction2));
            bc = ++index;
        }
    }
}
