package com.zelix.klassmaster.classfile.insn;

import com.zelix.klassmaster.classfile.ClassFileInputStream;
import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.util.ListMultimap;
import com.zelix.klassmaster.util.SetMultiMap;

import java.io.DataOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public abstract class SwitchInstruction extends Instruction implements JumpingInstruction {
    public int switchOffset;
    public List targetOffsets;
    public LabelInstruction[] targetLabels;
    public int paddingSize;

    public SwitchInstruction() {
        super(170);
    }

    public SwitchInstruction(int value, ClassFileInputStream classFileInputStream, int switchOffset) throws IOException {
        super(value);
        this.switchOffset = switchOffset;
        this.paddingSize = computePadding(switchOffset);
        classFileInputStream.skip(this.paddingSize);
    }

    public static int computePadding(int value) {
        return (4 - (value + 1) % 4) % 4;
    }

    @Override
    public final boolean consumesStackSlot(int index, int count) {
        return index >= count;
    }

    @Override
    public int getStackDelta() {
        return -1;
    }

    @Override
    public InstructionUsageFlag getUsageFlag() {
        return InstructionUsageFlag.SET_USAGE_JUMP_DESTINATION;
    }

    public List getTargetLabels() {
        ArrayList arrayList = new ArrayList(this.targetLabels.length);

        for (LabelInstruction labelInstruction : this.targetLabels) {
            arrayList.add(labelInstruction);
        }

        return arrayList;
    }

    @Override
    public String getHolderTypeName(Object context, Object context2, Object context3) {
        return this.getMnemonic();
    }

    @Override
    public boolean isJump() {
        return true;
    }

    @Override
    public void bindLabel(Integer integer, LabelInstruction labelInstruction) {
        int count = this.targetLabels.length;
        labelInstruction.setVisible();

        for (int i = 0; i < count; i++) {
            if (((Integer) this.targetOffsets.get(i)).equals(integer) && this.targetLabels[i] == null) {
                this.targetLabels[i] = labelInstruction;
            }
        }
    }

    @Override
    public final boolean isExit() {
        return false;
    }

    @Override
    public void setOffset(int switchOffset) {
        this.switchOffset = switchOffset;
        int value = computePadding(switchOffset);
        this.paddingSize = value;
    }

    @Override
    public void registerLabelTargets(SetMultiMap setMultiMap) {
        for (LabelInstruction labelInstruction : this.targetLabels) {
            setMultiMap.addValue(labelInstruction, this);
        }
    }

    @Override
    public boolean pushesWithoutPopping() {
        return false;
    }

    @Override
    public void writeTo(DataOutputStream dataOutputStream) throws IOException {
        super.writeTo(dataOutputStream);
        int index = 0;
        int index2 = 0;

        for (int i = this.paddingSize; index2 < i; i = this.paddingSize) {
            dataOutputStream.writeByte(0);
            index2 = ++index;
        }

        LabelInstruction labelInstruction = this.targetLabels[this.targetLabels.length - 1];
        dataOutputStream.writeInt(labelInstruction.getOffset() - this.switchOffset);
    }

    @Override
    public final boolean canFallThrough() {
        return false;
    }

    @Override
    public boolean pushesWideValue() {
        return false;
    }

    @Override
    public final boolean requiresTypedValueAt(Object integer, Object context, Object integer2) {
        int count = (Integer) integer2;
        return (Integer) integer >= count;
    }

    @Override
    public boolean pushesValue() {
        return false;
    }

    @Override
    public final StackFrameState computeFrameAfter(StackFrameState stackFrameState, Object context, Object context2,
            Object context3) throws ZKMException, IOException {
        VerifierType[] verifierTypes = stackFrameState.getStack();
        VerifierType[] verifierTypes1 = stackFrameState.getLocals();
        int value = verifierTypes.length;
        VerifierType[] verifierTypes2 = VerifierType.createArray(value - 1);
        System.arraycopy(verifierTypes, 0, verifierTypes2, 0, value - 1);
        return new StackFrameState(verifierTypes2, verifierTypes1, stackFrameState.getSubroutineLocals(), stackFrameState.getHeldMonitors());
    }

    @Override
    public final void addSuccessorBlocks(Map map1, ListMultimap listMultimap, List list1) {
        this.targetOffsets = null;

        for (int i = 0; i < this.targetLabels.length; i++) {
            LabelInstruction labelInstruction = this.targetLabels[i];
            BasicBlock basicBlock;
            if ((basicBlock = (BasicBlock) map1.get(labelInstruction)) == null) {
                basicBlock = new BasicBlock();
                list1.add(basicBlock);
                map1.put(labelInstruction, basicBlock);
            }

            listMultimap.addValue(this, basicBlock);
        }
    }
}
