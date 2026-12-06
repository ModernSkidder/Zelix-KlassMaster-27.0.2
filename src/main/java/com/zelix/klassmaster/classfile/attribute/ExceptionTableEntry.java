package com.zelix.klassmaster.classfile.attribute;

import com.zelix.klassmaster.classfile.ClassFileComponent;
import com.zelix.klassmaster.classfile.ClassFileInputStream;
import com.zelix.klassmaster.classfile.constpool.ClassConstantReplaceable;
import com.zelix.klassmaster.classfile.constpool.ConstantPoolEntry;
import com.zelix.klassmaster.classfile.constpool.ResolvedClassConstant;
import com.zelix.klassmaster.classfile.constpool.UsedConstantsCollector;
import com.zelix.klassmaster.classfile.insn.InstructionUsageClearFlag;
import com.zelix.klassmaster.classfile.insn.InstructionUsageFlag;
import com.zelix.klassmaster.classfile.insn.LabelInstruction;
import com.zelix.klassmaster.classfile.insn.LabelTargetHolder;
import com.zelix.klassmaster.exceptions.ClassFileFormatException;
import com.zelix.klassmaster.util.ListMultimap;
import com.zelix.klassmaster.util.SetMultiMap;

import java.io.DataOutputStream;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.*;

public class ExceptionTableEntry extends ClassFileComponent implements LabelTargetHolder, ClassConstantReplaceable {
    public static volatile Comparator comparator;
    private Object[] rangeLabels = new Object[3];
    private ResolvedClassConstant catchType;
    private boolean newlyCreated;

    public ExceptionTableEntry(CodeAttributeBody codeAttributeBody, ResolvedClassConstant resolvedClassConstant,
            LabelInstruction labelInstruction, LabelInstruction labelInstruction1, LabelInstruction labelInstruction2) {
        super(codeAttributeBody);
        this.catchType = resolvedClassConstant;
        labelInstruction.addUsageFlag(InstructionUsageFlag.SET_USAGE_EXCEPTION_TRY_START);
        labelInstruction1.addUsageFlag(InstructionUsageFlag.SET_USAGE_EXCEPTION_TRY_END);
        labelInstruction2.addUsageFlag(InstructionUsageFlag.SET_USAGE_EXCEPTION_HANDLER);
        Object[] objects = new Object[]{labelInstruction, labelInstruction1, labelInstruction2};
        this.rangeLabels = objects;
        this.newlyCreated = true;
    }

    public ExceptionTableEntry(ClassFileComponent classFileComponent, ClassFileInputStream classFileInputStream,
            ListMultimap listMultimap, ListMultimap listMultimap1) throws ClassFileFormatException, IOException {
        super(classFileComponent);
        int value = classFileInputStream.readUnsignedShort();
        int value2 = classFileInputStream.readUnsignedShort();
        int bc = classFileInputStream.readUnsignedShort();
        Integer integer = integerCache.valueOf(value);
        listMultimap.addValue(integer, this);
        this.rangeLabels[ExceptionRangeField.START_PC.ordinal()] = integer;
        integer = integerCache.valueOf(value2);
        listMultimap.addValue(integer, this);
        this.rangeLabels[ExceptionRangeField.END_PC.ordinal()] = integer;
        integer = integerCache.valueOf(bc);
        listMultimap.addValue(integer, this);
        this.rangeLabels[ExceptionRangeField.HANDLER_PC.ordinal()] = integer;
        int bd = classFileInputStream.readUnsignedShort();
        this.resolveCatchType(bd, listMultimap1);
    }

    public static boolean isContiguousIndexRange(int value, int count, int[] bc) {
        int bd = Arrays.binarySearch(bc, value);

        for (int i = value + 1; i < count; i++) {
            bd++;
            if (bd >= bc.length || i != bc[bd]) {
                return false;
            }
        }

        return true;
    }

    public static Comparator getComparator() {
        Comparator comparator1;
        if (comparator == null) {
            comparator = new ExceptionRangeComparator();
            comparator1 = comparator;
        } else {
            comparator1 = comparator;
        }

        return comparator1;
    }

    public static InstructionUsageClearFlag getClearUsageFlag(ExceptionRangeField exceptionRangeField) {
        switch (ExceptionTablePcSwitchMap.RANGE_FIELD_SWITCH[exceptionRangeField.ordinal()]) {
            case 1:
                return InstructionUsageClearFlag.CLEAR_USAGE_EXCEPTION_TRY_START;
            case 2:
                return InstructionUsageClearFlag.CLEAR_USAGE_EXCEPTION_TRY_END;
            case 3:
                return InstructionUsageClearFlag.CLEAR_USAGE_EXCEPTION_HANDLER;
            default:
                throw new IllegalArgumentException();
        }
    }

    public void printEntry(PrintWriter printWriter, StringBuffer stringBuffer) {
        printWriter.println("");
        String text = "catch ";
        if (this.catchType != null) {
            text = text + this.catchType.getClassName();
        } else {
            text = text + "ANY (finally)";
        }

        printWriter.println(stringBuffer + text);
        printWriter.println(stringBuffer + "\tStart offset   : " + this.getLabelName(0));
        printWriter.println(stringBuffer + "\tEnd offset     : " + this.getLabelName(1));
        printWriter.println(stringBuffer + "\tHandler offset : " + this.getLabelName(2));
    }

    @Override
    public String getHolderTypeName(Object context, Object context2, Object context3) {
        return "ExceptionEntry";
    }

    public String getLabelName(int index) {
        return ((LabelInstruction) this.rangeLabels[index]).getLabelName();
    }

    public boolean isOutsideRange(int count, int count2) {
        int bc = this.getOffset(0);
        int bd = this.getOffset(1);
        return bc >= count2 || bd <= count;
    }

    public int getEndIndex() {
        return ((LabelInstruction) this.rangeLabels[1]).getInstructionIndex();
    }

    public void writeRemapped(DataOutputStream dataOutputStream, Map map1) throws IOException {
        dataOutputStream.writeShort(this.getOffset(0));
        dataOutputStream.writeShort(this.getOffset(1));
        dataOutputStream.writeShort(this.getOffset(2));
        if (this.catchType != null) {
            ConstantPoolEntry constantPoolEntry = (ConstantPoolEntry) map1.get(this.catchType);
            if (constantPoolEntry != null) {
                dataOutputStream.writeShort(constantPoolEntry.getIndex());
            } else {
                dataOutputStream.writeShort(this.catchType.getIndex());
            }
        } else {
            dataOutputStream.writeShort(0);
        }
    }

    @Override
    public void replaceClassConstant(ResolvedClassConstant resolvedClassConstant,
            ResolvedClassConstant resolvedClassConstant1) {
        if (this.catchType != null && this.catchType == resolvedClassConstant) {
            this.catchType = resolvedClassConstant1;
        }
    }

    @Override
    public InstructionUsageFlag getUsageFlag() {
        return InstructionUsageFlag.SET_USAGE_EXCEPTION;
    }

    public int getOffset(int index) {
        return ((LabelInstruction) this.rangeLabels[index]).getOffset();
    }

    public boolean overlapsPartially(int count, int count2) {
        int bc = this.getOffset(0);
        int bd = this.getOffset(1);
        return bc > count && bc < count2 && bd > count2 || bc < count && bd > count && bd < count2;
    }

    public int getStartIndex() {
        return ((LabelInstruction) this.rangeLabels[0]).getInstructionIndex();
    }

    public ResolvedClassConstant getCatchType() {
        return this.catchType;
    }

    public boolean isCatchAny() {
        return this.catchType == null;
    }

    public void resolveCatchType(int value, ListMultimap listMultimap) throws ClassFileFormatException {
        if (value != 0) {
            ConstantPoolEntry constantPoolEntry = this.getConstantPoolEntry(value);
            if (!(constantPoolEntry instanceof ResolvedClassConstant)) {
                throw new ClassFileFormatException(this.getLocationName() + " : " + "Invalid Class index in Exception Entry" + " : " + value);
            }

            this.catchType = (ResolvedClassConstant) constantPoolEntry;
            listMultimap.addValue(this.catchType, this);
        }
    }

    public LabelInstruction getLabel(ExceptionRangeField exceptionRangeField) {
        return (LabelInstruction) this.rangeLabels[exceptionRangeField.ordinal()];
    }

    @Override
    public void registerLabelTargets(SetMultiMap setMultiMap) {
        for (int i = 0; i < this.rangeLabels.length; i++) {
            setMultiMap.addValue((LabelInstruction) this.rangeLabels[i], this);
        }
    }

    public boolean isWithinRange(int count, int count2) {
        int bc = this.getOffset(0);
        int bd = this.getOffset(1);
        return bc >= count && bd <= count2;
    }

    public String getCatchTypeName() {
        return this.catchType != null ? this.catchType.getClassName() : "java/lang/Throwable";
    }

    public boolean isNewlyCreated() {
        return this.newlyCreated;
    }

    public boolean clearUnsharedLabelUsage(LabelInstruction labelInstruction, SetMultiMap setMultiMap,
            ExceptionRangeField exceptionRangeField) {
        boolean flag = false;
        boolean flag2 = false;
        Set set1 = setMultiMap.getValues(labelInstruction);
        if (set1 != null) {
            Iterator iterator = set1.iterator();

            while (iterator.hasNext()) {
                LabelTargetHolder labelTargetHolder = (LabelTargetHolder) iterator.next();
                if (labelTargetHolder instanceof ExceptionTableEntry) {
                    flag = true;
                    if (((ExceptionTableEntry) labelTargetHolder).getLabel(exceptionRangeField) == labelInstruction) {
                        flag2 = true;
                        break;
                    }
                }
            }
        }

        if (!flag) {
            labelInstruction.clearUsageFlag(InstructionUsageClearFlag.CLEAR_USAGE_EXCEPTION);
            labelInstruction.clearUsageFlag(getClearUsageFlag(exceptionRangeField));
        } else if (!flag2) {
            labelInstruction.clearUsageFlag(getClearUsageFlag(exceptionRangeField));
        }

        return !flag2;
    }

    @Override
    public void bindLabel(Integer integer, LabelInstruction labelInstruction) {
        int count = this.rangeLabels.length;
        labelInstruction.setVisible();

        for (int i = 0; i < count; i++) {
            Object integer2 = this.rangeLabels[i];
            if (integer2 instanceof Integer && ((Integer) integer2).equals(integer)) {
                this.rangeLabels[i] = labelInstruction;
                switch (i) {
                    case 0:
                        labelInstruction.addUsageFlag(InstructionUsageFlag.SET_USAGE_EXCEPTION_TRY_START);
                        break;
                    case 1:
                        labelInstruction.addUsageFlag(InstructionUsageFlag.SET_USAGE_EXCEPTION_TRY_END);
                        break;
                    case 2:
                        labelInstruction.addUsageFlag(InstructionUsageFlag.SET_USAGE_EXCEPTION_HANDLER);
                }
            }
        }
    }

    @Override
    public void collectUsedConstants(char character, int value, UsedConstantsCollector usedConstantsCollector, char bc) {
        if (this.catchType != null) {
            this.catchType.registerUsage(usedConstantsCollector, this, this);
        }
    }

    public void writeTo(DataOutputStream dataOutputStream) throws IOException {
        dataOutputStream.writeShort(this.getOffset(0));
        dataOutputStream.writeShort(this.getOffset(1));
        dataOutputStream.writeShort(this.getOffset(2));
        dataOutputStream.writeShort(this.catchType == null ? 0 : this.catchType.getIndex());
    }

    public boolean unlinkIfRangeRemoved(HashSet hashSet, int[] values, SetMultiMap setMultiMap) {
        LabelInstruction labelInstruction = (LabelInstruction) this.rangeLabels[0];
        LabelInstruction labelInstruction1 = (LabelInstruction) this.rangeLabels[1];
        LabelInstruction labelInstruction2 = (LabelInstruction) this.rangeLabels[2];
        if (hashSet.contains(labelInstruction2) || hashSet.contains(labelInstruction) && isContiguousIndexRange(labelInstruction.getInstructionIndex(), labelInstruction1.getInstructionIndex(), values)) {
            setMultiMap.removeValue(labelInstruction, this);
            setMultiMap.removeValue(labelInstruction1, this);
            setMultiMap.removeValue(labelInstruction2, this);
            if (hashSet.contains(labelInstruction)) {
                this.clearUnsharedLabelUsage(labelInstruction, setMultiMap, ExceptionRangeField.START_PC);
            }

            if (hashSet.contains(labelInstruction1)) {
                this.clearUnsharedLabelUsage(labelInstruction1, setMultiMap, ExceptionRangeField.END_PC);
            }

            this.clearUnsharedLabelUsage(labelInstruction2, setMultiMap, ExceptionRangeField.HANDLER_PC);
            return true;
        }
        return false;
    }
}
