package com.zelix.klassmaster.classfile.insn;

import com.zelix.klassmaster.classfile.ClassFileInputStream;
import com.zelix.klassmaster.util.ListMultimap;

import java.io.DataOutputStream;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;

public class LookupSwitchInstruction extends SwitchInstruction {
    public final int caseCount;
    public final int[] caseKeys;

    public LookupSwitchInstruction(ClassFileInputStream classFileInputStream, int value,
            ListMultimap listMultimap) throws IOException {
        super(171, classFileInputStream, value);
        int value2 = classFileInputStream.readInt();
        this.caseCount = classFileInputStream.readInt();
        this.caseKeys = new int[this.caseCount];
        this.targetLabels = new LabelInstruction[this.caseCount + 1];
        this.targetOffsets = new ArrayList(this.targetLabels.length);
        int bc = 0;
        int bf = 0;

        for (int i = this.caseCount; bf < i; i = this.caseCount) {
            int bd = classFileInputStream.readInt();
            this.caseKeys[bc] = bd;
            int be = classFileInputStream.readInt();
            Integer integer = Instruction.integerCache.valueOf(super.switchOffset + be);
            listMultimap.addValue(integer, this);
            this.targetOffsets.add(integer);
            bf = ++bc;
        }

        Integer integer1 = Instruction.integerCache.valueOf(super.switchOffset + value2);
        listMultimap.addValue(integer1, this);
        this.targetOffsets.add(integer1);
    }

    @Override
    public void printDisassembly(PrintWriter printWriter, StringBuilder stringBuilder) throws UnknownOpcodeException {
        StringBuilder stringBuilder1 = new StringBuilder();
        stringBuilder1.append(this.getMnemonic());
        printWriter.println(stringBuilder.toString() + stringBuilder1.toString());
        Object labelInstruction = this.targetLabels[this.targetLabels.length - 1];
        printWriter.println(stringBuilder.toString() + "\tdefault: goto " + (labelInstruction != null ? ((LabelInstruction) labelInstruction).getLabelName() : labelInstruction));
        int index = 0;
        int index2 = 0;

        for (int i = this.caseCount; index2 < i; i = this.caseCount) {
            Object labelInstruction2 = this.targetLabels[index];
            printWriter.println(
                    stringBuilder.toString() + "\tcase " + this.caseKeys[index] + ": goto " + (labelInstruction2 != null ? ((LabelInstruction) labelInstruction2).getLabelName() : labelInstruction2)
            );
            index2 = ++index;
        }
    }

    @Override
    public void writeTo(DataOutputStream dataOutputStream) throws IOException {
        super.writeTo(dataOutputStream);
        dataOutputStream.writeInt(this.caseCount);
        int index = 0;
        int index2 = 0;

        for (int i = this.caseCount; index2 < i; i = this.caseCount) {
            dataOutputStream.writeInt(this.caseKeys[index]);
            LabelInstruction labelInstruction = this.targetLabels[index];
            dataOutputStream.writeInt(labelInstruction.getOffset() - super.switchOffset);
            index2 = ++index;
        }
    }

    @Override
    public int getLength() {
        return 1 + super.paddingSize + 8 + this.caseCount * 8;
    }

    @Override
    public String toAssembly() {
        return this.getMnemonic();
    }
}
