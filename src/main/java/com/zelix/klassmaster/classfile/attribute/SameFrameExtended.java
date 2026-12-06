package com.zelix.klassmaster.classfile.attribute;

import com.zelix.klassmaster.classfile.ClassFileComponent;
import com.zelix.klassmaster.classfile.ClassFileInputStream;
import com.zelix.klassmaster.classfile.constpool.UsedConstantsCollector;
import com.zelix.klassmaster.classfile.insn.LabelInstruction;
import com.zelix.klassmaster.util.IntegerCache;
import com.zelix.klassmaster.util.ListMultimap;
import com.zelix.klassmaster.util.MutableInt;

import java.io.DataOutputStream;
import java.io.IOException;
import java.util.Map;

public class SameFrameExtended extends StackMapTableFrame {
    static {
        try {
            staticInit();
        } catch (Exception exception) {
            throw new ExceptionInInitializerError(exception);
        }
    }

    public final int offsetDelta;

    public SameFrameExtended(ClassFileComponent classFileComponent, ClassFileInputStream classFileInputStream,
            ListMultimap listMultimap, MutableInt mutableInt) throws IOException {
        super(classFileComponent);
        IntegerCache integerCache1 = IntegerCache.getInstance();
        this.offsetDelta = classFileInputStream.readUnsignedShort();
        int value = mutableInt.getValue();
        if (value == -1) {
            this.offset = this.offsetDelta;
        } else {
            this.offset = value + 1 + this.offsetDelta;
        }

        mutableInt.setValue(this.offset);
        listMultimap.addValue(integerCache1.valueOf(this.offset), this);
    }

    public SameFrameExtended(StackMapTableAttribute stackMapTableAttribute, LabelInstruction labelInstruction,
            int offsetDelta) {
        super(stackMapTableAttribute);
        this.label = labelInstruction;
        this.offsetDelta = offsetDelta;
        this.valid = true;
    }

    private static void staticInit() {}

    @Override
    public int getFrameType() {
        return 251;
    }

    @Override
    public int getFrameSize() {
        byte value = 1;
        return value + 2;
    }

    @Override
    public void writeRemapped(DataOutputStream dataOutputStream, Map map1) throws IOException {
        dataOutputStream.writeByte(this.getFrameType());
        dataOutputStream.writeShort(this.offsetDelta);
    }

    @Override
    public final void collectUsedConstants(char character, int value, UsedConstantsCollector usedConstantsCollector,
            char bc) {}
}
