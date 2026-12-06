package com.zelix.klassmaster.classfile.attribute;

import com.zelix.klassmaster.classfile.ClassFileComponent;
import com.zelix.klassmaster.classfile.ClassFileInputStream;
import com.zelix.klassmaster.classfile.constpool.ConstantUtf8;
import com.zelix.klassmaster.classfile.constpool.UsedConstantsCollector;
import com.zelix.klassmaster.classfile.insn.InstructionUsageClearFlag;
import com.zelix.klassmaster.classfile.insn.LabelInstruction;
import com.zelix.klassmaster.script.ScriptEnvironment;
import com.zelix.klassmaster.util.ListMultimap;
import com.zelix.klassmaster.util.SetMultiMap;

import java.io.DataOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Map;

public abstract class AbstractStackMapAttribute extends Attribute {
    public byte[] rawBytes;
    public StackMapFrame[] frames;
    public int frameCount;
    public boolean parsed = true;

    public AbstractStackMapAttribute(ClassFileComponent classFileComponent, int value, String text,
            ClassFileInputStream classFileInputStream, ListMultimap listMultimap) throws IOException {
        super(classFileComponent, value, text, classFileInputStream, listMultimap);
    }

    public AbstractStackMapAttribute(ClassFileComponent classFileComponent, ConstantUtf8 constantUtf8) {
        super(classFileComponent, constantUtf8, 0);
    }

    public abstract void writeFramesRemapped(DataOutputStream dataOutputStream, Map map1) throws IOException;

    @Override
    public final ConstantUtf8 getNameConstant() {
        return this.nameConstant;
    }

    public final void setFrames(StackMapFrame[] stackMapFrames) {
        this.frameCount = stackMapFrames.length;
        this.frames = stackMapFrames;
    }

    @Override
    public void collectUsedConstants(char bc, int index, UsedConstantsCollector usedConstantsCollector, char bd) {
        usedConstantsCollector.markUsed(this.nameConstant, this, this.getParent());
        int index2 = 0;

        while (true) {
            if (index2 < this.frameCount) {
                this.frames[index2].collectUsedConstants('\u0000', 1103830477, usedConstantsCollector, '鞍');
            } else if (index >= 0) {
                return;
            }

            index2++;
        }
    }

    @Override
    public final void writeRemapped(DataOutputStream dataOutputStream, Object map,
            Object scriptEnvironment) throws IOException {
        Map map1 = (Map) map;
        ScriptEnvironment scriptEnvironment1 = (ScriptEnvironment) scriptEnvironment;
        ScriptEnvironment scriptEnvironment2 = scriptEnvironment1;
        Map map2 = map1;
        ScriptEnvironment scriptEnvironment3 = scriptEnvironment2;
        Map map3 = map2;
        DataOutputStream dataOutputStream1 = dataOutputStream;
        super.writeRemapped(dataOutputStream1, map3, scriptEnvironment3);
        if (this.parsed) {
            this.writeFramesRemapped(dataOutputStream, map1);
        } else {
            dataOutputStream.write(this.rawBytes);
        }
    }

    public void removeFramesAtDeadLabels(HashSet hashSet, SetMultiMap setMultiMap) {
        if (this.parsed && hashSet.size() > 0) {
            ArrayList arrayList = new ArrayList(this.frameCount);

            for (int i = 0; i < this.frameCount; i++) {
                LabelInstruction labelInstruction = this.frames[i].getLabel();
                if (!hashSet.contains(labelInstruction)) {
                    arrayList.add(this.frames[i]);
                } else {
                    setMultiMap.removeValue(labelInstruction, this.frames[i]);
                    labelInstruction.clearUsageFlag(InstructionUsageClearFlag.CLEAR_USAGE_STACK_MAP);
                }
            }

            if (arrayList.size() < this.frames.length) {
                StackMapFrame[] stackMapFrames = new StackMapFrame[arrayList.size()];
                this.frames = ((com.zelix.klassmaster.classfile.attribute.StackMapFrame[]) (arrayList.toArray(stackMapFrames)));
                this.frameCount = this.frames.length;
                this.getLength();
            }
        }
    }

    public final void collectLabelReferences(SetMultiMap setMultiMap) {
        for (int i = 0; i < this.frameCount; i++) {
            this.frames[i].registerLabelTargets(setMultiMap);
        }
    }

    @Override
    public final int getLength() {
        int value = 2;

        for (int i = 0; i < this.frameCount; i++) {
            value += this.frames[i].getFrameSize();
        }

        this.length = value;
        return value;
    }

    public int getFrameCount() {
        return this.frameCount;
    }

    public abstract void writeFrames(DataOutputStream dataOutputStream) throws IOException;

    @Override
    public final void write(DataOutputStream dataOutputStream) throws IOException {
        super.write(dataOutputStream);
        if (this.parsed) {
            this.writeFrames(dataOutputStream);
        } else {
            dataOutputStream.write(this.rawBytes);
        }
    }
}
