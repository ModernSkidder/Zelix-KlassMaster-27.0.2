package com.zelix.klassmaster.classfile.attribute;

import com.zelix.klassmaster.classfile.ClassFileComponent;
import com.zelix.klassmaster.classfile.ClassFileInputStream;
import com.zelix.klassmaster.classfile.constpool.UsedConstantsCollector;
import com.zelix.klassmaster.classfile.insn.InstructionUsageFlag;
import com.zelix.klassmaster.classfile.insn.LabelInstruction;
import com.zelix.klassmaster.classfile.insn.LabelTargetHolder;
import com.zelix.klassmaster.util.ListMultimap;
import com.zelix.klassmaster.util.SetMultiMap;

import java.io.DataOutputStream;
import java.io.IOException;

public class LineNumberEntry extends ClassFileComponent implements LabelTargetHolder, Comparable {
    private static final String ATTRIBUTE_NAME = "LineNumberTable";
    private LabelInstruction label;
    private int lineNumber;

    public LineNumberEntry(ClassFileComponent classFileComponent, ClassFileInputStream classFileInputStream,
            ListMultimap listMultimap) throws IOException {
        super(classFileComponent);
        int value = classFileInputStream.readUnsignedShort();
        listMultimap.addValue(integerCache.valueOf(value), this);
        this.lineNumber = classFileInputStream.readUnsignedShort();
    }

    public LabelInstruction getLabel() {
        return this.label;
    }

    @Override
    public void registerLabelTargets(SetMultiMap setMultiMap) {
        setMultiMap.addValue(this.label, this);
    }

    @Override
    public InstructionUsageFlag getUsageFlag() {
        return InstructionUsageFlag.SET_USAGE_LINE_NUMBER;
    }

    @Override
    public int compareTo(Object lineNumberEntry) {
        return this.compareByOffset((LineNumberEntry) lineNumberEntry);
    }

    public int getLineNumber() {
        return this.lineNumber;
    }

    public void setLineNumber(int lineNumber) {
        this.lineNumber = lineNumber;
    }

    public int compareByOffset(LineNumberEntry lineNumberEntry1) {
        if (this.label.getOffset() < lineNumberEntry1.label.getOffset()) {
            return -1;
        }

        if (this.label.getOffset() == lineNumberEntry1.label.getOffset()) {
            if (this.lineNumber < lineNumberEntry1.lineNumber) {
                return -1;
            }
            return this.lineNumber == lineNumberEntry1.lineNumber ? 0 : 1;
        }
        return 1;
    }

    @Override
    public String getHolderTypeName(Object context, Object context2, Object context3) {
        return ATTRIBUTE_NAME;
    }

    public void writeTo(DataOutputStream dataOutputStream) throws IOException {
        dataOutputStream.writeShort(this.label.getOffset());
        dataOutputStream.writeShort(this.lineNumber);
    }

    @Override
    public void collectUsedConstants(char character, int value, UsedConstantsCollector usedConstantsCollector, char bc) {}

    @Override
    public void bindLabel(Integer integer, LabelInstruction labelInstruction) {
        this.label = labelInstruction;
    }
}
