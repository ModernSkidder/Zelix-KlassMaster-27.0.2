package com.zelix.klassmaster.classfile.insn;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.util.ZKMUtils;

import java.io.DataOutputStream;
import java.io.IOException;
import java.io.PrintWriter;

public class LabelInstruction extends Instruction {
    private static final String LABEL_PREFIX = "label_";
    private int offset = -1;
    private int instructionIndex = -1;
    private int usageFlags = 0;

    public LabelInstruction(int value, int value2) {
        this(value, false, value2);
    }

    public LabelInstruction(int value) {
        this(-1, false, value);
    }

    private LabelInstruction(int offset, boolean flag, boolean flag2, int value) {
        super(2147483646);
        this.addUsageBits(value);
        this.offset = offset;
        if (flag) {
            this.addUsageBits(16384);
        }

        if (flag2) {
            this.addUsageBits(32768);
        }
    }

    public LabelInstruction(int value, boolean flag, int value2) {
        this(value, flag, false, value2);
    }

    public LabelInstruction() {
        this(0, true, true, 2);
    }

    public LabelInstruction(boolean flag, int value) {
        this(-1, true, value);
    }

    public int getInstructionIndex() {
        return this.instructionIndex;
    }

    public void setInstructionIndex(int instructionIndex) {
        this.instructionIndex = instructionIndex;
    }

    @Override
    public final boolean consumesStackSlot(int value, int value2) {
        return false;
    }

    public int getOffset() {
        return this.offset;
    }

    @Override
    public void setOffset(int offset) {
        this.offset = offset;
    }

    @Override
    public final boolean canFallThrough() {
        return true;
    }

    @Override
    public StackFrameState computeFrameAfter(StackFrameState stackFrameState, Object context, Object context2,
            Object context3) throws ZKMException, IOException {
        return new StackFrameState(
                stackFrameState.getStack(), stackFrameState.getLocals(), stackFrameState.getSubroutineLocals(), stackFrameState.getHeldMonitors()
        );
    }

    @Override
    public String toAssembly() {
        return this.toString();
    }

    public boolean isVisible() {
        return this.hasUsageBits(16384);
    }

    @Override
    public boolean pushesWideValue() {
        return false;
    }

    @Override
    public String getMnemonic() {
        return this.getLabelName();
    }

    public void addUsageBits(int value) {
        this.usageFlags |= value;
    }

    public boolean isUnused() {
        return ZKMUtils.toUnsignedShort(this.usageFlags) == 0;
    }

    public boolean isMarker() {
        return (ZKMUtils.toUnsignedShort(this.usageFlags) & 8192) != 0;
    }

    public void addUsageFlag(InstructionUsageFlag instructionUsageFlag) {
        this.usageFlags = this.usageFlags | instructionUsageFlag.getBit();
    }

    @Override
    public final boolean requiresTypedValueAt(Object context, Object context2, Object context3) {
        return false;
    }

    @Override
    public int getLength() {
        return 0;
    }

    @Override
    public final boolean isExit() {
        return false;
    }

    @Override
    public void writeTo(DataOutputStream dataOutputStream) throws IOException {}

    @Override
    public void printDisassembly(PrintWriter printWriter, StringBuilder stringBuilder) throws UnknownOpcodeException {
        if (this.isVisible()) {
            printWriter.println(stringBuilder.toString() + this.getLabelName());
        }
    }

    public boolean hasUsageBits(int value) {
        return (ZKMUtils.toUnsignedShort(this.usageFlags) & value) != 0;
    }

    public void clearUsageFlag(InstructionUsageClearFlag instructionUsageClearFlag) {
        this.usageFlags = this.usageFlags & instructionUsageClearFlag.getMask();
    }

    public String getLabelName() {
        StringBuilder stringBuilder = new StringBuilder(10);
        stringBuilder.append(LABEL_PREFIX);
        stringBuilder.append(this.offset);
        if (this.isFixed()) {
            stringBuilder.append('*');
        }

        return stringBuilder.toString();
    }

    public int getUsageBits() {
        return ZKMUtils.toUnsignedShort(this.usageFlags);
    }

    public boolean isFixed() {
        return this.hasUsageBits(32768);
    }

    @Override
    public boolean isLabel() {
        return true;
    }

    @Override
    public boolean pushesWithoutPopping() {
        return false;
    }

    public void setVisible() {
        this.addUsageBits(16384);
    }

    public boolean isOnlyJumpTarget() {
        return (ZKMUtils.toUnsignedShort(this.usageFlags) & 4095) == 1;
    }

    @Override
    public int getStackDelta() {
        return 0;
    }

    @Override
    public boolean pushesValue() {
        return false;
    }
}
