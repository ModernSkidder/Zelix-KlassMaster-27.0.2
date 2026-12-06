package com.zelix.klassmaster.classfile.attribute;

import com.zelix.klassmaster.classfile.ClassFileBase;
import com.zelix.klassmaster.classfile.ClassFileComponent;
import com.zelix.klassmaster.classfile.ClassFileInputStream;
import com.zelix.klassmaster.classfile.constpool.ConstantPoolEntry;
import com.zelix.klassmaster.classfile.constpool.ConstantUtf8;
import com.zelix.klassmaster.classfile.constpool.UsedConstantsCollector;
import com.zelix.klassmaster.classfile.constpool.Utf8ConstantReplaceable;
import com.zelix.klassmaster.classfile.insn.*;
import com.zelix.klassmaster.config.HiddenOptionFlags;
import com.zelix.klassmaster.exceptions.ZKMProcessingException;
import com.zelix.klassmaster.util.ListMultimap;
import com.zelix.klassmaster.util.MutableInt;
import com.zelix.klassmaster.util.SetMultiMap;
import com.zelix.klassmaster.util.ZKMUtils;

import java.io.DataOutputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class LocalVariableEntry extends ClassFileComponent
        implements Utf8ConstantReplaceable, LabelTargetHolder, Comparable {
    private static final String ATTRIBUTE_NAME = "LocalVariableTable";
    public final LocalVariableIndex localIndex;
    public byte[] rawBytes;
    private ConstantUtf8 nameConstant;
    private ConstantUtf8 descriptorConstant;
    private LabelInstruction startLabel;
    private LabelInstruction endLabel;
    private boolean valid = true;
    private int startPc;
    private int endPc;

    public LocalVariableEntry(ClassFileComponent classFileComponent, int startPc, int endPc, ConstantUtf8 constantUtf8,
            ConstantUtf8 constantUtf81, LocalVariableIndex localVariableIndex1, ListMultimap listMultimap) {
        super(classFileComponent);
        this.valid = true;
        this.startPc = startPc;
        listMultimap.addValue(integerCache.valueOf(startPc), this);
        this.endPc = endPc;
        listMultimap.addValue(integerCache.valueOf(endPc), this);
        this.localIndex = localVariableIndex1;
        this.setNameConstant(constantUtf8);
        this.setDescriptorConstant(constantUtf81);
    }

    public LocalVariableEntry(ClassFileComponent classFileComponent, ClassFileInputStream classFileInputStream,
            LocalVariableList localVariableList1, ListMultimap listMultimap,
            ListMultimap listMultimap1) throws IOException {
        super(classFileComponent);
        this.startPc = classFileInputStream.readUnsignedShort();
        int value = classFileInputStream.readUnsignedShort();
        this.endPc = this.startPc + value;
        listMultimap1.addValue(integerCache.valueOf(this.startPc), this);
        listMultimap1.addValue(integerCache.valueOf(this.endPc), this);
        int value2 = classFileInputStream.readUnsignedShort();
        int bc = classFileInputStream.readUnsignedShort();
        int bd = classFileInputStream.readUnsignedShort();
        this.localIndex = localVariableList1.getSlotAt(bd);
        ConstantPoolEntry constantPoolEntry = this.getConstantPoolEntry(value2);
        ConstantPoolEntry constantPoolEntry1 = this.getConstantPoolEntry(bc);
        if (constantPoolEntry instanceof ConstantUtf8 && constantPoolEntry1 instanceof ConstantUtf8 && this.localIndex != null) {
            this.setNameConstant((ConstantUtf8) constantPoolEntry);
            this.setDescriptorConstant((ConstantUtf8) constantPoolEntry1);
            listMultimap.addValue(this.getNameConstant(), this);
            listMultimap.addValue(this.getDescriptorConstant(), this);
        } else {
            this.valid = false;
            this.buildRawBytes(value2, bc, bd);
        }
    }

    public void writeRemapped(DataOutputStream dataOutputStream, Map map1) throws IOException {
        dataOutputStream.writeShort(this.startLabel.getOffset());
        dataOutputStream.writeShort(this.endLabel.getOffset() - this.startLabel.getOffset());
        ConstantUtf8 constantUtf8 = (ConstantUtf8) map1.get(this.getNameConstant());
        if (constantUtf8 != null) {
            dataOutputStream.writeShort(constantUtf8.getIndex());
        } else {
            dataOutputStream.writeShort(this.getNameConstant().getIndex());
        }

        ConstantUtf8 constantUtf81 = (ConstantUtf8) map1.get(this.getDescriptorConstant());
        if (constantUtf81 != null) {
            dataOutputStream.writeShort(constantUtf81.getIndex());
        } else {
            dataOutputStream.writeShort(this.getDescriptorConstant().getIndex());
        }

        dataOutputStream.writeShort(this.localIndex.getIndex());
    }

    public ConstantUtf8 getDescriptorConstant() {
        return this.descriptorConstant;
    }

    public void setDescriptorConstant(ConstantUtf8 constantUtf8) {
        this.descriptorConstant = constantUtf8;
    }

    @Override
    public void registerLabelTargets(SetMultiMap setMultiMap) {
        setMultiMap.addValue(this.startLabel, this);
        setMultiMap.addValue(this.endLabel, this);
    }

    @Override
    public void replaceUtf8Constant(ConstantUtf8 constantUtf8, ConstantUtf8 constantUtf81) {
        if (this.getNameConstant() == constantUtf8) {
            this.setNameConstant(constantUtf81);
        } else if (this.getDescriptorConstant() == constantUtf8) {
            this.setDescriptorConstant(constantUtf81);
        }
    }

    @Override
    public InstructionUsageFlag getUsageFlag() {
        return InstructionUsageFlag.SET_USAGE_LOCAL_VARIABLE;
    }

    public int compareByLocalIndex(LocalVariableEntry localVariableEntry1) {
        if (this.localIndex.getIndex() < localVariableEntry1.localIndex.getIndex()) {
            return -1;
        }
        return this.localIndex.getIndex() == localVariableEntry1.localIndex.getIndex() ? 0 : 1;
    }

    public LabelInstruction getStartLabel() {
        return this.startLabel;
    }

    @Override
    public void bindLabel(Integer integer, LabelInstruction labelInstruction) {
        if (this.startLabel == null && integer == this.startPc) {
            this.startLabel = labelInstruction;
        } else if (integer == this.endPc) {
            this.endLabel = labelInstruction;
        }
    }

    public LabelInstruction getEndLabel() {
        return this.endLabel;
    }

    public boolean isValid() {
        return this.valid;
    }

    public void writeTo(DataOutputStream dataOutputStream) throws IOException {
        if (this.valid) {
            dataOutputStream.writeShort(this.startLabel.getOffset());
            dataOutputStream.writeShort(this.endLabel.getOffset() - this.startLabel.getOffset());
            dataOutputStream.writeShort(this.getNameConstant().getIndex());
            dataOutputStream.writeShort(this.getDescriptorConstant().getIndex());
            dataOutputStream.writeShort(this.localIndex.getIndex());
        } else {
            dataOutputStream.write(this.rawBytes);
        }
    }

    public ConstantUtf8 getNameConstant() {
        return this.nameConstant;
    }

    public void setNameConstant(ConstantUtf8 constantUtf8) {
        this.nameConstant = constantUtf8;
    }

    @Override
    public String getHolderTypeName(Object context, Object context2, Object context3) {
        return ATTRIBUTE_NAME;
    }

    public void buildRawBytes(int value, int value2, int bc) {
        this.rawBytes = new byte[10];
        this.rawBytes[0] = (byte) (this.startPc >>> 8 & 0xFF);
        this.rawBytes[1] = (byte) (this.startPc >>> 0 & 0xFF);
        this.rawBytes[2] = (byte) (this.endPc >>> 8 & 0xFF);
        this.rawBytes[3] = (byte) (this.endPc >>> 0 & 0xFF);
        this.rawBytes[4] = (byte) (value >>> 8 & 0xFF);
        this.rawBytes[5] = (byte) (value >>> 0 & 0xFF);
        this.rawBytes[6] = (byte) (value2 >>> 8 & 0xFF);
        this.rawBytes[7] = (byte) (value2 >>> 0 & 0xFF);
        this.rawBytes[8] = (byte) (bc >>> 8 & 0xFF);
        this.rawBytes[9] = (byte) (bc >>> 0 & 0xFF);
    }

    @Override
    public int compareTo(Object localVariableEntry) {
        return this.compareByLocalIndex((LocalVariableEntry) localVariableEntry);
    }

    public void remapDescriptorClassNames(Object context, Object context2,
            HashMap hashMap) throws ZKMProcessingException {
        MutableInt mutableInt = new MutableInt(0);
        String text = ClassFileBase.extractClassName(this.getDescriptorConstant().getValue(), mutableInt);
        if (text != null) {
            String text2 = (String) ZKMUtils.mapOrSelf(text, hashMap);
            if (!text2.equals(text)) {
                String value = ClassFileBase.toTypeDescriptor(text2, mutableInt.getValue());
                this.getDescriptorConstant().setValue(value);
            }
        }
    }

    public String getVariableName() {
        return this.valid ? this.getNameConstant().getValue() : "";
    }

    @Override
    public void collectUsedConstants(char character, int value, UsedConstantsCollector usedConstantsCollector, char bc) {
        if (this.valid) {
            this.nameConstant.registerUsage(usedConstantsCollector, this, this.getParent());
            this.descriptorConstant.registerUsage(usedConstantsCollector, this, this.getParent());
        }
    }

    public int getLocalIndex() {
        return this.localIndex.getIndex();
    }

    public void obfuscateName() {
        if (HiddenOptionFlags.MARK_RENAMED_LOCALS) {
            String value = this.getNameConstant().getValue() + '_' + "a";
            this.getNameConstant().setValue(value);
        } else {
            this.getNameConstant().setValue("a");
        }
    }
}
